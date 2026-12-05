"""Windows reference client; credentials only in user DPAPI, never CLI arguments/logs."""
import argparse
import getpass
import http.client
import json
import os
from pathlib import Path
import sys
import time
import uuid

from secure_store import SecureFile
from transport import MAX_AUDIO, Rejected, validate_audio


def request(port, method, path, body=None, token=None, headers=None):
    h = dict(headers or {})
    if token:
        h["Authorization"] = "Bearer " + token
    if isinstance(body, dict):
        body = json.dumps(body).encode()
        h["Content-Type"] = "application/json"
    connection = http.client.HTTPConnection("127.0.0.1", port, timeout=4)
    try:
        connection.request(method, path, body, h)
        response = connection.getresponse()
        data = response.read(8193)
        if len(data) > 8192:
            raise RuntimeError("response_limit")
        payload = json.loads(data)
        if response.status >= 400:
            # Do not echo arbitrary server text or response bodies.
            raise Rejected(response.status, "request_rejected")
        return response.status, payload
    finally:
        connection.close()


def main():
    parser = argparse.ArgumentParser(description="Cliente de referencia Windows B21 SIMULADO, localhost")
    parser.add_argument("--port", type=int, default=8765)
    parser.add_argument("--vault", type=Path, default=Path(os.environ.get("LOCALAPPDATA", Path.home())) / "EuskeraGatewayB21" / "client.dpapi")
    sub = parser.add_subparsers(dest="command", required=True)
    for name in ("pair", "access", "rotate"):
        sub.add_parser(name)
    sub.add_parser("submit").add_argument("audio", type=Path)
    for name in ("status", "cancel"):
        sub.add_parser(name).add_argument("request_id", type=uuid.UUID)
    args = parser.parse_args()
    try:
        with SecureFile(args.vault) as vault:
            if args.command == "pair":
                if not sys.stdin.isatty() or not sys.stdout.isatty():
                    raise RuntimeError("interactive_console_required")
                if vault.read() is not None:
                    raise RuntimeError("credential_already_exists")
                device_id = str(uuid.uuid4())
                code = getpass.getpass("Código de la consola local (entrada oculta): ")
                _, pending = request(args.port, "POST", "/v1/pair/request", dict(code=code, device_id=device_id))
                del code
                print("Compara en la consola del gateway y confirma allí:")
                print("request_id:", pending["request_id"], "device_id:", device_id)
                deadline = time.monotonic() + 120
                while time.monotonic() < deadline:
                    status, credential = request(args.port, "POST", "/v1/pair/claim",
                                                 {k: pending[k] for k in ("request_id", "ticket")})
                    if status == 200:
                        vault.write(dict(version=1, **credential))
                        print("Emparejado; credencial protegida con DPAPI de este usuario Windows.")
                        return 0
                    time.sleep(0.5)
                raise RuntimeError("pair_timeout")
            credential = vault.read()
            if not credential or credential.get("version") != 1:
                raise RuntimeError("credential_missing")
            token = credential["token"]
            if args.command == "rotate":
                _, data = request(args.port, "POST", "/v1/credentials/rotate", token=token)
                vault.write(dict(version=1, **data))
                print("Credencial rotada y guardada. El token anterior ya no es válido.")
            elif args.command == "access":
                _, data = request(args.port, "GET", "/v1/access", token=token)
                print("Acceso válido al servicio SIMULADO:", data["device_id"])
            elif args.command == "submit":
                with args.audio.open("rb") as audio:
                    data = bytearray(audio.read(MAX_AUDIO + 1))
                try:
                    validate_audio(data)
                    request_id = str(uuid.uuid4())
                    request(args.port, "POST", "/v1/jobs", data, token,
                            {"Content-Type": "audio/wav", "X-Request-Id": request_id})
                    print("Tarea SIMULADA sin ASR ni modelo:", request_id)
                finally:
                    data[:] = b"\x00" * len(data)
            else:
                _, data = request(args.port, "DELETE" if args.command == "cancel" else "GET",
                                  "/v1/jobs/" + str(args.request_id), token=token)
                print("Tarea SIMULADA:", data["status"])
        return 0
    except Rejected as error:
        print("Acceso/entrada rechazados:", error.status, file=sys.stderr)
    except Exception:
        print("Servicio o credencial no disponibles. El estudio local sigue disponible.", file=sys.stderr)
    return 1


if __name__ == "__main__":
    sys.exit(main())
