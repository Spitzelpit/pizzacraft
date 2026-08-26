#!/usr/bin/env python3
"""Minimaler RCON-Client (Source RCON Protocol) - nur Python-Stdlib."""
import socket
import struct
import sys


def send_packet(sock, req_id, ptype, payload):
    data = struct.pack("<ii", req_id, ptype) + payload.encode("utf-8") + b"\x00\x00"
    sock.sendall(struct.pack("<i", len(data)) + data)


def recv_packet(sock):
    raw = sock.recv(4)
    if len(raw) < 4:
        return None
    (length,) = struct.unpack("<i", raw)
    data = b""
    while len(data) < length:
        chunk = sock.recv(length - len(data))
        if not chunk:
            break
        data += chunk
    rid, rtype = struct.unpack("<ii", data[:8])
    return rid, rtype, data[8:-2].decode("utf-8", "replace")


def main():
    host, port = "127.0.0.1", 25575
    pw = sys.argv[1]
    cmd = sys.argv[2]
    sock = socket.create_connection((host, port), timeout=10)
    send_packet(sock, 1, 3, pw)
    rid, rtype, _ = recv_packet(sock)
    if rid == -1:
        print("AUTH FAILED")
        sys.exit(2)
    send_packet(sock, 2, 2, cmd)
    _, _, body = recv_packet(sock)
    print(body)
    sock.close()


if __name__ == "__main__":
    main()
