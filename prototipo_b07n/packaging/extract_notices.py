from pathlib import Path
import csv,zipfile,io,json,hashlib,xml.etree.ElementTree as ET
r=Path('.').resolve();root=Path('C:/Users/USUARIO/Documents/Euskera/prototipo_b07n/.tools/gradle-home/caches/modules-2/files-2.1')
index=[]
def visit(data,label):
 z=zipfile.ZipFile(io.BytesIO(data))
 for n in z.namelist():
  if n.endswith('/'):continue
  if any(k in Path(n).name.lower() for k in ('license','notice','copyright')):
   d=z.read(n)
   if len(d)>300000:continue
   sha=hashlib.sha256(d).hexdigest();p=r/'packaging/notices/licenses/embedded'/f'{sha}.txt';p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(d)
   index.append(dict(artifact=label,path=n,notice=f'licenses/embedded/{sha}.txt',sha256=sha))
  elif n in ('classes.jar','libs/lint.jar') and n=='classes.jar':visit(z.read(n),label+'!'+n)
for row in csv.DictReader((r/'build/b28-audit/runtime-inputs.tsv').open(),delimiter='\t'):visit(Path(row['file']).read_bytes(),row['coordinate'])
(r/'evidencias/b28/EMBEDDED_NOTICES.json').write_text(json.dumps(index,indent=2),encoding='utf-8');print('Notices:',len(index))
for n in ('guava-parent','listenablefuture'):
 ps=list((root/'com.google.guava'/n).rglob('*.pom')) if (root/'com.google.guava'/n).exists() else []
 if ps: print(n,ps[0].read_text()[:1000])
