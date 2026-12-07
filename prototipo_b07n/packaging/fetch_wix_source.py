import urllib.request,hashlib,json
from pathlib import Path
r=Path('.').resolve();url='https://codeload.github.com/wixtoolset/wix3/zip/refs/tags/wix3112rtm'
d=urllib.request.urlopen(url,timeout=45).read(70*1024*1024);p=r/'entrega/B28/Windows/wix3-wix3112rtm-source.zip';p.write_bytes(d)
(r/'evidencias/b28/WIX_SOURCE.json').write_text(json.dumps(dict(url=url,version='3.11.2.4516',bytes=len(d),sha256=hashlib.sha256(d).hexdigest(),local=p.name),indent=2),encoding='utf-8');print('WiX source',len(d),hashlib.sha256(d).hexdigest())
