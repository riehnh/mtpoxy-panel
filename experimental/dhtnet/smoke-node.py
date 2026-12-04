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
def until(needle,limit=55,decode=None):
 data=b'';end=time.monotonic()+limit
 while time.monotonic()<end:
  if select.select([p.stdout],[],[],1)[0]:
   b=os.read(p.stdout.fileno(),65536)
   if not b:raise RuntimeError('DNC closed: '+p.stderr.read(1000).decode(errors='replace'))
   data+=b
   clear=decode(data) if decode else data
   if needle in clear:return clear
 raise RuntimeError('DHTNet response timeout; captured '+str(len(data))+' bytes')
try:
 send(b'\x05\x01\x00');until(b'\x05\x00')
 send(b'\x05\x01\x00\x01'+bytes([149,154,167,51])+struct.pack('!H',443));until(b'\x05\x00\x00\x01'+b'\x00'*6,20)
 def aes(data,key,iv):
  return subprocess.run(['openssl','enc','-aes-256-ctr','-nosalt','-K',key.hex(),'-iv',iv.hex()],input=data,stdout=subprocess.PIPE,stderr=subprocess.PIPE,check=True,timeout=5).stdout
 header=bytearray(secrets.token_bytes(64));header[56:60]=b'\xef'*4;header[60:62]=struct.pack('<h',2)
 while header[0] in (0xef,0x16) or header[:4] in (b'GET ',b'POST',b'HEAD',b'OPTI') or header[4:8]==bytes(4):
  header[:8]=secrets.token_bytes(8)
 key=bytes(header[8:40]);iv=bytes(header[40:56]);reverse=bytes(header[8:56])[::-1]
 nonce=secrets.token_bytes(16);wire=b'\x0a'+struct.pack('<QQII',0,int(time.time())<<32,20,0xbe7e8ef1)+nonce
 encrypted=aes(bytes(header)+wire,key,iv);send(bytes(header[:56])+encrypted[56:])
 reply=until(nonce,20,lambda data:aes(data,reverse[:32],reverse[32:48]));assert b'\x63\x24\x16\x05'+nonce in reply
 print('PASS: authenticated DHTNet -> loopback SOCKS -> Telegram: real req_pq/resPQ and nonce match')
finally:
 p.terminate()
 try:p.wait(timeout=5)
 except subprocess.TimeoutExpired:p.kill()
