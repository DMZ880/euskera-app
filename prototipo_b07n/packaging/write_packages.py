from pathlib import Path
import hashlib,json
r=Path('.').resolve()
items=[]
for p in sorted((r/'entrega/B28').rglob('*')):
 if p.is_file() and p.suffix in ('.msi','.apk','.zip'):items.append(dict(path=p.relative_to(r).as_posix(),absolute_path=str(p),bytes=p.stat().st_size,MiB=round(p.stat().st_size/1048576,2),sha256=hashlib.sha256(p.read_bytes()).hexdigest(),version='0.28.1 local trial' if p.suffix in ('.apk','.msi') else 'third-party corresponding source',signature='Android Debug only; v1/v2' if p.suffix=='.apk' else 'NotSigned' if p.suffix=='.msi' else 'hash only'))
(r/'evidencias/b28/PACKAGES.json').write_text(json.dumps(items,ensure_ascii=False,indent=2),encoding='utf-8')
print('\n'.join(f"{i['path']} {i['bytes']} {i['sha256']}" for i in items))
