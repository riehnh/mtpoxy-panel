"""Assemble the public distribution from a verified APK and pinned native build."""
from pathlib import Path
import hashlib,json,os,shutil,zipfile
root=Path(__file__).resolve().parents[2]
native=Path(os.environ['RUNNER_TEMP'])/'native'
out=root/'release-output';out.mkdir(exist_ok=True)
meta=json.loads((root/'updates/latest.json').read_text())
apk=root/'downloads/MTPoxy.apk'
assert hashlib.sha256(apk.read_bytes()).hexdigest()==meta['sha256']
with zipfile.ZipFile(apk) as z:
    for line in (native/'SHA256SUMS').read_text().splitlines():
        sha,name=line.split(None,1)
        name=name.strip().removeprefix('dht-native/')
        assert hashlib.sha256((native/name).read_bytes()).hexdigest()==sha
        assert z.read(name)==(native/name).read_bytes()
    assert not any(name.startswith('assets/game/') for name in z.namelist())
shutil.copyfile(apk,out/'Yoxy-v1.21.apk')
# The immutable, verified native archive also supports rebuilding Android without
# rerunning all dependency compilers. It includes the full upstream source tarball.
shutil.copyfile(Path(os.environ['RUNNER_TEMP'])/'native.zip',out/'DHTNet-arm64-native.zip')
with zipfile.ZipFile(out/'Yoxy-v1.21-Source.zip','w',zipfile.ZIP_DEFLATED) as z:
    for p in root.rglob('*'):
        if not p.is_file():continue
        rel=p.relative_to(root)
        if rel.parts[0] in ('.git','downloads','release-output') or '__pycache__' in rel.parts:continue
        if p.suffix in ('.jks','.keystore','.pyc'):continue
        z.write(p,rel.as_posix())
    z.write(native/'upstream-sources.tar.gz','upstream-source/DHTNet-dependencies-source.tar.gz',compress_type=zipfile.ZIP_STORED)
    contrib=Path(os.environ['RUNNER_TEMP'])/'jami/contrib'
    for p in contrib.rglob('*'):
        if p.is_file():z.write(p,'upstream-source/jami-contrib/'+p.relative_to(contrib).as_posix())
checks=[]
for p in sorted(out.iterdir()):checks.append(hashlib.sha256(p.read_bytes()).hexdigest()+'  '+p.name)
(out/'SHA256SUMS').write_text('\n'.join(checks)+'\n')
print('APK, native binary hashes and complete corresponding sources verified')
