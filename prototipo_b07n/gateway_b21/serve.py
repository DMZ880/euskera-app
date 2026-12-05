"""Interactive local operator. Refuses redirected consoles so codes never enter logs."""
import argparse
import os
from pathlib import Path
import sys
import threading

from auth import Authority
from secure_store import SecureFile
from transport import Gateway, Rejected


def main():
    parser = argparse.ArgumentParser(description="B21 SIMULADO; solo localhost, sin modelos")
    parser.add_argument("--port", type=int, default=8765)
    parser.add_argument("--state", type=Path, default=Path(os.environ.get("LOCALAPPDATA", Path.home())) / "EuskeraGatewayB21" / "authority.dpapi")
    args = parser.parse_args()
    if not sys.stdin.isatty() or not sys.stdout.isatty():
        parser.exit(2, "Se requiere consola local interactiva sin redirección.\n")
    try:
        with SecureFile(args.state) as store:
            authority = Authority(store)
            with Gateway(port=args.port, auth=authority) as server:
                thread = threading.Thread(target=server.serve_forever, kwargs={"poll_interval": 0.1})
                thread.start()
                print(f"B21 SIMULADO · http://127.0.0.1:{server.server_port} · LAN desactivada · sin modelos")
                print("Lecciones, vocabulario y repaso Windows siguen disponibles al apagarlo.")
                print("Comandos: emparejar | pendiente | confirmar <request_id> | dispositivos | revocar <device_id> | salir")
                try:
                    while True:
                        command = input("B21> ").strip().split()
                        try:
                            if command == ["salir"]:
                                break
                            if command == ["emparejar"]:
                                code = authority.open_pairing()
                                print("Código de un uso (120 s, 5 intentos):", code)
                                del code
                            elif command == ["pendiente"]:
                                print(authority.pending_identity() or "Sin solicitud pendiente.")
                            elif len(command) == 2 and command[0] == "confirmar":
                                identity = authority.pending_identity()
                                if not identity or identity["request_id"] != command[1]:
                                    raise Rejected(401, "pair_rejected")
                                print("Compara estos IDs con el cliente local:", identity)
                                if input("Escribe CONFIRMAR para autorizar este dispositivo: ") == "CONFIRMAR":
                                    authority.confirm(command[1])
                                    print("Dispositivo autorizado. El cliente puede recoger su credencial una vez.")
                                else:
                                    print("Sin confirmar.")
                            elif command == ["dispositivos"]:
                                with authority.lock:
                                    for device_id, record in authority.state["devices"].items():
                                        print(device_id, "revocado" if record["revoked"] else "activo", "caducidad UTC epoch:", int(record["expires"]))
                            elif len(command) == 2 and command[0] == "revocar":
                                authority.revoke(command[1], server.jobs)
                                print("Revocación persistida; tareas canceladas.")
                            else:
                                print("Comando no reconocido.")
                        except Rejected as error:
                            print("Operación rechazada:", error.code)
                        except Exception:
                            print("Operación no completada; estado anterior conservado.")
                except (KeyboardInterrupt, EOFError):
                    pass
                finally:
                    server.shutdown()
                    thread.join(3)
    except Exception:
        print("No se pudo abrir el gateway/almacén seguro. No se reinicia ni borra el estado.", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
