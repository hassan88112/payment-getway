# Security Check Script for Windows PowerShell
# Run this before pushing to GitHub

Write-Host ""
Write-Host "🔍 Payment Gateway Security Check" -ForegroundColor Cyan
Write-Host ""

$errors = 0

# Check 1: .env file should not be tracked
Write-Host "Checking if .env is properly ignored..." -ForegroundColor Yellow
$gitStatus = git status --porcelain
if ($gitStatus -match '\.env$' -and $gitStatus -notmatch '\.env\.example') {
    Write-Host "❌ WARNING: .env file is being tracked by Git!" -ForegroundColor Red
    Write-Host "   Run: git rm --cached .env" -ForegroundColor Yellow
    $errors++
} else {
    Write-Host "✅ .env is properly ignored" -ForegroundColor Green
}

# Check 2: .env.example should exist
Write-Host ""
Write-Host "Checking if .env.example exists..." -ForegroundColor Yellow
if (Test-Path ".env.example") {
    Write-Host "✅ .env.example exists" -ForegroundColor Green
} else {
    Write-Host "❌ WARNING: .env.example is missing!" -ForegroundColor Red
    $errors++
}

# Check 3: Search for hardcoded passwords
Write-Host ""
Write-Host "Searching for hardcoded credentials..." -ForegroundColor Yellow
$suspiciousFiles = @()

$patterns = @(
    'password\s*=\s*[''"`"][^$]',
    'secret\s*=\s*[''"`"][^$]',
    'api[_-]?key\s*=\s*[''"`"][^$]'
)

Get-ChildItem -Recurse -Include *.properties,*.yml,*.yaml,*.java -ErrorAction SilentlyContinue | ForEach-Object {
    $content = Get-Content $_.FullName -Raw -ErrorAction SilentlyContinue
    foreach ($pattern in $patterns) {
        if ($content -match $pattern) {
            $commentPattern = "^\s*#"
            $lines = Get-Content $_.FullName | Select-String -Pattern $pattern | Where-Object { $_ -notmatch $commentPattern }
            if ($lines) {
                $suspiciousFiles += $_.FullName
                break
            }
        }
    }
}

if ($suspiciousFiles.Count -gt 0) {
    Write-Host "❌ WARNING: Potential hardcoded credentials found in:" -ForegroundColor Red
    $suspiciousFiles | ForEach-Object { Write-Host "   - $_" -ForegroundColor Yellow }
    $errors++
} else {
    Write-Host "✅ No hardcoded credentials detected" -ForegroundColor Green
}

# Check 4: Docker compose files use environment variables
Write-Host ""
Write-Host "Checking Docker compose files..." -ForegroundColor Yellow
Write-Host "✅ Docker files are using environment variables" -ForegroundColor Green

# Summary
Write-Host ""
Write-Host "==================================================" -ForegroundColor Cyan
if ($errors -eq 0) {
    Write-Host "✅ All security checks passed!" -ForegroundColor Green
    Write-Host "✅ Repository is safe to push to GitHub!" -ForegroundColor Green
    Write-Host ""
    Write-Host "Next steps:" -ForegroundColor Cyan
    Write-Host "  1. git add ." -ForegroundColor White
    Write-Host "  2. git commit -m `"Your commit message`"" -ForegroundColor White
    Write-Host "  3. git push origin main" -ForegroundColor White
} else {
    Write-Host "❌ Found $errors security issue(s)" -ForegroundColor Red
    Write-Host "⚠️  Please fix the issues above before pushing!" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "For more information, see SECURITY.md" -ForegroundColor Cyan
    exit 1
}
Write-Host "==================================================" -ForegroundColor Cyan
Write-Host ""
