from pathlib import Path
import sys,json,hashlib,zipfile,csv,re
r=Path('.').resolve();sys.path.insert(0,'packaging')
from verify_public import zip_inventory,image_inventory
sha=lambda d:hashlib.sha256(d).hexdigest();files=[]
review=json.loads((r/'evidencias/b28/PAYLOAD_REVIEW.json').read_text());jars={i['file']:i['origin'] for i in review['windows_jars']}
for path,digest in image_inventory(r/'build/b28-final-extracted/EuskeraB28Trial').items():
 if path.startswith('runtime/'):
  origin='Oracle JDK 25.0.1+8-LTS-27 / jlink runtime';license='NFTC + runtime/legal separate terms';attrib='Oracle and component holders; legal notices preserved'
 elif path.startswith('legal/'):
  origin='B28 local terms and complete license/POM inventory';license='License notices and project local authorization';attrib='Original third-party attributions retained'
 elif Path(path).suffix=='.jar':
  origin=jars[Path(path).name];license='Project local authorization + MIT FSRS' if origin.startswith('47 reviewed') else 'Apache-2.0; original archive entries verified';attrib='Project / dependency holders in notices'
 elif Path(path).name in ('skiko-windows-x64.dll','skiko-windows-x64.dll.sha256','icudtl.dat'):
  origin='org.jetbrains.skiko:skiko-awt-runtime-all:0.156.1 / Skia m156-6416302ae5';license='Apache-2.0, Skia BSD3 and native dependency licenses';attrib='JetBrains, Google, Unicode and native holders in notices'
 elif Path(path).name.endswith('.ico'):
  origin='Compose default icon 1.13.0';license='Apache-2.0';attrib='JetBrains / Compose contributors'
 elif Path(path).suffix=='.exe':
  origin='jpackage launcher Oracle25, generated local application metadata, Compose icon';license='NFTC + Apache-2.0 icon + project local authorization';attrib='Oracle / JetBrains; license notices preserved'
 elif Path(path).name in ('EuskeraB28Trial.cfg','.package'):
  origin='jpackage generated local package metadata';license='project local packaging authorization';attrib='not applicable'
 else:raise AssertionError(path)
 files.append(dict(platform='Windows installed MSI payload',path=path,sha256=digest,origin=origin,license=license,redistribution='conditional on attached license; local trial only',attribution=attrib,decision='include'))
rows=list(csv.DictReader((r/'build/b28-audit/runtime-inputs.tsv').open(encoding='utf-8'),delimiter='\t'))
aars=[]
for row in rows:
 p=Path(row['file'])
 if row['platform']=='androidApp' and p.suffix=='.aar':aars.append((row['coordinate'],zipfile.ZipFile(p)))
apk=r/'entrega/B28/Android/EuskeraB28Trial-0.28.1-local-debug.apk';z=zipfile.ZipFile(apk);inv=zip_inventory(apk)
for path,digest in inv.items():
 if path.startswith('lib/'):
  wanted='jni/'+path[4:];matches=[c for c,a in aars if wanted in a.namelist() and a.read(wanted)==z.read(path)];assert matches,path
  origin=', '.join(matches);license='Apache-2.0; SQLite core public domain' if 'sqlite' in path.lower() else 'Apache-2.0';attrib='Android Open Source Project; SQLite authors where applicable'
 elif path=='third-party/ts-fsrs-LICENSE.txt':
  assert sha((r/'shared/src/main/resources'/path).read_bytes())==digest
  origin='ts-fsrs4.1.0; original shared MIT notice';license='MIT';attrib='Copyright (c) 2024 Open Spaced Repetition'
 elif path.startswith('assets/') or path.startswith(('licenses/','distribution/')):
  rel=path[7:] if path.startswith('assets/') else path;p=r/'packaging/notices'/rel
  assert p.is_file() and sha(p.read_bytes())==digest,path
  origin='packaging/notices/'+rel;license='preserved complete third-party licenses and local terms';attrib='Named holders in each original notice'
 elif path.endswith('.dex'):
  origin='R8/AGP9.4.1 compilation of 47 allowed platform source files, resolved dependencies and desugar2.1.5; sources/lockfiles recorded';license='Project local authorization, Apache-2.0, MIT FSRS, GPL2+Classpath desugar';attrib='Project and upstream notices; no educational content sources'
 elif path in ('AndroidManifest.xml','resources.arsc'):
  origin='AGP9.4.1/aapt2 generated from project config and admitted dependency metadata; R8 resource shrinking removes unused test layouts';license='Project packaging authorization / Apache-2.0 upstream metadata';attrib='Project / Android Open Source Project'
 elif path.startswith('META-INF/') and path.endswith(('.RSA','.SF','.DSA')) or path=='META-INF/MANIFEST.MF':
  origin='Android debug signing output; public certificate only';license='Generated metadata; no private key included';attrib='Android Debug local certificate'
 else:
  assert path.startswith(('META-INF/','kotlin/')) or path=='DebugProbesKt.bin',path
  origin='Pinned dependency Java/Kotlin metadata/resources; exact output allowlist';license='Apache-2.0';attrib='Android, JetBrains and dependency copyright holders in notices'
 files.append(dict(platform='Android APK',path=path,sha256=digest,origin=origin,license=license,redistribution='conditional on attached license; desugar source adjacent; local trial only',attribution=attrib,decision='include'))
(r/'evidencias/b28/PAYLOAD_FILES.json').write_text(json.dumps(files,ensure_ascii=False,indent=2),encoding='utf-8')
print('PASS per-file origin/license/decision inventory',len(files),'files')
