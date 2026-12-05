"""B21 localhost contract. No models, filesystem tools or educational data access."""
import json
import re
import socket
import struct
import threading
import time
import uuid
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

MAX_AUDIO = 44 + 16000 * 2 * 30


class Rejected(Exception):
    def __init__(self, status, code):
        self.status, self.code = status, code


def validate_audio(data):
    """Deliberately narrow WAV profile: canonical 44-byte PCM16/mono/16kHz."""
    if not 46 <= len(data) <= MAX_AUDIO:
        raise Rejected(413, "audio_limit")
    riff, size, wave, fmt, flen, pcm, channels, rate, byte_rate, align, bits, chunk, length = struct.unpack(
        "<4sI4s4sIHHIIHH4sI", data[:44])
    if (riff, wave, fmt, flen, pcm, channels, rate, byte_rate, align, bits, chunk) != (
            b"RIFF", b"WAVE", b"fmt ", 16, 1, 1, 16000, 32000, 2, 16, b"data"):
        raise Rejected(415, "audio_format")
    if size != len(data) - 8 or length != len(data) - 44 or length % 2:
        raise Rejected(415, "audio_format")


class DenyAll:
    def authenticate(self, token):
        raise Rejected(401, "unauthorized")


class SimulatedService:
    """Only a timer and fixed metadata; never ASR/TTS/tutor or an audio decoder."""
    def __init__(self, delay=0.05, timeout=2.0):
        self.delay, self.timeout = delay, timeout

    def run(self, cancelled):
        start = time.monotonic()
        while True:
            if cancelled.is_set():
                return "cancelled"
            elapsed = time.monotonic() - start
            if elapsed >= self.timeout:
                return "timeout"
            if elapsed >= self.delay:
                return "completed"
            cancelled.wait(0.01)


class Jobs:
    def __init__(self, service):
        self.service, self.lock, self.entries = service, threading.RLock(), {}
        self.closed = False

    def submit(self, owner, request_id):
        try:
            if str(uuid.UUID(request_id)) != request_id:
                raise ValueError()
        except (ValueError, TypeError, AttributeError):
            raise Rejected(400, "request_id_invalid") from None
        with self.lock:
            if self.closed:
                raise Rejected(503, "unavailable")
            now = time.monotonic()
            self.entries = {k: v for k, v in self.entries.items() if v["status"] == "running" or now - v["created"] < 60}
            if request_id in self.entries:
                raise Rejected(409, "request_id_reused")
            if len(self.entries) >= 32 or any(v["status"] == "running" for v in self.entries.values()):
                raise Rejected(429, "busy")
            job = dict(owner=owner, status="running", created=now, cancel=threading.Event())
            self.entries[request_id] = job
            def work():
                try:
                    result = self.service.run(job["cancel"])
                except Exception:
                    result = "unavailable"
                with self.lock:
                    job["status"] = "cancelled" if job["cancel"].is_set() else result
            job["thread"] = threading.Thread(target=work, daemon=True)
            job["thread"].start()
            return self.get(owner, request_id)

    def get(self, owner, request_id, cancel=False):
        with self.lock:
            job = self.entries.get(request_id)
            if not job or job["owner"] != owner:
                raise Rejected(404, "resource_missing")
            if cancel and job["status"] == "running":
                job["cancel"].set()
                job["status"] = "cancelled"
            return dict(request_id=request_id, status=job["status"], simulated=True, model=None)

    def cancel_owner(self, owner):
        with self.lock:
            for job in self.entries.values():
                if job["owner"] == owner:
                    job["cancel"].set()
                    job["status"] = "cancelled"

    def close(self):
        with self.lock:
            self.closed = True
            jobs = list(self.entries.values())
            for job in jobs:
                job["cancel"].set()
        for job in jobs:
            job["thread"].join(3)
        with self.lock:
            self.entries.clear()


class Gateway(ThreadingHTTPServer):
    daemon_threads = True
    allow_reuse_address = False
    request_queue_size = 8

    def __init__(self, host="127.0.0.1", port=0, auth=None, service=None):
        # No LAN switch exists. Even loopback aliases/hostnames are deliberately refused.
        if host != "127.0.0.1":
            raise ValueError("lan_disabled")
        self.auth = auth or DenyAll()
        self.jobs = Jobs(service or SimulatedService())
        self.slots = threading.BoundedSemaphore(8)
        super().__init__((host, port), Handler)

    def get_request(self):
        sock, addr = super().get_request()
        sock.settimeout(3)
        return sock, addr

    def process_request(self, request, client_address):
        if not self.slots.acquire(blocking=False):
            self.shutdown_request(request)
            return
        try:
            super().process_request(request, client_address)
        except BaseException:
            self.slots.release()
            raise

    def process_request_thread(self, request, client_address):
        try:
            super().process_request_thread(request, client_address)
        finally:
            self.slots.release()

    def handle_error(self, request, client_address):
        # Never dump request headers, tokens, bodies or exception messages.
        pass

    def server_close(self):
        self.jobs.close()
        super().server_close()


class Handler(BaseHTTPRequestHandler):
    server_version = "EuskeraLocal/1"
    sys_version = ""
    protocol_version = "HTTP/1.0"  # one request per connection; no pipelining

    def log_message(self, *args):
        pass

    def send_error(self, code, message=None, explain=None):
        self.reply(code, {"error": "input_invalid"})

    def reply(self, status, payload):
        body = json.dumps(payload, separators=(",", ":")).encode("utf-8")
        self.send_response(status)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(body)))
        self.send_header("Cache-Control", "no-store")
        self.send_header("X-Content-Type-Options", "nosniff")
        self.send_header("Connection", "close")
        self.end_headers()
        self.wfile.write(body)
        self.wfile.flush()
        self.close_connection = True
        if status >= 400 and not getattr(self, "body_consumed", False):
            # Early rejection must still be readable on Windows. Closing with unread
            # TCP bytes can reset the connection before the client receives the error.
            # Half-close first; discard only a small bounded tail AFTER sending rejection.
            self.connection.shutdown(socket.SHUT_WR)
            deadline = time.monotonic() + 0.1
            discarded = 0
            try:
                while discarded < 65536:
                    remaining = deadline - time.monotonic()
                    if remaining <= 0:
                        break
                    self.connection.settimeout(remaining)
                    chunk = self.rfile.read1(min(4096, 65536 - discarded))
                    if not chunk:
                        break
                    discarded += len(chunk)
            except OSError:
                pass

    def body(self, maximum, content_type):
        if self.headers.get_all("Content-Type") != [content_type] or self.headers.get("Content-Encoding") is not None:
            raise Rejected(415, "input_format")
        lengths = self.headers.get_all("Content-Length", [])
        if len(lengths) != 1 or not re.fullmatch(r"[0-9]{1,9}", lengths[0]):
            raise Rejected(411, "length_required")
        length = int(lengths[0])
        if length > maximum:
            raise Rejected(413, "input_limit")
        # A total body deadline (not renewed by slow trickling bytes).
        deadline = time.monotonic() + 3
        data = bytearray()
        while len(data) < length:
            remaining = deadline - time.monotonic()
            if remaining <= 0:
                raise Rejected(408, "timeout")
            self.connection.settimeout(remaining)
            chunk = self.rfile.read1(min(65536, length - len(data)))
            if not chunk:
                raise Rejected(400, "input_truncated")
            data.extend(chunk)
        self.body_consumed = True
        return data

    def json_body(self):
        try:
            value = json.loads(self.body(2048, "application/json"))
        except (ValueError, UnicodeError):
            raise Rejected(400, "input_invalid") from None
        if not isinstance(value, dict):
            raise Rejected(400, "input_invalid")
        return value

    def dispatch(self):
        expected_host = "127.0.0.1:" + str(self.server.server_port)
        if self.headers.get_all("Host") != [expected_host] or self.headers.get("Origin") is not None:
            raise Rejected(403, "origin_rejected")
        if self.headers.get("Transfer-Encoding") or self.headers.get("Expect"):
            raise Rejected(400, "input_invalid")
        if self.command == "GET" and self.path == "/v1/health":
            return 200, dict(api="v1", service="simulated", models_approved=False, lan=False,
                             offline=["lessons", "vocabulary", "review"])
        # Auth extensions are absent in the first block; default is always deny.
        if hasattr(self.server.auth, "pair_route") and self.path.startswith("/v1/pair/"):
            return self.server.auth.pair_route(self)
        if len(self.headers.get_all("Authorization", [])) != 1:
            raise Rejected(401, "unauthorized")
        authorization = self.headers.get("Authorization", "")
        if not authorization.startswith("Bearer ") or len(authorization) > 160:
            raise Rejected(401, "unauthorized")
        # Hold authorization lock through mutation: revoke/rotate cannot race a submission.
        lock = getattr(self.server.auth, "lock", threading.RLock())
        with lock:
            owner = self.server.auth.authenticate(authorization[7:])
            if self.command == "GET" and self.path == "/v1/access":
                return 200, dict(device_id=owner, simulated=True)
            if self.command == "POST" and self.path == "/v1/credentials/rotate":
                token = self.server.auth.rotate(owner)
                self.server.jobs.cancel_owner(owner)
                return 200, dict(device_id=owner, token=token)
            if self.command == "POST" and self.path == "/v1/jobs":
                data = self.body(MAX_AUDIO, "audio/wav")
                try:
                    validate_audio(data)
                finally:
                    data[:] = b"\x00" * len(data)
                return 202, self.server.jobs.submit(owner, self.headers.get("X-Request-Id"))
            match = re.fullmatch(r"/v1/jobs/([a-f0-9-]{36})", self.path)
            if match and self.command in ("GET", "DELETE"):
                return 200, self.server.jobs.get(owner, match[1], self.command == "DELETE")
            raise Rejected(404, "resource_missing")

    def handle_one(self):
        try:
            status, payload = self.dispatch()
            self.reply(status, payload)
        except Rejected as error:
            self.reply(error.status, {"error": error.code})
        except (TimeoutError, socket.timeout):
            self.reply(408, {"error": "timeout"})
        except ConnectionError:
            pass
        except Exception:
            self.reply(503, {"error": "unavailable"})

    do_GET = do_POST = do_DELETE = do_OPTIONS = do_PUT = do_PATCH = handle_one
