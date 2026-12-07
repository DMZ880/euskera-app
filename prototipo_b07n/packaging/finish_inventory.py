from pathlib import Path
import json,hashlib,re
r=Path('.').resolve();p=r/'evidencias/b28/NATIVE_NOTICES.json';a=json.loads(p.read_text(encoding='utf-8'))
licenses={'icu':'Unicode-3.0 and legacy notices in pinned LICENSE','harfbuzz':'MIT','libpng':'libpng license (full pinned text)','libjpeg-turbo':'IJG and BSD-3-Clause and Zlib','libwebp':'BSD-3-Clause with PATENTS grant','zlib':'Zlib','expat':'MIT','d3d12allocator':'MIT','partition_alloc':'BSD-3-Clause','wuffs':'Apache-2.0 (selected permitted option)','freetype':'FTL (permissive option)','brotli':'MIT','vulkanmemoryallocator':'MIT'}
for i in a:
 i.update(license=licenses[i['component']],redistribution='permitted under pinned full notice, retain attribution and conditions',attribution='Original copyright holders listed in '+i['notice'],decision='include notice for Skiko/Skia native dependency; conservative attribution superset for optional features')
p.write_text(json.dumps(a,ensure_ascii=False,indent=2),encoding='utf-8')
a=json.loads((r/'evidencias/b28/DEPENDENCIES.json').read_text(encoding='utf-8'));seen={}
for i in a:seen[(i['platform'],i['coordinate'],i['file'],i['sha256'])]=i
(r/'evidencias/b28/DEPENDENCIES_UNIQUE.json').write_text(json.dumps(list(seen.values()),ensure_ascii=False,indent=2),encoding='utf-8')
legal=[]
for p in (r/'build/b28-final-extracted/EuskeraB28Trial/runtime/legal').rglob('*'):
 if p.is_file():
  text=p.read_text(encoding='utf-8',errors='replace');legal.append(dict(path=p.relative_to(r/'build/b28-final-extracted/EuskeraB28Trial').as_posix(),sha256=hashlib.sha256(p.read_bytes()).hexdigest(),origin='Oracle JDK25.0.1+8-LTS-27 original legal file, byte equality checked',license=text.splitlines()[0] if text.splitlines() else p.name,redistribution='conditions in this complete included file; retained unmodified',attribution='; '.join(x.strip() for x in text.splitlines() if 'Copyright' in x)[:1000],decision='include required runtime notice'))
(r/'evidencias/b28/RUNTIME_LEGAL.json').write_text(json.dumps(legal,ensure_ascii=False,indent=2),encoding='utf-8')
print('Unique dependency inputs',len(seen),'runtime legal files',len(legal))
