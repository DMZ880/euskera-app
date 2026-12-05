"""Windows user-scoped DPAPI. No plaintext fallback, export or third-party dependency."""
import ctypes
from ctypes import wintypes
import json
import os
from pathlib import Path
import tempfile


class WindowsProtector:
    def __init__(self):
        if os.name != "nt":
            raise RuntimeError("windows_secure_store_required")
        class Blob(ctypes.Structure):
            _fields_ = [("size", wintypes.DWORD), ("data", ctypes.POINTER(ctypes.c_ubyte))]
        self.Blob = Blob
        self.crypt = ctypes.WinDLL("crypt32", use_last_error=True)
        self.kernel = ctypes.WinDLL("kernel32", use_last_error=True)
        pointer = ctypes.POINTER(Blob)
        self.crypt.CryptProtectData.argtypes = [pointer, wintypes.LPCWSTR, pointer, ctypes.c_void_p,
                                               ctypes.c_void_p, wintypes.DWORD, pointer]
        self.crypt.CryptUnprotectData.argtypes = [pointer, ctypes.c_void_p, pointer, ctypes.c_void_p,
                                                 ctypes.c_void_p, wintypes.DWORD, pointer]
        self.crypt.CryptProtectData.restype = self.crypt.CryptUnprotectData.restype = wintypes.BOOL
        self.kernel.LocalFree.argtypes = [ctypes.c_void_p]
        self.kernel.LocalFree.restype = ctypes.c_void_p

    def _apply(self, data, protect):
        buffer = (ctypes.c_ubyte * len(data)).from_buffer_copy(data)
        source = self.Blob(len(data), buffer)
        target = self.Blob()
        operation = self.crypt.CryptProtectData if protect else self.crypt.CryptUnprotectData
        # CRYPTPROTECT_UI_FORBIDDEN, user scope (never LOCAL_MACHINE).
        try:
            if not operation(ctypes.byref(source), None, None, None, None, 1, ctypes.byref(target)):
                raise RuntimeError("secure_store_failed")
            return ctypes.string_at(target.data, target.size)
        finally:
            if target.data:
                ctypes.memset(target.data, 0, target.size)
                self.kernel.LocalFree(target.data)
            ctypes.memset(buffer, 0, len(buffer))

    def protect(self, data):
        return self._apply(data, True)

    def unprotect(self, data):
        return self._apply(data, False)


class SecureFile:
    def __init__(self, path):
        self.path = Path(path)
        self.protector = WindowsProtector()
        self.path.parent.mkdir(parents=True, exist_ok=True)
        # Lock is tied to process lifetime, including abrupt termination. No stale-lock deletion.
        import msvcrt
        self.lock_file = open(str(self.path) + ".lock", "a+b")
        try:
            self.lock_file.seek(0)
            if self.lock_file.read(1) == b"":
                self.lock_file.write(b"0")
                self.lock_file.flush()
            self.lock_file.seek(0)
            msvcrt.locking(self.lock_file.fileno(), msvcrt.LK_NBLCK, 1)
        except OSError:
            self.lock_file.close()
            raise RuntimeError("secure_store_in_use") from None

    def read(self):
        if not self.path.exists():
            return None
        if self.path.stat().st_size > 128 * 1024:
            raise RuntimeError("secure_store_invalid")
        try:
            value = json.loads(self.protector.unprotect(self.path.read_bytes()))
            if not isinstance(value, dict):
                raise ValueError()
            return value
        except Exception:
            raise RuntimeError("secure_store_invalid") from None

    def write(self, value):
        encrypted = self.protector.protect(json.dumps(value, separators=(",", ":")).encode())
        fd, name = tempfile.mkstemp(prefix=".b21-", dir=self.path.parent)
        try:
            with os.fdopen(fd, "wb") as output:
                output.write(encrypted)
                output.flush()
                os.fsync(output.fileno())
            os.replace(name, self.path)
        finally:
            if os.path.exists(name):
                os.unlink(name)

    def close(self):
        if not self.lock_file.closed:
            import msvcrt
            self.lock_file.seek(0)
            msvcrt.locking(self.lock_file.fileno(), msvcrt.LK_UNLCK, 1)
            self.lock_file.close()

    def __enter__(self):
        return self

    def __exit__(self, *args):
        self.close()
