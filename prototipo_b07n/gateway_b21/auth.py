"""Local-only pairing authority. Administrative methods have NO HTTP routes."""
import copy
import hashlib
import hmac
import re
import secrets
import threading
import time
import uuid

from transport import Rejected


def digest(value):
    return hashlib.sha256(value.encode("ascii")).hexdigest()


class Authority:
    PAIR_TTL = 120
    TOKEN_TTL = 30 * 24 * 3600
    MAX_DEVICES = 32

    def __init__(self, store, clock=time.monotonic, utc=time.time):
        self.store, self.clock, self.utc = store, clock, utc
        self.lock = threading.RLock()
        self.window, self.pending = None, None
        self.next_window = 0
        state = store.read()
        self.state = {"version": 1, "devices": {}} if state is None else state
        # Refuse unknown/corrupt state; do not silently reset revocations.
        if (not isinstance(self.state, dict) or set(self.state) != {"version", "devices"}
                or self.state["version"] != 1 or not isinstance(self.state["devices"], dict)
                or len(self.state["devices"]) > self.MAX_DEVICES):
            raise RuntimeError("auth_state_invalid")
        for device_id, record in self.state["devices"].items():
            try:
                valid = (str(uuid.UUID(device_id)) == device_id
                         and isinstance(record, dict) and set(record) == {"hash", "expires", "revoked"}
                         and isinstance(record["hash"], str) and re.fullmatch("[a-f0-9]{64}", record["hash"])
                         and type(record["revoked"]) is bool
                         and type(record["expires"]) in (int, float) and 0 < record["expires"] < 1e12)
                if not valid:
                    raise ValueError()
            except (ValueError, TypeError, AttributeError):
                raise RuntimeError("auth_state_invalid") from None
        if state is None:
            self.store.write(self.state)

    def _commit(self, state):
        # Persistence first: never report success on a failed write.
        self.store.write(state)
        self.state = state

    def open_pairing(self):
        with self.lock:
            if self.clock() < self.next_window:
                raise Rejected(429, "pair_cooldown")
            self.pending = None
            code = f"{secrets.randbelow(100_000_000):08d}"
            self.window = dict(hash=digest(code), expires=self.clock() + self.PAIR_TTL, attempts=5)
            self.next_window = self.clock() + self.PAIR_TTL
            return code  # only the interactive local console displays it

    def request_pairing(self, code, device_id):
        with self.lock:
            window = self.window
            if not window or window["attempts"] <= 0 or self.clock() >= window["expires"]:
                raise Rejected(401, "pair_rejected")
            window["attempts"] -= 1
            if not isinstance(code, str) or not re.fullmatch("[0-9]{8}", code) or not hmac.compare_digest(digest(code), window["hash"]):
                raise Rejected(401, "pair_rejected")
            try:
                if str(uuid.UUID(device_id)) != device_id:
                    raise ValueError()
            except (ValueError, TypeError, AttributeError):
                raise Rejected(400, "device_id_invalid") from None
            if device_id in self.state["devices"] or len(self.state["devices"]) >= self.MAX_DEVICES:
                raise Rejected(409, "device_id_unavailable")
            # Consume before creating a request. No second request can reuse this code.
            self.window = None
            ticket = secrets.token_urlsafe(32)
            request_id = str(uuid.uuid4())
            self.pending = dict(request_id=request_id, device_id=device_id, ticket=digest(ticket),
                                expires=self.clock() + self.PAIR_TTL, approved=False, token=None)
            return dict(request_id=request_id, ticket=ticket, device_id=device_id, status="awaiting_local_confirmation")

    def pending_identity(self):
        with self.lock:
            p = self.pending
            if not p or self.clock() >= p["expires"]:
                self.pending = None
                return None
            return {k: p[k] for k in ("request_id", "device_id", "approved")}

    def confirm(self, request_id):
        with self.lock:
            p = self.pending
            if not p or p["request_id"] != request_id or p["approved"] or self.clock() >= p["expires"]:
                raise Rejected(401, "pair_rejected")
            token = self._issue(p["device_id"])
            p["approved"], p["token"] = True, token

    def claim(self, request_id, ticket):
        with self.lock:
            p = self.pending
            if (not p or request_id != p["request_id"] or self.clock() >= p["expires"]
                    or not isinstance(ticket, str) or not re.fullmatch("[A-Za-z0-9_-]{43}", ticket)
                    or not hmac.compare_digest(digest(ticket), p["ticket"])):
                raise Rejected(401, "pair_rejected")
            if not p["approved"]:
                return 202, {"status": "awaiting_local_confirmation"}
            result = dict(device_id=p["device_id"], token=p["token"], expires_in=self.TOKEN_TTL)
            self.pending = None
            return 200, result

    def _issue(self, device_id):
        token = device_id + "." + secrets.token_urlsafe(32)
        state = copy.deepcopy(self.state)
        state["devices"][device_id] = dict(hash=digest(token), expires=self.utc() + self.TOKEN_TTL, revoked=False)
        self._commit(state)
        return token

    def authenticate(self, token):
        with self.lock:
            if not re.fullmatch("[a-f0-9-]{36}\\.[A-Za-z0-9_-]{43}", token):
                raise Rejected(401, "unauthorized")
            device_id = token[:36]
            record = self.state["devices"].get(device_id)
            if (not record or record["revoked"] or self.utc() >= record["expires"]
                    or not hmac.compare_digest(digest(token), record["hash"])):
                raise Rejected(401, "unauthorized")
            return device_id

    def rotate(self, device_id):
        with self.lock:
            record = self.state["devices"].get(device_id)
            if not record or record["revoked"] or self.utc() >= record["expires"]:
                raise Rejected(401, "unauthorized")
            return self._issue(device_id)

    def revoke(self, device_id, jobs):
        with self.lock:
            if device_id not in self.state["devices"]:
                raise Rejected(404, "resource_missing")
            state = copy.deepcopy(self.state)
            state["devices"][device_id]["revoked"] = True
            self._commit(state)
            if self.pending and self.pending["device_id"] == device_id:
                self.pending = None
            jobs.cancel_owner(device_id)

    def pair_route(self, handler):
        if handler.command != "POST":
            raise Rejected(404, "resource_missing")
        body = handler.json_body()
        if handler.path == "/v1/pair/request" and set(body) == {"code", "device_id"}:
            return 202, self.request_pairing(body["code"], body["device_id"])
        if handler.path == "/v1/pair/claim" and set(body) == {"request_id", "ticket"}:
            return self.claim(body["request_id"], body["ticket"])
        raise Rejected(400, "input_invalid")
