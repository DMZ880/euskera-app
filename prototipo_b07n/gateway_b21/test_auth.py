import concurrent.futures
import contextlib
import io
import json
from pathlib import Path
import socket
import subprocess
import sys
import tempfile
import time
import unittest
import uuid
from unittest.mock import patch

from auth import Authority
from secure_store import SecureFile, WindowsProtector
from test_transport import call, running, wav
from transport import MAX_AUDIO, Rejected, SimulatedService


class Clock:
    def __init__(self):
        self.value = 1000.0

    def __call__(self):
        return self.value


class AuthTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory(prefix="euskera-b21-")
        self.path = Path(self.temp.name) / "authority.dpapi"
        self.store = SecureFile(self.path)
        self.clock = Clock()
        self.auth = Authority(self.store, clock=self.clock)

    def tearDown(self):
        self.store.close()
        self.temp.cleanup()

    def request_pair(self, server):
        code = self.auth.open_pairing()
        device_id = str(uuid.uuid4())
        status, pending = call(server, "POST", "/v1/pair/request", dict(code=code, device_id=device_id))
        self.assertEqual(202, status)
        return code, pending

    def claim(self, server, pending):
        return call(server, "POST", "/v1/pair/claim", {k: pending[k] for k in ("request_id", "ticket")})

    def pair(self, server):
        _, pending = self.request_pair(server)
        self.auth.confirm(pending["request_id"])  # test operator action, never an HTTP approval
        status, credential = self.claim(server, pending)
        self.assertEqual(200, status)
        return credential

    def test_pair_requires_explicit_local_confirmation_and_one_claim(self):
        with running(auth=self.auth) as server:
            code, pending = self.request_pair(server)
            status, data = self.claim(server, pending)
            self.assertEqual(202, status)
            self.assertNotIn("token", data)
            self.assertEqual(401, call(server, "POST", "/v1/pair/request", dict(code=code, device_id=str(uuid.uuid4())))[0])
            self.assertEqual(400, call(server, "POST", "/v1/pair/confirm", {"request_id": pending["request_id"]})[0])
            with self.assertRaises(Rejected):
                self.auth.confirm(str(uuid.uuid4()))
            self.auth.confirm(pending["request_id"])
            status, credential = self.claim(server, pending)
            self.assertEqual(200, status)
            self.assertEqual(200, call(server, "GET", "/v1/access", token=credential["token"])[0])
            self.assertEqual(401, self.claim(server, pending)[0])
            self.assertEqual(401, call(server, "GET", "/v1/access")[0])

    def test_expired_code_pending_and_wrong_ticket_rejected(self):
        with running(auth=self.auth) as server:
            code = self.auth.open_pairing()
            self.clock.value += 120
            self.assertEqual(401, call(server, "POST", "/v1/pair/request", dict(code=code, device_id=str(uuid.uuid4())))[0])
            _, pending = self.request_pair(server)
            wrong = dict(pending, ticket="x" * 43)
            self.assertEqual(401, self.claim(server, wrong)[0])
            self.clock.value += 120
            with self.assertRaises(Rejected):
                self.auth.confirm(pending["request_id"])
            self.assertEqual(401, self.claim(server, pending)[0])

    def test_five_attempts_and_global_local_cooldown(self):
        with running(auth=self.auth) as server:
            code = self.auth.open_pairing()
            wrong = str((int(code) + 1) % 100000000).zfill(8)
            for _ in range(5):
                self.assertEqual(401, call(server, "POST", "/v1/pair/request", dict(code=wrong, device_id=str(uuid.uuid4())))[0])
            self.assertEqual(401, call(server, "POST", "/v1/pair/request", dict(code=code, device_id=str(uuid.uuid4())))[0])
            with self.assertRaises(Rejected):
                self.auth.open_pairing()

    def test_concurrent_reuse_only_one_pending(self):
        code = self.auth.open_pairing()
        with running(auth=self.auth) as server, concurrent.futures.ThreadPoolExecutor(max_workers=4) as executor:
            results = list(executor.map(lambda _: call(server, "POST", "/v1/pair/request",
                                dict(code=code, device_id=str(uuid.uuid4())))[0], range(8)))
            self.assertEqual(1, results.count(202))
            self.assertEqual(7, results.count(401))

    def test_rotation_revocation_and_actual_process_restart(self):
        with running(auth=self.auth) as server:
            first = self.pair(server)
            old = first["token"]
            status, rotated = call(server, "POST", "/v1/credentials/rotate", token=old)
            self.assertEqual(200, status)
            self.assertEqual(401, call(server, "GET", "/v1/access", token=old)[0])
            self.assertEqual(200, call(server, "GET", "/v1/access", token=rotated["token"])[0])
            self.clock.value += 120
            second = self.pair(server)
            self.auth.revoke(first["device_id"], server.jobs)
            self.assertEqual(401, call(server, "GET", "/v1/access", token=rotated["token"])[0])
            self.assertEqual(401, call(server, "POST", "/v1/credentials/rotate", token=rotated["token"])[0])
            self.assertEqual(200, call(server, "GET", "/v1/access", token=second["token"])[0])
        self.store.close()
        # A fresh OS process opens DPAPI state and a fresh localhost server.
        # Secrets cross stdin only. stdout contains only HTTP status integers.
        program = """
import json,sys
from auth import Authority
from secure_store import SecureFile
from test_transport import call,running
tokens=json.load(sys.stdin)
with SecureFile(sys.argv[1]) as store:
    with running(auth=Authority(store)) as server:
        print(json.dumps([call(server,'GET','/v1/access',token=t)[0] for t in tokens]))
"""
        result = subprocess.run([sys.executable, "-c", program, str(self.path)],
                                input=json.dumps([old, rotated["token"], second["token"]]),
                                text=True, capture_output=True, timeout=15, cwd=Path(__file__).parent)
        self.assertEqual(0, result.returncode, "restart probe failed")
        self.assertEqual([401, 401, 200], json.loads(result.stdout))
        self.assertEqual("", result.stderr)

    def test_native_dpapi_client_vault_tamper_and_exclusive_instance(self):
        with running(auth=self.auth) as server:
            credential = self.pair(server)
        client_path = Path(self.temp.name) / "client.dpapi"
        with SecureFile(client_path) as vault:
            vault.write(dict(version=1, **credential))
            self.assertTrue(credential["token"] == vault.read()["token"], "credential_roundtrip_failed")
            encrypted = client_path.read_bytes()
            self.assertTrue(credential["token"].encode() not in encrypted, "credential_leaked")
            with self.assertRaisesRegex(RuntimeError, "secure_store_in_use"):
                SecureFile(client_path)
        with SecureFile(client_path) as vault:
            self.assertTrue(credential["token"] == vault.read()["token"], "credential_reopen_failed")
            changed = bytearray(encrypted)
            changed[-1] ^= 1
            client_path.write_bytes(changed)
            with self.assertRaisesRegex(RuntimeError, "secure_store_invalid"):
                vault.read()
        self.assertTrue(credential["token"].encode() not in self.path.read_bytes(), "credential_leaked")
        plain = json.loads(WindowsProtector().unprotect(self.path.read_bytes()))
        self.assertEqual({"hash", "expires", "revoked"}, set(plain["devices"][credential["device_id"]]))

    def test_failed_persistence_never_reports_rotation_or_revoke_success(self):
        with running(auth=self.auth) as server:
            credential = self.pair(server)
            with patch.object(self.store, "write", side_effect=OSError("synthetic_io_failure")):
                self.assertEqual(503, call(server, "POST", "/v1/credentials/rotate", token=credential["token"])[0])
                with self.assertRaises(OSError):
                    self.auth.revoke(credential["device_id"], server.jobs)
            self.assertEqual(200, call(server, "GET", "/v1/access", token=credential["token"])[0])

    def test_token_expiry_and_no_revival_by_rotation(self):
        with running(auth=self.auth) as server:
            credential = self.pair(server)
            self.auth.utc = lambda: time.time() + Authority.TOKEN_TTL + 1
            for method, path in (("GET", "/v1/access"), ("POST", "/v1/credentials/rotate")):
                self.assertEqual(401, call(server, method, path, token=credential["token"])[0])

    def test_atomic_write_failure_and_corrupt_state_fail_closed(self):
        with running(auth=self.auth) as server:
            credential = self.pair(server)
            original = self.path.read_bytes()
            with patch("secure_store.os.replace", side_effect=OSError("synthetic_replace_failure")):
                self.assertEqual(503, call(server, "POST", "/v1/credentials/rotate", token=credential["token"])[0])
            self.assertEqual(original, self.path.read_bytes())
            self.assertEqual([], list(self.path.parent.glob(".b21-*")))
            self.assertEqual(200, call(server, "GET", "/v1/access", token=credential["token"])[0])
        # A valid DPAPI envelope with an unknown schema cannot reset revocations.
        self.store.write({"version": 2, "devices": {}})
        with self.assertRaisesRegex(RuntimeError, "auth_state_invalid"):
            Authority(self.store)
        self.path.write_bytes(b"corrupt-not-a-DPAPI-envelope")
        with self.assertRaisesRegex(RuntimeError, "secure_store_invalid"):
            Authority(self.store)

    def test_audio_http_limit_format_and_simulated_completion(self):
        with running(auth=self.auth) as server:
            token = self.pair(server)["token"]
            def submit(data, headers=None):
                return call(server, "POST", "/v1/jobs", data, token,
                            {"Content-Type": "audio/wav", "X-Request-Id": str(uuid.uuid4()), **(headers or {})})
            self.assertEqual(413, submit(b"", {"Content-Length": str(MAX_AUDIO + 1)})[0])
            self.assertEqual(415, submit(wav(), {"Content-Type": "audio/mpeg"})[0])
            self.assertEqual(415, submit(wav(), {"Content-Encoding": "gzip"})[0])
            self.assertEqual(415, submit(b"x" * 44 + b"xx")[0])
            self.assertEqual(400, submit(wav(), {"X-Request-Id": "not-uuid"})[0])
            self.assertEqual({}, server.jobs.entries)
            status, job = submit(wav(16000 * 30))
            self.assertEqual(202, status)
            end = time.monotonic() + 2
            while time.monotonic() < end:
                _, result = call(server, "GET", "/v1/jobs/" + job["request_id"], token=token)
                if result["status"] != "running":
                    break
                time.sleep(0.01)
            self.assertEqual("completed", result["status"])
            self.assertTrue(result["simulated"])
            self.assertIsNone(result["model"])

    def test_http_cancel_timeout_owner_isolation_and_revoke_cancels(self):
        with running(auth=self.auth, service=SimulatedService(delay=10, timeout=0.15)) as server:
            first = self.pair(server)
            self.clock.value += 120
            second = self.pair(server)
            def submit(token):
                return call(server, "POST", "/v1/jobs", wav(), token,
                            {"Content-Type": "audio/wav", "X-Request-Id": str(uuid.uuid4())})
            _, job = submit(first["token"])
            path = "/v1/jobs/" + job["request_id"]
            self.assertEqual(404, call(server, "DELETE", path, token=second["token"])[0])
            self.assertEqual("cancelled", call(server, "DELETE", path, token=first["token"])[1]["status"])
            _, job = submit(second["token"])
            path = "/v1/jobs/" + job["request_id"]
            end = time.monotonic() + 2
            while time.monotonic() < end:
                _, result = call(server, "GET", path, token=second["token"])
                if result["status"] != "running":
                    break
                time.sleep(0.01)
            self.assertEqual("timeout", result["status"])
            _, job = submit(first["token"])
            self.auth.revoke(first["device_id"], server.jobs)
            self.assertEqual("cancelled", server.jobs.entries[job["request_id"]]["status"])
            self.assertEqual(401, call(server, "GET", "/v1/jobs/" + job["request_id"], token=first["token"])[0])

    def test_private_values_absent_from_output_and_persistent_files(self):
        stdout, stderr = io.StringIO(), io.StringIO()
        with contextlib.redirect_stdout(stdout), contextlib.redirect_stderr(stderr), running(auth=self.auth) as server:
            code, pending = self.request_pair(server)
            self.auth.confirm(pending["request_id"])
            _, credential = self.claim(server, pending)
            call(server, "POST", "/v1/jobs", b"PRIVATE_AUDIO_CONTENT", credential["token"], {"Content-Type": "audio/wav"})
            call(server, "GET", "/PRIVATE_PERSONAL_RESPONSE", token=credential["token"])
        self.assertEqual("", stdout.getvalue() + stderr.getvalue())
        plain = WindowsProtector().unprotect(self.path.read_bytes())
        for secret in (code, pending["ticket"], credential["token"], "PRIVATE_AUDIO_CONTENT", "PRIVATE_PERSONAL_RESPONSE"):
            self.assertTrue(secret.encode() not in plain, "sensitive_fixture_leaked")

    def test_reference_client_access_rotation_and_console_redirection_refused(self):
        client_path = Path(self.temp.name) / "client.dpapi"
        with running(auth=self.auth) as server:
            credential = self.pair(server)
            with SecureFile(client_path) as vault:
                vault.write(dict(version=1, **credential))
            for command in ("access", "rotate", "access"):
                result = subprocess.run([sys.executable, "client.py", "--port", str(server.server_port),
                                         "--vault", str(client_path), command], text=True,
                                        capture_output=True, timeout=10, cwd=Path(__file__).parent)
                self.assertEqual(0, result.returncode, "reference client failed")
                self.assertTrue(credential["token"] not in result.stdout + result.stderr, "credential_leaked")
            self.assertEqual(401, call(server, "GET", "/v1/access", token=credential["token"])[0])
        result = subprocess.run([sys.executable, "serve.py", "--port", "0", "--state",
                                 str(Path(self.temp.name) / "redirected.dpapi")], input="emparejar\n", text=True,
                                capture_output=True, timeout=10, cwd=Path(__file__).parent)
        self.assertEqual(2, result.returncode)
        self.assertEqual("", result.stdout)
        self.assertFalse((Path(self.temp.name) / "redirected.dpapi").exists())

    def test_slow_truncated_duplicate_length_and_chunked_input(self):
        with running(auth=self.auth) as server:
            token = self.pair(server)["token"]
            prefix = (f"POST /v1/jobs HTTP/1.1\r\nHost: 127.0.0.1:{server.server_port}\r\n"
                      f"Authorization: Bearer {token}\r\nContent-Type: audio/wav\r\n")
            cases = [("Content-Length: 44\r\nContent-Length: 44\r\n", 411),
                     ("Content-Type: audio/wav\r\nContent-Length: 44\r\n", 415),
                     ("Transfer-Encoding: chunked\r\n", 400),
                     ("Content-Length: 44\r\n", 408)]
            for extra, expected in cases:
                with socket.create_connection(server.server_address, timeout=5) as connection:
                    connection.sendall((prefix + extra + "\r\n").encode())
                    response = connection.recv(4096)
                    self.assertIn(f" {expected} ".encode(), response.split(b"\r\n")[0])
            self.assertEqual({}, server.jobs.entries)


if __name__ == "__main__":
    unittest.main()
