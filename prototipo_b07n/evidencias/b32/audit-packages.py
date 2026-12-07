"""Inspect real packaged inputs/outputs; no simulated content or updated payload approvals."""
from pathlib import Path
import json, sys, zipfile
ROOT=Path(__file__).resolve().parents[2]
sys.path.insert(0,str(ROOT/'packaging'))
from verify_public import scan

if sys.argv[1:] == ['personal-assets']:
    assets=ROOT/'androidApp/build/intermediates/assets/debug/mergeDebugAssets/personal-practice'
    resource=ROOT/'desktop/src/main/resources/personal-practice'
    assert assets.is_dir()
    for path in resource.rglob('*.json'):
        relative=path.relative_to(resource)
        assert (assets/relative).read_bytes()==path.read_bytes(),relative
    print('PASS personal Android merged assets exactly match both Windows packages, manifests, dossiers and every artifact; this is not APK assembly or runtime')
elif sys.argv[1:] == ['personal']:
    apk=ROOT/'androidApp/build/outputs/apk/debug/androidApp-debug.apk'
    with zipfile.ZipFile(apk) as z:
        resource=ROOT/'desktop/src/main/resources/personal-practice'
        for folder,dossier in [('identity','checks.json'),('bus-a2','bus-a2-checks.json')]:
            manifest=json.loads((resource/folder/'manifest.json').read_bytes())
            paths=[folder+'/manifest.json',dossier]+[folder+'/'+a['path'] for a in manifest['artifacts']]
            for path in paths:
                assert z.read('assets/personal-practice/'+path)==(resource/path).read_bytes(),path
            print('PASS personal APK exact Windows bytes: '+folder+', manifest/dossier and '+str(len(manifest['artifacts']))+' artifacts')
elif sys.argv[1:] == ['public']:
    jar=ROOT/'desktop/build-public-trial/libs/desktop.jar'
    with zipfile.ZipFile(jar) as z:
        for name in z.namelist():
            assert not name.startswith('personal-practice/'),name
            assert 'PersonalPracticePackages' not in name,name
            scan(z.read(name),name)
    print('PASS freshly built public Windows JAR: no personal resources, verifier, B20/B32 IDs or private text')
    assets=ROOT/'androidApp/build-public-trial/intermediates/assets/debug/mergeDebugAssets'
    assert assets.is_dir(),assets
    for path in assets.rglob('*'):
        if path.is_file():
            assert not 'personal-practice' in path.parts,path
            scan(path.read_bytes(),str(path))
    print('PASS freshly merged public Android assets: no personal content')
    generated=ROOT/'androidApp/build-public-trial/public-sources'
    assert generated.is_dir()
    for path in generated.rglob('*.kt'):
        assert path.name != 'PersonalPracticePackages.kt'
        scan(path.read_bytes(),str(path))
    print('PASS generated public Android sources: no personal verifier/IDs/text')
else:
    raise SystemExit('usage: audit-packages.py personal-assets|personal|public')
