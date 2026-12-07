import urllib.request,zipfile,io,hashlib,json
from pathlib import Path
r=Path('.').resolve(); out=r/'entrega/B28/Android';out.mkdir(parents=True,exist_ok=True)
sha='73170c345e6a762fc6a1f0301bb15218850023ef';url=f'https://codeload.github.com/google/desugar_jdk_libs/zip/{sha}'
data=urllib.request.urlopen(url,timeout=45).read(50*1024*1024)
z=zipfile.ZipFile(io.BytesIO(data));p=out/'desugar_jdk_libs-2.1.5-source.zip';p.write_bytes(data)
print('source',len(data),hashlib.sha256(data).hexdigest()); print('submodules:',[n for n in z.namelist() if n.endswith('.gitmodules')]);print('licenses:',[n for n in z.namelist() if n.count('/')<2 and any(x in n for x in ('LICENSE','EXCEPTION','README','BUILD'))])
for n in z.namelist():
 if n.count('/')==1 and any(x in n for x in ('LICENSE','ASSEMBLY_EXCEPTION','THIRD_PARTY_README','NOTICE','ADDITIONAL_LICENSE_INFO')):
  dest=r/'packaging/notices/licenses/desugar'/Path(n).name;dest.parent.mkdir(parents=True,exist_ok=True);dest.write_bytes(z.read(n))
(r/'evidencias/b28/DESUGAR_SOURCE.json').write_text(json.dumps(dict(version='2.1.5',commit=sha,url=url,bytes=len(data),sha256=hashlib.sha256(data).hexdigest(),local=p.name),indent=2),encoding='utf-8')
