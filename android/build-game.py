from pathlib import Path
root=Path(__file__).resolve().parent
src=root/'game-src'
s=(src/'template.html').read_text(encoding='utf-8')
for marker,name in [('CONTENT','content.js'),('ENGINE','engine.js'),('UI','ui.js')]:
 s=s.replace('/*'+marker+'*/',(src/name).read_text(encoding='utf-8'))
(root/'assets/game/index.html').write_text(s,encoding='utf-8',newline='\n')
print('Built standalone offline game')
