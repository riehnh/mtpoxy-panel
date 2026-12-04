set -eu
export LD_LIBRARY_PATH=/opt/yoxy-dht-tools/usr/lib/x86_64-linux-gnu
mkdir -p /var/lib/mtpoxy/dhtnet
chmod 700 /var/lib/mtpoxy/dhtnet
if [ ! -f /var/lib/mtpoxy/dhtnet/id/id-server.crt ]; then
 /opt/yoxy-dht-tools/usr/bin/dhtnet-crtmgr --setup -o /var/lib/mtpoxy/dhtnet
fi
python3 - <<'PY'
import json,subprocess,re
from pathlib import Path
r=Path('/var/lib/mtpoxy/dhtnet')
identity=subprocess.check_output(['/opt/yoxy-dht-tools/usr/bin/dhtnet-crtmgr','-a','-c',str(r/'id/id-server.crt'),'-p',str(r/'id/id-server.pem')],text=True).strip()
print('Server identity:',identity)
m=re.findall(r'\b[a-f0-9]{40,64}\b',identity)
assert m, 'No identity returned'
settings=json.loads(Path('/var/lib/mtpoxy/settings.json').read_text())
(r/'outbound.json').write_text(json.dumps({k:v for k,v in settings.items() if k.startswith('socks_')}))
(r/'outbound.json').chmod(0o600)
(r/'public.json').write_text(json.dumps({'server_id':m[-1],'bootstrap':'bootstrap.sfl.io'}))
(r/'dnc.yaml').write_text('''bootstrap: "bootstrap.sfl.io"
certificate: "/var/lib/mtpoxy/dhtnet/id/id-server.crt"
privateKey: "/var/lib/mtpoxy/dhtnet/id/id-server.pem"
anonymous: false
verbose: false
enable_upnp: false
authorized_services:
  - ip: "127.0.0.1"
    port: 19081
''')
PY
cat > /etc/systemd/system/yoxy-dht-gateway.service <<'UNIT'
[Unit]
Description=Yoxy experimental Telegram-only SOCKS gateway
After=network-online.target
[Service]
ExecStart=/usr/bin/python3 /opt/mtpoxy/experimental/dhtnet/telegram_gateway.py
Restart=on-failure
LoadCredential=outbound.json:/var/lib/mtpoxy/dhtnet/outbound.json
DynamicUser=yes
NoNewPrivileges=yes
ProtectSystem=strict
ProtectHome=yes
PrivateTmp=yes
MemoryMax=128M
TasksMax=32
[Install]
WantedBy=multi-user.target
UNIT
cat > /etc/systemd/system/yoxy-dhtnet.service <<'UNIT'
[Unit]
Description=Yoxy experimental authenticated DHTNet node
After=network-online.target yoxy-dht-gateway.service
Requires=yoxy-dht-gateway.service
[Service]
Environment=LD_LIBRARY_PATH=/opt/yoxy-dht-tools/usr/lib/x86_64-linux-gnu
Environment=DHTNET_CACHE_DIR=/var/lib/mtpoxy/dhtnet/cache
ExecStart=/opt/yoxy-dht-tools/usr/bin/dnc -l -d /var/lib/mtpoxy/dhtnet/dnc.yaml
WorkingDirectory=/var/lib/mtpoxy/dhtnet
Restart=on-failure
UMask=0077
NoNewPrivileges=yes
PrivateTmp=yes
ProtectSystem=strict
ReadWritePaths=/var/lib/mtpoxy/dhtnet
MemoryMax=256M
TasksMax=128
[Install]
WantedBy=multi-user.target
UNIT
systemctl daemon-reload
systemctl start yoxy-dhtnet
systemctl is-active yoxy-dhtnet yoxy-dht-gateway
