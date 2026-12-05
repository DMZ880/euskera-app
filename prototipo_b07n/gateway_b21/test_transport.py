import contextlib
import http.client
import io
import json
import socket
import struct
import threading
import time
import unittest
import uuid

from transport import Gateway, Jobs, MAX_AUDIO, Rejected, SimulatedService, validate_audio


def wav(samples=160):
    size = samples * 2
    return struct.pack("<4sI4s4sIHHIIHH4sI", b"RIFF", size + 36, b"WAVE", b"fmt ",
                       16, 1, 1, 16000, 32000, 2, 16, b"data", size) + bytes(size)


@contextlib.contextmanager
def running(**kwargs):
    server = Gateway(**kwargs)
    thread = threading.Thread(target=server.serve_forever, kwargs={"poll_interval": 0.02})
    thread.start()
    try:
        yield server
    finally:
        server.shutdown()
        server.server_close()
        thread.join(3)


def call(server, method, path, body=None, token=None, headers=None):
    h = dict(headers or {})
    if token:
        h["Authorization"] = "Bearer " + token
    if isinstance(body, dict):
        body = json.dumps(body).encode()
        h["Content-Type"] = "application/json"
    connection = http.client.HTTPConnection(*server.server_address, timeout=5)
    try:
        connection.request(method, path, body, h)
        response = connection.getresponse()
        return response.status, json.loads(response.read())
    finally:
        connection.close()


class TransportTests(unittest.TestCase):
    def test_loopback_and_lan_refused(self):
        for host in ("0.0.0.0", "::", "::1", "192.168.1.1", "localhost"):
            with self.assertRaisesRegex(ValueError, "lan_disabled"):
                Gateway(host=host)
        with running() as server:
            self.assertEqual("127.0.0.1", server.server_address[0])
            status, data = call(server, "GET", "/v1/health")
            self.assertEqual(200, status)
            self.assertEqual("simulated", data["service"])
            self.assertFalse(data["models_approved"])
            self.assertFalse(data["lan"])

    def test_default_deny_and_no_secret_logging(self):
        stdout, stderr = io.StringIO(), io.StringIO()
        with contextlib.redirect_stdout(stdout), contextlib.redirect_stderr(stderr), running() as server:
            for token in (None, "PRIVATE_TEST_TOKEN"):
                self.assertEqual(401, call(server, "POST", "/v1/jobs", b"PRIVATE_AUDIO", token)[0])
            self.assertEqual(0, len(server.jobs.entries))
        self.assertEqual("", stdout.getvalue() + stderr.getvalue())

    def test_browser_and_dns_rebinding_rejected(self):
        with running() as server:
            for headers in ({"Host": "evil.invalid"}, {"Origin": "http://evil.invalid"}):
                self.assertEqual(403, call(server, "GET", "/v1/health", headers=headers)[0])

    def test_gateway_stopped_connection_refused(self):
        with running() as server:
            address = server.server_address
            self.assertEqual(200, call(server, "GET", "/v1/health")[0])
        self.assertEqual(-1, server.socket.fileno())
        # Windows can drop a connect to a closed port until the TCP timeout.
        with self.assertRaises((ConnectionRefusedError, TimeoutError)):
            socket.create_connection(address, timeout=1)

    def test_audio_exact_limits_and_strict_profile(self):
        validate_audio(wav(1))
        validate_audio(wav(16000 * 30))
        for data in (wav(16000 * 30 + 1), b"", b"ID3"):
            with self.assertRaises(Rejected):
                validate_audio(data)
        good = wav()
        for offset in (0, 4, 8, 12, 16, 20, 22, 24, 28, 32, 34, 36, 40):
            data = bytearray(good)
            data[offset] ^= 1
            with self.assertRaises(Rejected):
                validate_audio(data)
        self.assertEqual(960044, MAX_AUDIO)

    def test_simulation_cancel_timeout_quota_and_owner(self):
        jobs = Jobs(SimulatedService(delay=10, timeout=0.15))
        try:
            request_id = str(uuid.uuid4())
            self.assertTrue(jobs.submit("a", request_id)["simulated"])
            with self.assertRaises(Rejected):
                jobs.get("b", request_id)
            with self.assertRaises(Rejected):
                jobs.submit("a", str(uuid.uuid4()))
            end = time.monotonic() + 2
            while jobs.get("a", request_id)["status"] == "running" and time.monotonic() < end:
                time.sleep(0.01)
            self.assertEqual("timeout", jobs.get("a", request_id)["status"])
            with self.assertRaises(Rejected):
                jobs.submit("a", request_id)
            second = str(uuid.uuid4())
            jobs.submit("a", second)
            self.assertEqual("cancelled", jobs.get("a", second, cancel=True)["status"])
        finally:
            jobs.close()
        self.assertEqual({}, jobs.entries)


if __name__ == "__main__":
    unittest.main()
