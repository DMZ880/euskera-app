"""Block 1 launcher: localhost health and deny-all processing. Optional process."""
import argparse
from transport import Gateway


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--host", default="127.0.0.1")
    parser.add_argument("--port", type=int, default=8765)
    args = parser.parse_args()
    with Gateway(args.host, args.port) as server:
        print(f"B21 SIMULADO http://127.0.0.1:{server.server_port}; LAN desactivada; Ctrl+C para apagar.", flush=True)
        try:
            server.serve_forever()
        except KeyboardInterrupt:
            pass


if __name__ == "__main__":
    main()
