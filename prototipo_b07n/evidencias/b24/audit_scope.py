"""Read-only comparison with the authorized B23 base; no remote Git operations."""
import json
import subprocess
from pathlib import Path

root = Path(__file__).resolve().parents[3]
base = "246fffd36a4653218e4cd9917c9c4afc56b26dc4"


def git(*args):
    return subprocess.check_output(["git", *args], cwd=root, text=True, encoding="utf-8").strip()


shared = "prototipo_b07n/shared/src/main/kotlin/eu/euskera/prototype/"
desktop = "prototipo_b07n/desktop/"
patterns = [shared + name for name in (
    "Audio*.kt", "Guided*.kt", "Fsrs5.kt", "CardReview.kt", "ReviewPanel.kt", "Store.kt", "Vocabulary.kt")]
patterns += [desktop + "src/main/kotlin/eu/euskera/prototype/" + name for name in (
    "DesktopAudio.kt", "PitchPreservingTempo.kt", "PersonalPracticeCatalog.kt")]
patterns += [desktop + "src/test/kotlin/eu/euskera/prototype/" + name for name in (
    "WindowsUiSmoke.kt", "PersonalPracticeWindowsCheck.kt", "GuidedConsultationWindowsCheck.kt", "GuidedTurnPracticeWindowsCheck.kt")]
patterns += [desktop + "src/main/resources/personal-practice", "contenido_personal_b20",
             "prototipo_b07n/evidencias/b13/MATRIZ_MANUAL.md"]
files = git("ls-files", "--", *patterns).splitlines()
checks = []
for path in files:
    original = git("rev-parse", f"{base}:{path}")
    current = git("hash-object", f"--path={path}", path)
    checks.append(dict(path=path, base_blob=original, current_blob=current, unchanged=original == current))
result = dict(base=base, head=git("rev-parse", "HEAD"), branch=git("branch", "--show-current"),
              checked=len(checks), all_unchanged=all(c["unchanged"] for c in checks), files=checks)
Path(__file__).with_name("ALCANCE_CONSERVADO.json").write_text(json.dumps(result, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
print(f"Scope: {len(checks)} files, all unchanged={result['all_unchanged']}; branch={result['branch']}; HEAD={result['head']}")
assert files and result["all_unchanged"]
