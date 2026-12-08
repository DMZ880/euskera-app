"""Check actual Windows/Android delivery bytes against all admitted personal artifacts."""
from pathlib import Path
import hashlib
import json
import subprocess
import zipfile

ROOT = Path(__file__).resolve().parents[2]
RES = ROOT / 'desktop/src/main/resources/personal-practice'
DELIVERY = ROOT / 'entrega/Personal-0.3.0'
APK = DELIVERY / 'Android/Euskera-0.3.0-personal-debug.apk'
bundles = [('identity', 'checks.json'), ('bus-a2', 'bus-a2-checks.json'), ('personal-data', 'personal-data-checks.json')]
app_jars = []
for path in (DELIVERY / 'Windows/Euskera/app').glob('*.jar'):
    with zipfile.ZipFile(path) as jar:
        if 'personal-practice/personal-data/manifest.json' in jar.namelist():
            app_jars.append(path)
assert len(app_jars) == 1, app_jars
rows = []
with zipfile.ZipFile(app_jars[0]) as jar, zipfile.ZipFile(APK) as apk:
    for folder, dossier in bundles:
        manifest_bytes = (RES/folder/'manifest.json').read_bytes()
        manifest = json.loads(manifest_bytes)
        checks = json.loads((RES/dossier).read_bytes())
        assert checks['manifest_sha256'] == hashlib.sha256(manifest_bytes).hexdigest()
        paths = [folder+'/manifest.json', dossier] + [folder+'/'+a['path'] for a in manifest['artifacts']]
        for path in paths:
            original = (RES/path).read_bytes()
            assert jar.read('personal-practice/'+path) == original, ('Windows', path)
            assert apk.read('assets/personal-practice/'+path) == original, ('Android', path)
        rows.append(dict(package_id=manifest['package_id'], files=len(paths), status='PASS'))
        print(f"PASS Windows JAR and Android APK: {manifest['package_id']}, {len(paths)} exact files")
def sha(path): return hashlib.sha256(path.read_bytes()).hexdigest()
base_commit = subprocess.check_output(['git', 'rev-parse', 'HEAD'], cwd=ROOT, text=True).strip()
report = dict(version='0.3.0-personal', base_commit=base_commit, source_tree='working-tree-d05',
              windows_jar=dict(path=str(app_jars[0].relative_to(ROOT)), sha256=sha(app_jars[0])),
              android_apk=dict(path=str(APK.relative_to(ROOT)), sha256=sha(APK)), packages=rows,
              sqlite_schema=4, backup_zip_version=2)
(ROOT/'evidencias/d05/VERIFICACION_PAQUETES.json').write_text(json.dumps(report, ensure_ascii=False, indent=2)+'\n', encoding='utf-8')
