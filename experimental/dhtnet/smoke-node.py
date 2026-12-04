import os,subprocess,json,time,select,struct,secrets,sys
sys.path.insert(0,'/opt/mtpoxy')
from dhtnet_control import bootstrap_address
from pathlib import Path
r=Path('/var/lib/mtpoxy/dhtnet');folder=r/'smoke-client';folder.mkdir(mode=0o700,exist_ok=True)
env={**os.environ,'LD_LIBRARY_PATH':'/opt/yoxy-dht-tools/usr/lib/x86_64-linux-gnu','DHTNET_CACHE_DIR':str(folder/'cache')}
if not (folder/'client.crt').exists():
 subprocess.run(['/opt/yoxy-dht-tools/usr/bin/dhtnet-crtmgr','-o',str(folder),'-n','client','-c',str(r/'CA/ca-server.crt'),'-p',str(r/'CA/ca-server.pem')],env=env,check=True,stdout=subprocess.DEVNULL)
bootstrap=bootstrap_address()
assert bootstrap, 'DHT node is not ready'
config=folder/'config.yaml';config.write_text(f'''bootstrap: "{bootstrap}"
certificate: "{folder}/client.crt"
privateKey: "{folder}/client.pem"
ip: "127.0.0.1"
port: 19081
enable_upnp: false
''')
p=subprocess.Popen(['/opt/yoxy-dht-tools/usr/bin/dnc','-d',str(config),json.loads((r/'public.json').read_text())['server_id']],env=env,stdin=subprocess.PIPE,stdout=subprocess.PIPE,stderr=subprocess.PIPE)
def send(data):p.stdin.write(data);p.stdin.flush()
def until(needle,limit=55):
 data=b'';end=time.monotonic()+limit
 while time.monotonic()<end:
  if select.select([p.stdout],[],[],1)[0]:
   b=os.read(p.stdout.fileno(),65536)
   if not b:raise RuntimeError('DNC closed: '+p.stderr.read(1000).decode(errors='replace'))
   data+=b
   if needle in data:return data
 raise RuntimeError('DHTNet response timeout; captured '+str(len(data))+' bytes')
try:
 send(b'\x05\x01\x00');until(b'\x05\x00')
 send(b'\x05\x01\x00\x01'+bytes([149,154,167,51])+struct.pack('!H',443));until(b'\x05\x00\x00\x01'+b'\x00'*6,20)
 nonce=secrets.token_bytes(16);send(b'\xef\x0a'+struct.pack('<QQII',0,int(time.time())<<32,20,0xbe7e8ef1)+nonce)
 reply=until(nonce,20);assert b'\x63\x24\x16\x05'+nonce in reply
 print('PASS: authenticated DHTNet -> loopback SOCKS -> Telegram: real req_pq/resPQ and nonce match')
finally:
 p.terminate()
 try:p.wait(timeout=5)
 except subprocess.TimeoutExpired:p.kill()
