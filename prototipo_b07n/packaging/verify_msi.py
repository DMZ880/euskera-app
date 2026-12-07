"""Check every decompiled MSI table/action and Binary/Icon stream against reviewed B28 data."""
from pathlib import Path
import xml.etree.ElementTree as ET,json,hashlib,sys
from verify_public import ROOT,sha,fail

def inventory(wxs,streams):
 root=ET.parse(wxs).getroot()
 for n in root.iter():
  tag=n.tag.rsplit('}',1)[-1]
  if tag in ('Product','Package') and 'Id' in n.attrib:n.attrib['Id']='{GENERATED-PACKAGE-ID}'
  for source_attr in ('SourceFile','Source'):
   if source_attr in n.attrib:
    value=n.attrib[source_attr].replace('\\','/')
    parts=value.split('/')
    indices=[i for i,v in enumerate(parts) if v in ('Binary','Icon','File')]
    if indices:n.attrib[source_attr]='/'.join(parts[indices[-1]:])
  n.attrib=dict(sorted(n.attrib.items()))
  n.text=n.text.strip() if n.text and n.text.strip() else None
  n.tail=n.tail.strip() if n.tail and n.tail.strip() else None
 # WiX may enumerate Property and ComponentRef rows in either order; sequence/action order remains intact.
 for parent in root.iter():
  children=list(parent)
  for tag in ('Property','ComponentRef'):
   positions=[i for i,n in enumerate(children) if n.tag.rsplit('}',1)[-1]==tag]
   ordered=sorted((children[i] for i in positions),key=lambda n:(n.get('Id',''),ET.tostring(n,encoding='unicode')))
   for pos,node in zip(positions,ordered):children[pos]=node
  parent[:]=children
 return dict(tables_sha256=sha(ET.tostring(root,encoding='utf-8')),streams={p.relative_to(streams).as_posix():sha(p.read_bytes()) for sub in ('Binary','Icon') for p in (streams/sub).rglob('*') if p.is_file()})
def verify(wxs,streams):
 actual=inventory(wxs,streams);expected=json.loads((ROOT/'packaging/approved-installer.json').read_text(encoding='utf-8'))
 if actual!=expected:fail('INSTALLER_TABLE_OR_STREAM_NOT_APPROVED')
 print('PASS MSI tables/actions and '+str(len(actual['streams']))+' embedded executable/artwork streams')
if __name__=='__main__':
 try:verify(Path(sys.argv[1]),Path(sys.argv[2]))
 except Exception as e:print('FAIL',str(e),file=sys.stderr);sys.exit(1)
