from pathlib import Path
import csv,json,hashlib,xml.etree.ElementTree as ET,zipfile,io
r=Path(__file__).resolve().parents[1];cache=Path('C:/Users/USUARIO/Documents/Euskera/prototipo_b07n/.tools/gradle-home/caches/modules-2/files-2.1');ns={'m':'http://maven.apache.org/POM/4.0.0'}
def digest(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def pom(g,a,v):
 p=next((cache/g/a/v).rglob('*.pom')); x=ET.fromstring(p.read_bytes());return p,x
rows=list(csv.DictReader((r/'build/b28-audit/runtime-inputs.tsv').open(encoding='utf-8'),delimiter='\t'))
for a in ('desugar_jdk_libs','desugar_jdk_libs_configuration'):
 rows.append(dict(platform='android-desugar',coordinate=f'com.android.tools:{a}:2.1.5',file=str(next((cache/'com.android.tools'/a/'2.1.5').rglob('*.jar')))))
items=[]
for row in rows:
 g,a,v=row['coordinate'].split(':');p=Path(row['file']);ps,x=pom(g,a,v);lic=x.findall('m:licenses/m:license',ns);evidence=[dict(pom=f'{g}:{a}:{v}',sha256=digest(ps))]
 if not lic:
  parent=x.find('m:parent',ns);pg,pa,pv=[parent.findtext('m:'+k,namespaces=ns) for k in ('groupId','artifactId','version')];pp,px=pom(pg,pa,pv);lic=px.findall('m:licenses/m:license',ns);evidence.append(dict(pom=f'{pg}:{pa}:{pv}',sha256=digest(pp)))
 licenses=[dict(name=n.findtext('m:name',namespaces=ns),url=n.findtext('m:url',namespaces=ns)) for n in lic];assert licenses,row
 items.append(dict(platform=row['platform'],coordinate=row['coordinate'],file=p.name,sha256=digest(p),bytes=p.stat().st_size,license=licenses,origin=x.findtext('m:scm/m:url',namespaces=ns) or x.findtext('m:url',namespaces=ns) or 'https://github.com/google/guava',license_evidence=evidence,redistribution='permitted under attached license; preserve notices; desugar source accompanies APK',attribution=f'{g} and upstream contributors; original notices preserved',decision='include'))
(r/'evidencias/b28/DEPENDENCIES.json').write_text(json.dumps(items,ensure_ascii=False,indent=2),encoding='utf-8')
# Pinned binary inputs: build checks this file and never updates approvals automatically.
(r/'packaging/approved-dependencies.json').write_text(json.dumps(items,ensure_ascii=False,indent=2),encoding='utf-8')
notices=r/'packaging/notices';dist=notices/'distribution';dist.mkdir(exist_ok=True)
text='''Euskera B28 · 0.28.1 · COPIA LOCAL DE PRUEBA, SIN FIRMA DE DISTRIBUCIÓN
No es una release final. No se publica ni se concede una licencia pública nueva al código del proyecto.
Código del proyecto: empaquetado y uso local autorizados por el encargo B28; derechos reservados.
FSRS: port Kotlin de ts-fsrs 4.1.0 / FSRS 5; MIT, Open Spaced Repetition (2024). Licencia íntegra adjunta.
Dependencias Apache-2.0: Google/Android Open Source Project, JetBrains y sus contribuidores, JSpecify.
Skiko 0.156.1 contiene Skia m156-6416302ae5 y bibliotecas nativas. Sus licencias y avisos se conservan debajo.
This software is based in part on the work of the Independent JPEG Group.
Android incluye desugar_jdk_libs 2.1.5 (GPL-2.0 con excepción Classpath). Fuentes y scripts originales:
desugar_jdk_libs-2.1.5-source.zip, commit 73170c345e6a762fc6a1f0301bb15218850023ef,
junto al APK. Las clases se transforman con L8 del toolchain AGP 9.4.1; no se modifican fuentes upstream.
La excepción permite enlazar módulos independientes; no elimina obligaciones sobre la biblioteca.
El instalador MSI Windows incluye WiX 3.11.2.4516 (MS-RL, .NET Foundation y contribuidores).
Fuentes wix3-wix3112rtm-source.zip junto al MSI; sin modificaciones a WiX. No se incluye WiX en el APK.
Windows incluye Oracle Java 25.0.1+8-LTS-27, runtime jlink NFTC y términos separados en runtime/legal.
Redistribución de ese runtime solo sin cobrar por el programa/producto/servicio que lo incluye.
Referencias: https://www.oracle.com/downloads/licenses/no-fee-license.html
https://www.oracle.com/java/technologies/javase/jdk-faqs.html
Icono de Windows: predeterminado Compose 1.13.0 (Apache-2.0). Sin Ikurrina.ico.
Android: icono del sistema por defecto; no se incluye un icono de terceros del usuario.
No se incluyen lecciones, B20, fichas B22, consignas B23, vocabulario B25, reservado, fixtures,
libros, HABE/AISA, voces, grabaciones, fotos, fuentes tipográficas externas ni modelos.
Las fuentes tipográficas de interfaz pertenecen al sistema operativo; no se redistribuyen con Android.
Los avisos de la JVM se conservan completos en runtime/legal, incluidas bibliotecas y fuentes de la JVM.

COMPONENTES RESUELTOS (versiones/hash en DEPENDENCIES.json que acompaña la entrega):
'''
text+='\n'.join(f"{i['platform']}: {i['coordinate']} — {', '.join(l['name'] for l in i['license'])}" for i in items)+'\n'
fsrs=r/'shared/src/main/resources/third-party/ts-fsrs-LICENSE.txt';(notices/'licenses/ts-fsrs-MIT.txt').write_bytes(fsrs.read_bytes())
for p in sorted((notices/'licenses').rglob('*')):
 if p.is_file():text+='\n\n===== '+p.relative_to(notices).as_posix()+' =====\n'+p.read_text(encoding='utf-8',errors='replace')
(dist/'THIRD_PARTY_NOTICES.txt').write_text(text,encoding='utf-8');print('Dependencies',len(items),'notice bytes',len(text.encode()))
