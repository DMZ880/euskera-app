"""Adversarial checks against real approved packages; temporary copies only."""
from pathlib import Path
import tempfile,shutil,zipfile,sys,json
from verify_public import ROOT,inspect_apk,inspect_image,inputs
apk=ROOT/'entrega/B28/Android/EuskeraB28Trial-0.28.1-local-debug.apk'
wxs=max((ROOT/'build').glob('b28-verify-*.wxs'),key=lambda p:p.stat().st_mtime)
streams=Path(str(wxs.with_suffix(''))+'-streams')
launchers=list(wxs.with_suffix('').rglob('EuskeraB28Trial.exe'));assert len(launchers)==1
image=launchers[0].parent
from verify_msi import verify
verify(wxs,streams)
inputs();inspect_apk(apk);inspect_image(image)
with tempfile.TemporaryDirectory(prefix='b28-verifier-',dir=ROOT/'build') as d:
 d=Path(d);bad=d/'injected.apk';shutil.copyfile(apk,bad)
 with zipfile.ZipFile(bad,'a') as z:z.writestr('assets/unknown.txt','unadmitted payload')
 try:inspect_apk(bad);raise AssertionError('APK injection was admitted')
 except ValueError as e:assert 'UNAPPROVED_ASSET' in str(e);print('PASS reject added APK asset')
 bad2=d/'private.apk';shutil.copyfile(apk,bad2)
 with zipfile.ZipFile(bad2,'a') as z:z.writestr('assets/personal-practice/identity/unit.json','not public')
 try:inspect_apk(bad2);raise AssertionError('Personal content admitted')
 except ValueError:print('PASS reject personal content path')
 bad3=d/'code.apk';shutil.copyfile(apk,bad3)
 with zipfile.ZipFile(bad3,'a') as z:z.writestr('classes999.dex',b'Ni Oier and hidden private lesson')
 try:inspect_apk(bad3);raise AssertionError('Private compiled content admitted')
 except ValueError as e:assert 'FORBIDDEN_PAYLOAD' in str(e);print('PASS reject compiled personal text')
 wi=d/'windows';shutil.copytree(image,wi);(wi/'unknown.txt').write_text('unadmitted')
 try:inspect_image(wi);raise AssertionError('Unknown Windows payload admitted')
 except ValueError as e:assert 'WINDOWS_PAYLOAD_NOT_APPROVED' in str(e);print('PASS reject added installed Windows artifact')
with tempfile.TemporaryDirectory(prefix='b28-msi-negative-',dir=ROOT/'build') as d:
 import xml.etree.ElementTree as ET
 from verify_msi import verify
 d=Path(d);bad=d/'injected.wxs';tree=ET.parse(wxs);root=tree.getroot()
 product=next(n for n in root if n.tag.endswith('Product'))
 ET.SubElement(product,'{http://schemas.microsoft.com/wix/2006/wi}CustomAction',{'Id':'Unapproved','ExeCommand':'unapproved-command'})
 tree.write(bad,encoding='utf-8')
 try:verify(bad,streams);raise AssertionError('Unknown MSI action admitted')
 except ValueError as e:assert 'INSTALLER_TABLE_OR_STREAM_NOT_APPROVED' in str(e);print('PASS reject added MSI action')
 badapk=d/'test-layout.apk';shutil.copyfile(apk,badapk)
 with zipfile.ZipFile(badapk,'a') as z:z.writestr('res/layout/hidden_test_activity.xml',b'test layout')
 try:inspect_apk(badapk);raise AssertionError('Upstream test layout admitted')
 except ValueError as e:assert 'TEST_RESOURCE_IN_PUBLIC_APK' in str(e);print('PASS reject upstream test layout')
print('PASS 6/6 negative real-package controls; originals untouched')
