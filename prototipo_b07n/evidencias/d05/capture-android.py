"""Preserve only synthetic D05 screenshots from the explicitly chosen test emulator."""
from pathlib import Path
import re
import subprocess
import sys

serial = sys.argv[1]
assert re.fullmatch(r'emulator-[0-9]+', serial)
adb = 'C:/Users/USUARIO/AppData/Local/Android/Sdk/platform-tools/adb.exe'
out = Path(__file__).resolve().parent / 'android'
out.mkdir(exist_ok=True)
for name in ['input', 'transfer']:
    result = subprocess.run([adb, '-s', serial, 'exec-out', 'run-as', 'eu.euskera.prototype.uxtest',
                             'cat', f'cache/study-d05-{name}.png'], capture_output=True, check=True, timeout=30)
    assert result.stdout.startswith(b'\x89PNG\r\n\x1a\n')
    (out / f'{name}.png').write_bytes(result.stdout)
    print(f'PASS synthetic Android screenshot: {name}')
