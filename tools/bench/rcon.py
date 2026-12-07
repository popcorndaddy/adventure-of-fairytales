"""Tiny RCON client for the bench server:  python3 rcon.py "command" ["command" ...]"""
import socket, struct, sys

def _pkt(sock, rid, kind, body):
    data = struct.pack("<ii", rid, kind) + body.encode() + b"\x00\x00"
    sock.sendall(struct.pack("<i", len(data)) + data)
    n = struct.unpack("<i", sock.recv(4))[0]
    buf = b""
    while len(buf) < n:
        buf += sock.recv(n - len(buf))
    return buf[8:-2].decode(errors="replace")

def run(cmds, host="127.0.0.1", port=25575, pw="aofbench"):
    s = socket.create_connection((host, port), timeout=600)
    _pkt(s, 1, 3, pw)
    return [_pkt(s, 2, 2, c) for c in cmds]

if __name__ == "__main__":
    for c, out in zip(sys.argv[1:], run(sys.argv[1:])):
        print(f"> {c}\n{out}")
