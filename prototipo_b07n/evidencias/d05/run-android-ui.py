"""Bound each real Android UI journey and preserve ANR/timeout failures, never accept them."""
from pathlib import Path
import re
import subprocess
import sys

serial, mode = sys.argv[1:]
assert re.fullmatch(r'emulator-[0-9]+', serial)
assert mode in {'study-ui', 'study-ui-reopen', 'd05-ui', 'd05-ui-reopen'}
adb = 'C:/Users/USUARIO/AppData/Local/Android/Sdk/platform-tools/adb.exe'
command = [adb, '-s', serial, 'shell', 'am', 'instrument', '-w', '-e', 'mode', mode,
           'eu.euskera.prototype.uxtest.test/eu.euskera.prototype.AudioRegressionInstrumentation']
try:
    result = subprocess.run(command, capture_output=True, timeout=180)
    output = (result.stdout + result.stderr).decode('utf-8', errors='replace')
    failed = result.returncode != 0 or bool(re.search(
        r'(?m)^FAIL\b|INSTRUMENTATION_FAILED|Process crashed|shortMsg=|longMsg=|INSTRUMENTATION_CODE:\s*0|timed out', output))
    failed = failed or not re.search(r'PASS[^\n]*checkpoint', output)
except subprocess.TimeoutExpired as error:
    output = ((error.stdout or b'') + (error.stderr or b'')).decode('utf-8', errors='replace')
    output += '\nFAIL UI_JOURNEY_TIMEOUT: 180 seconds; test app stopped, no acceptance.\n'
    failed = True
if failed:
    subprocess.run([adb, '-s', serial, 'shell', 'am', 'force-stop', 'eu.euskera.prototype.uxtest'], timeout=30, check=False)
(Path(__file__).parent / f'ANDROID-{mode}.txt').write_text(output, encoding='utf-8')
print(output)
raise SystemExit(1 if failed else 0)
