$ErrorActionPreference = 'Stop'
Set-Location "$PSScriptRoot/.."
python benchmark/verify.py
if ($LASTEXITCODE) { throw "Dataset check failed" }
.\gradlew.bat --offline -PfirebaseMode=guest -PgeminiReady=false :app:testDebugUnitTest --tests "*BenchmarkTest.paired" --rerun
if ($LASTEXITCODE) { throw "Benchmark failed" }
python -B benchmark/report.py
if ($LASTEXITCODE) { throw "Report failed" }
