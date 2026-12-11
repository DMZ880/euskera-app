param(
    [ValidateSet('Logic','Windows','Package')][string]$Block='Logic'
)
$ErrorActionPreference='Stop'
# Job start (UTC): the verifier rejects any report older than this run.
$started=[datetime]::UtcNow.AddSeconds(-1).ToString('o')
$root=Split-Path (Split-Path $PSScriptRoot -Parent) -Parent
Push-Location $root
try {
    switch($Block) {
        # --rerun-tasks: an UP-TO-DATE test task executes nothing and must never count as a green run.
        'Logic' { $tasks=@(':desktop:test','--rerun-tasks') }
        'Windows' { $tasks=@(':desktop:personalDataWindows',':desktop:studyExperienceWindows',':desktop:busA2Windows',':desktop:uiSmoke') }
        'Package' {
            # 0.4.0 onwards: Windows only, written to entrega/Personal-0.4.0. Never rebuilds or replaces entrega/Personal-0.3.0.
            & ./evidencias/personal_0.4.0/package-windows.ps1
            if($LASTEXITCODE) { throw "Empaquetado 0.4.0 falló: $LASTEXITCODE" }
            return
        }
    }
    & ./evidencias/b13/run-checks.ps1 -Tasks $tasks
    $gradleExit=$LASTEXITCODE
    if($Block -eq 'Logic') {
        # Same verifier as CI: fresh JUnit XML, non-empty, every required suite executed, no failures, no unapproved skips.
        $commit=git rev-parse HEAD
        python -I -X utf8 ../ci/verify_test_results.py --manifest ../ci/required_checks.json --job logic-local --junit-root desktop/build/test-results/test --not-before $started --tested-commit $commit --run-id "local-$started" --output build/reports/ci/logic-summary.json
        $verifierExit=$LASTEXITCODE
        if($gradleExit) { throw "Gradle falló: $gradleExit (verificador: $verifierExit)" }
        if($verifierExit) { throw "El verificador de resultados rechazó la ejecución: $verifierExit" }
    }
    if($gradleExit) { throw "Gradle falló: $gradleExit" }
} finally { Pop-Location }
