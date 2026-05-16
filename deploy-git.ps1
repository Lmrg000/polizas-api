$ErrorActionPreference = "Stop"
$log = Join-Path $PSScriptRoot "deploy-log.txt"
function Log($msg) { "$(Get-Date -Format o) $msg" | Tee-Object -FilePath $log -Append }

Set-Location $PSScriptRoot
Log "PWD: $(Get-Location)"

if (-not (Test-Path .git)) {
    Log "git init..."
    git init 2>&1 | ForEach-Object { Log $_ }
}

Log "git status:"
git status 2>&1 | ForEach-Object { Log $_ }

Log "git add..."
git add -A 2>&1 | ForEach-Object { Log $_ }

$status = git status --porcelain 2>&1
if ($status) {
    Log "git commit..."
    git commit -m "feat: API gestion de polizas - prueba tecnica modulo 2" 2>&1 | ForEach-Object { Log $_ }
} else {
    Log "Nothing to commit or already committed"
}

$remotes = git remote 2>&1
if ($remotes -notmatch "origin") {
    Log "git remote add origin..."
    git remote add origin https://github.com/Lmrg000/polizas-api.git 2>&1 | ForEach-Object { Log $_ }
}

Log "git branch -M main..."
git branch -M main 2>&1 | ForEach-Object { Log $_ }

Log "git push..."
git push -u origin main 2>&1 | ForEach-Object { Log $_ }

Log "DONE"
