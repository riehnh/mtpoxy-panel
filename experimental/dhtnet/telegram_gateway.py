"""Loopback SOCKS5 gateway restricted to Telegram's published address ranges."""
import asyncio
import ipaddress
import struct
import json
import os
from pathlib import Path

NETWORKS = tuple(ipaddress.ip_network(n) for n in '''91.108.56.0/22 91.108.4.0/22 91.108.8.0/22 91.108.16.0/22 91.108.12.0/22 149.154.160.0/20 91.105.192.0/23 91.108.20.0/22 185.76.151.0/24 2001:b28:f23d::/48 2001:b28:f23f::/48 2001:67c:4e8::/48 2001:b28:f23c::/48 2a0a:f280::/32'''.split())
LIMIT = asyncio.Semaphore(64)


def permitted(address, port):
    ip = ipaddress.ip_address(address)
    return port in (80, 443, 5222) and any(ip.version == n.version and ip in n for n in NETWORKS)


async def copy(reader, writer):
    while True:
        data = await asyncio.wait_for(reader.read(32768), 300)
        if not data:
            return
        writer.write(data)
        await writer.drain()


async def connect(address, port):
    credential = Path(os.environ.get('CREDENTIALS_DIRECTORY', '/nonexistent')) / 'outbound.json'
    config = json.loads(credential.read_text()) if credential.is_file() else {}
    if not config.get('socks_host'):
        return await asyncio.open_connection(address, port)
    reader, writer = await asyncio.open_connection(config['socks_host'], int(config.get('socks_port') or 1080))
    try:
        user = config.get('socks_user', '').encode()
        password = config.get('socks_password', '').encode()
        if len(user) > 255 or len(password) > 255:
            raise OSError('Invalid upstream credentials')
        writer.write(b'\x05\x01'+(b'\x02' if user else b'\x00'));await writer.drain()
        method = await reader.readexactly(2)
        if method == b'\x05\x02' and user:
            writer.write(b'\x01'+bytes([len(user)])+user+bytes([len(password)])+password);await writer.drain()
            if await reader.readexactly(2) != b'\x01\x00':raise OSError('Upstream authentication rejected')
        elif method != b'\x05\x00':raise OSError('Upstream SOCKS rejected')
        ip=ipaddress.ip_address(address)
        writer.write(b'\x05\x01\x00'+bytes([1 if ip.version == 4 else 4])+ip.packed+struct.pack('!H',port));await writer.drain()
        reply=await reader.readexactly(4)
        if reply[:2] != b'\x05\x00':raise OSError('Upstream connect failed')
        if reply[3] == 1:count=4
        elif reply[3] == 4:count=16
        elif reply[3] == 3:count=(await reader.readexactly(1))[0]
        else:raise OSError('Upstream invalid address')
        await reader.readexactly(count+2)
        return reader,writer
    except BaseException:
        writer.close();raise


async def handle(reader, writer):
    upstream = None
    try:
        async with LIMIT:
            version, count = await asyncio.wait_for(reader.readexactly(2), 10)
            if version != 5 or count < 1:
                return
            methods = await asyncio.wait_for(reader.readexactly(count), 10)
            writer.write(b'\x05\x00' if 0 in methods else b'\x05\xff')
            await writer.drain()
            if 0 not in methods:
                return
            version, command, reserved, kind = await asyncio.wait_for(reader.readexactly(4), 10)
            if version != 5 or command != 1 or reserved != 0 or kind not in (1, 4):
                writer.write(b'\x05\x07\x00\x01'+b'\x00'*6)
                await writer.drain()
                return
            raw = await asyncio.wait_for(reader.readexactly(4 if kind == 1 else 16), 10)
            address = str(ipaddress.ip_address(raw))
            port, = struct.unpack('!H', await asyncio.wait_for(reader.readexactly(2), 10))
            if not permitted(address, port):
                writer.write(b'\x05\x02\x00\x01'+b'\x00'*6)
                await writer.drain()
                return
            remote, upstream = await asyncio.wait_for(connect(address, port), 12)
            writer.write(b'\x05\x00\x00\x01'+b'\x00'*6)
            await writer.drain()
            tasks = [asyncio.create_task(copy(reader, upstream)), asyncio.create_task(copy(remote, writer))]
            try:
                await asyncio.wait(tasks, return_when=asyncio.FIRST_COMPLETED)
            finally:
                for t in tasks:
                    t.cancel()
                await asyncio.gather(*tasks, return_exceptions=True)
    except (OSError, EOFError, asyncio.IncompleteReadError, asyncio.TimeoutError):
        pass
    finally:
        writer.close()
        if upstream:
            upstream.close()


async def main():
    server = await asyncio.start_server(handle, '127.0.0.1', 19081, limit=65536)
    async with server:
        await server.serve_forever()

if __name__ == '__main__':
    asyncio.run(main())
