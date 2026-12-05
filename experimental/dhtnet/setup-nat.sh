set -eu
if ! command -v turnserver >/dev/null 2>&1; then
 systemctl mask coturn.service
 DEBIAN_FRONTEND=noninteractive apt-get install -y --no-install-recommends coturn
fi
python3 - <<'PY'
import json,secrets
from pathlib import Path
r=Path('/var/lib/mtpoxy/dhtnet');settings=json.loads(Path('/var/lib/mtpoxy/settings.json').read_text());ip=settings['public_ip']
p=r/'transport.json'
if p.exists():data=json.loads(p.read_text())
else:data={'stun':ip+':3479','turn':ip+':3479','turn_user':'yoxy','turn_password':secrets.token_hex(24),'turn_realm':'yoxy-dht'}
p.write_text(json.dumps(data));p.chmod(0o600)
conf=f'''listening-port=3479
listening-ip={ip}
relay-ip={ip}
min-port=49160
max-port=49200
realm={data['turn_realm']}
server-name=yoxy-dht
lt-cred-mech
user={data['turn_user']}:{data['turn_password']}
fingerprint
no-cli
no-tls
no-dtls
no-multicast-peers
no-rfc5780
no-stun-backward-compatibility
relay-threads=1
user-quota=32
total-quota=64
max-bps=2097152
bps-capacity=16777216
log-file=stdout
simple-log
denied-peer-ip=0.0.0.0-255.255.255.255
allowed-peer-ip={ip}
'''
(r/'turnserver.conf').write_text(conf);(r/'turnserver.conf').chmod(0o600)
f=r/'dnc.yaml';s=f.read_text()
if 'turn_host:' not in s:s+='\n'+'\n'.join(f'{key}: {json.dumps(value)}' for key,value in [('turn_host',data['turn']),('turn_user',data['turn_user']),('turn_pass',data['turn_password']),('turn_realm',data['turn_realm'])])+'\n'
f.write_text(s)
PY
cat > /etc/systemd/system/yoxy-dht-turn.service <<'UNIT'
[Unit]
Description=Yoxy DHTNet authenticated NAT traversal
After=network-online.target
[Service]
LoadCredential=turnserver.conf:/var/lib/mtpoxy/dhtnet/turnserver.conf
ExecStart=/usr/bin/turnserver -c ${CREDENTIALS_DIRECTORY}/turnserver.conf
DynamicUser=yes
NoNewPrivileges=yes
ProtectSystem=strict
ProtectHome=yes
PrivateTmp=yes
RuntimeDirectory=yoxy-dht-turn
WorkingDirectory=/run/yoxy-dht-turn
MemoryMax=128M
CPUQuota=20%
TasksMax=32
Restart=on-failure
UNIT
mkdir -p /etc/systemd/system/yoxy-dhtnet.service.d
cat > /etc/systemd/system/yoxy-dhtnet.service.d/nat.conf <<'UNIT'
[Unit]
Wants=yoxy-dht-turn.service
After=yoxy-dht-turn.service
UNIT
systemctl daemon-reload
systemctl start yoxy-dht-turn
systemctl restart yoxy-dhtnet
systemctl is-active mtpoxy-panel yoxy-dht-turn yoxy-dhtnet
