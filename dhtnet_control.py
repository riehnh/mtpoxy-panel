"""Experimental DHTNet node control. All routes require the panel session and CSRF."""
import json
import os
from pathlib import Path
import re
import secrets
import subprocess
import threading
from common import ROOT, load_json, save_json

DIRECTORY = ROOT / 'dhtnet'
TOOLS = Path('/opt/yoxy-dht-tools/usr/bin')
LOCK = threading.Lock()
SERVICE = 'yoxy-dhtnet.service'


def command(args, timeout=15):
    p = subprocess.run(args, capture_output=True, text=True, timeout=timeout, check=False, env={**os.environ, "LD_LIBRARY_PATH": "/opt/yoxy-dht-tools/usr/lib/x86_64-linux-gnu"})
    if p.returncode:
        raise ValueError('DHTNet: операция не выполнена. Проверьте журнал службы.')
    return p.stdout.strip()


def _bootstrap_address():
    # The upstream dnc tool chooses an ephemeral DHT port. Read its bound
    # socket instead of guessing or changing the host firewall.
    pid = command(['systemctl', 'show', '-p', 'MainPID', '--value', SERVICE], 5)
    if not pid.isdigit() or int(pid) <= 0:
        return ''
    inodes = []
    for fd in sorted((Path('/proc')/pid/'fd').iterdir(), key=lambda p:int(p.name)):
        try:
            link = fd.readlink().as_posix()
        except OSError:
            continue
        if link.startswith('socket:['):
            inodes.append(link[8:-1])
    rows = (Path('/proc')/pid/'net/udp').read_text().splitlines()[1:]
    ports = {row.split()[9]: int(row.split()[1].split(':')[1],16) for row in rows}
    ip = load_json(ROOT/'settings.json').get('public_ip', '')
    for inode in inodes:
        if ports.get(inode):
            return f'{ip}:{ports[inode]}'
    return ''


def bootstrap_address():
    try:
        return _bootstrap_address()
    except (OSError, ValueError, subprocess.TimeoutExpired):
        return ''


def status():
    config = load_json(DIRECTORY / 'public.json', {})
    installed = (TOOLS / 'dnc').is_file() and bool(config.get('server_id'))
    active = False
    if installed:
        try:
            active = subprocess.run(['systemctl', 'is-active', '--quiet', SERVICE], timeout=5).returncode == 0
        except (OSError, subprocess.TimeoutExpired):
            pass
    return {'experimental': True, 'installed': installed, 'active': active,
            'server_id': config.get('server_id', ''), 'bootstrap': bootstrap_address() if active else '',
            'message': 'Узел запущен' if active else 'Узел остановлен' if installed else 'Ядро DHTNet ещё не установлено'}


def control(action):
    if action not in ('start', 'stop', 'restart'):
        raise ValueError('Неизвестная операция DHTNet')
    if not status()['installed']:
        raise ValueError('Сначала установите тестовое ядро DHTNet на VPS')
    with LOCK:
        if action in ('start', 'restart'):
            settings = load_json(ROOT / 'settings.json')
            outbound = {k: v for k, v in settings.items() if k.startswith('socks_')}
            outbound.update(load_json(DIRECTORY / 'outbound-override.json', {}))
            save_json(DIRECTORY / 'outbound.json', outbound)
            command(['systemctl', 'restart', 'yoxy-dht-gateway.service'])
        command(['systemctl', action, SERVICE], timeout=30)
    return status()


def transport():
    node = status()
    if not node['active']:
        raise ValueError('Сначала запустите узел DHTNet')
    nat = load_json(DIRECTORY / 'transport.json', {})
    if not nat.get('turn') or not nat.get('stun'):
        raise ValueError('NAT-служба DHTNet ещё не настроена')
    return {**node, **{key: nat.get(key, '') for key in ('stun', 'turn', 'turn_user', 'turn_password', 'turn_realm')}}


def enroll():
    with LOCK:
        if not status()['active']:
            raise ValueError('Сначала запустите узел DHTNet')
        clients = DIRECTORY / 'clients'
        clients.mkdir(mode=0o700, parents=True, exist_ok=True)
        if len(list(clients.iterdir())) >= 64:
            raise ValueError('Достигнут лимит тестовых подключений (64)')
        folder = clients / secrets.token_hex(16)
        folder.mkdir(mode=0o700)
        command([str(TOOLS / 'dhtnet-crtmgr'), '-o', str(folder), '-n', 'client',
                 '-c', str(DIRECTORY / 'CA/ca-server.crt'), '-p', str(DIRECTORY / 'CA/ca-server.pem')])
        config = load_json(DIRECTORY / 'public.json')
        result = {key: config[key] for key in ('server_id', 'bootstrap')}
        result['bootstrap'] = bootstrap_address() or config['bootstrap']
        for key, path in {'certificate': folder/'client.crt', 'private_key': folder/'client.pem',
                          'server_certificate': DIRECTORY/'id/id-server.crt'}.items():
            result[key] = path.read_text()
        result.update(transport())
        result['format'] = 'yoxy-dhtnet-v1'
        return result
