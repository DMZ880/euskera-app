"""Fail-closed B28 inspection. Approvals are reviewed files, never learned by this verifier."""
from pathlib import Path
import argparse,csv,hashlib,io,json,re,zipfile,sys
ROOT=Path(__file__).resolve().parents[1]
EXCLUDED={'PersonalPracticePackages.kt','PersonalPracticeCatalog.kt','AndroidPersonalPracticeCatalog.kt','PersonalErrorSupport.kt','PersonalReadingVocabulary.kt','GuidedConsultation.kt','GuidedConsultationPanel.kt','GuidedTurnPractice.kt','GuidedTurnPracticePanel.kt','Probe.kt'}
SOURCE_ROOTS=['shared/src/main/kotlin','desktop/src/main/kotlin','androidApp/src/main/java','packaging/publicTrial']
FORBIDDEN=[b'b32.personal.bus',b'euskera.personal.autobus',b'personal-practice/',b'b20.personal.identity',b'Ni Oier',b'Nor zara zu?',b'Leire naiz',b'encargo-b22-2026-12-06',b'kaixo-fixture',b'PRIVATE KEY',b'ghp_',b'github_pat_']
def sha(data):return hashlib.sha256(data).hexdigest()
def source_files():
 return {p.relative_to(ROOT).as_posix():sha(p.read_bytes()) for d in SOURCE_ROOTS for p in (ROOT/d).rglob('*.kt') if p.name not in EXCLUDED}
def fail(message):raise ValueError(message)
def inputs():
 approved=json.loads((ROOT/'packaging/approved-sources.json').read_text(encoding='utf-8'))
 if source_files()!=approved:fail('PUBLIC_SOURCE_NOT_APPROVED: new, modified or missing source')
 deps=json.loads((ROOT/'packaging/approved-dependencies.json').read_text(encoding='utf-8'))
 expected={(d['platform'],d['coordinate'],d['file'],d['sha256']) for d in deps}
 actual={(r['platform'],r['coordinate'],Path(r['file']).name,sha(Path(r['file']).read_bytes())) for r in csv.DictReader((ROOT/'build/b28-audit/runtime-inputs.tsv').open(encoding='utf-8'),delimiter='\t')}
 if actual!=expected:fail('PUBLIC_DEPENDENCY_NOT_APPROVED')
 notices={p.relative_to(ROOT/'packaging/notices').as_posix():sha(p.read_bytes()) for p in (ROOT/'packaging/notices').rglob('*') if p.is_file()}
 if notices!=json.loads((ROOT/'packaging/approved-notices.json').read_text(encoding='utf-8')):fail('PUBLIC_NOTICE_NOT_APPROVED')
 for archive in json.loads((ROOT/'packaging/approved-source-archives.json').read_text(encoding='utf-8')):
  if sha((ROOT/archive['path']).read_bytes())!=archive['sha256']:fail('CORRESPONDING_SOURCE_NOT_APPROVED')
 print('PASS inputs: sources, runtime/dependencies, notices and corresponding source archives exactly approved')
def scan(data,label):
 for token in FORBIDDEN:
  if token.lower() in data.lower() or token.decode('ascii').encode('utf-16le').lower() in data.lower():fail('FORBIDDEN_PAYLOAD: '+label)
def zip_inventory(path):
 with zipfile.ZipFile(path) as z:
  names=[i.filename for i in z.infolist() if not i.is_dir()]
  if len(names)!=len(set(names)):fail('DUPLICATE_ZIP_ENTRY')
  result={}
  for n in names:
   if n.startswith('/') or '..' in n.split('/') or '\\' in n:fail('UNSAFE_ARCHIVE_PATH')
   data=z.read(n);result[n]=sha(data)
   if not ('licenses/' in n or n.endswith('THIRD_PARTY_NOTICES.txt')):scan(data,n)
 return result
def inspect_apk(path):
 inv=zip_inventory(path)
 for n in inv:
  if n.startswith('res/') and ('test_' in n or 'test_activity' in n):fail('TEST_RESOURCE_IN_PUBLIC_APK: '+n)
  if n.startswith('assets/') and not (n.startswith('assets/licenses/') or n=='assets/distribution/THIRD_PARTY_NOTICES.txt'):fail('UNAPPROVED_ASSET: '+n)
  if re.search(r'\.(?:sqlite|db|jks|keystore|pem|mp3|wav|flv|pdf|ttf|otf)$',n,re.I):fail('UNAPPROVED_MEDIA_OR_PRIVATE_DATA: '+n)
 if 'assets/distribution/THIRD_PARTY_NOTICES.txt' not in inv:fail('MISSING_NOTICES')
 expected=json.loads((ROOT/'packaging/approved-apk-entries.json').read_text(encoding='utf-8'))
 if inv!=expected:fail('APK_PAYLOAD_NOT_APPROVED: additions, removals or changed bytes')
 print('PASS APK: '+str(len(inv))+' exact approved entries; no personal lessons/test assets')
def image_inventory(path):return {p.relative_to(path).as_posix():sha(p.read_bytes()) for p in path.rglob('*') if p.is_file()}
def inspect_image(path):
 inv=image_inventory(path)
 expected=json.loads((ROOT/'packaging/approved-windows-files.json').read_text(encoding='utf-8'))
 if inv!=expected:fail('WINDOWS_PAYLOAD_NOT_APPROVED: additions, removals or changed bytes')
 for p in path.rglob('*.jar'):zip_inventory(p)
 if not (path/'legal/THIRD_PARTY_NOTICES.txt').is_file():fail('MISSING_WINDOWS_NOTICES')
 if not (path/'runtime/legal/java.base/LICENSE').is_file():fail('MISSING_RUNTIME_LICENSE')
 print('PASS Windows installed/extracted payload: '+str(len(inv))+' approved files')
def main():
 ap=argparse.ArgumentParser();ap.add_argument('--inputs',action='store_true');ap.add_argument('--apk',type=Path);ap.add_argument('--windows',type=Path);a=ap.parse_args()
 if a.inputs:inputs()
 if a.apk:inspect_apk(a.apk)
 if a.windows:inspect_image(a.windows)
if __name__=='__main__':
 try:main()
 except Exception as e:print('FAIL',str(e),file=sys.stderr);sys.exit(1)
