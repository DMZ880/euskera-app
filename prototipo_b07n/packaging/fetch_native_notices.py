"""One-off upstream notice retrieval. Not run by the offline packaging pipeline."""
from pathlib import Path
import re, json, urllib.request, base64, concurrent.futures, hashlib
r=Path(__file__).resolve().parents[1]
deps=dict(re.findall(r'[\"\']third_party/externals/([^\"\']+)[\"\']\s*:\s*[\"\'](https[^\"\']+)\b[\"\']', (r/'packaging/upstream/Skia-DEPS.txt').read_text()))
files={
 'icu':['LICENSE'], 'harfbuzz':['COPYING'], 'libpng':['LICENSE'], 'libjpeg-turbo':['LICENSE.md','README.ijg','LICENSE'],
 'libwebp':['COPYING','PATENTS'], 'zlib':['LICENSE'], 'expat':['COPYING','expat/COPYING'],
 'd3d12allocator':['LICENSE.txt'], 'partition_alloc':['LICENSE'], 'wuffs':['LICENSE'],
 'freetype':['docs/FTL.TXT'], 'brotli':['LICENSE'], 'vulkanmemoryallocator':['LICENSE.txt'],
}
def fetch(item):
 name, paths=item; repo,rev=deps[name].rsplit('@',1); results=[]
 for path in paths:
  url=f'{repo}/+/{rev}/{path}?format=TEXT'
  try:
   data=base64.b64decode(urllib.request.urlopen(url,timeout=25).read())
   dest=r/'packaging/notices/licenses/native'/name/path.replace('/','_'); dest.parent.mkdir(parents=True,exist_ok=True); dest.write_bytes(data)
   results.append(dict(component=name,revision=rev,source=url,sha256=hashlib.sha256(data).hexdigest(),notice=str(dest.relative_to(r/'packaging/notices'))))
  except Exception as e: print(name,path,type(e).__name__,str(e))
 return results
with concurrent.futures.ThreadPoolExecutor(max_workers=8) as ex: results=sum(ex.map(fetch,files.items()),[])
(r/'evidencias/b28/NATIVE_NOTICES.json').write_text(json.dumps(results,indent=2),encoding='utf-8')
print('Retrieved',len(results),'notices; missing:',set(files)-{i['component'] for i in results})
