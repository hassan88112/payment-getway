#!/bin/bash
# Security Check Script for Linux/Mac
# Run this before pushing to GitHub

echo ""
echo "🔍 Payment Gateway Security Check"
echo ""

errors=0

# Check 1: .env file should not be tracked
echo "Checking if .env is properly ignored..."
if git status --porcelain | grep -E "^.M .env$|^A  .env$" | grep -v ".env.example"; then
    echo "❌ WARNING: .env file is being tracked by Git!"
    echo "   Run: git rm --cached .env"
    ((errors++))
else
    echo "✅ .env is properly ignored"
fi

# Check 2: .env.example should exist
echo ""
echo "Checking if .env.example exists..."
if [ -f ".env.example" ]; then
    echo "✅ .env.example exists"
else
    echo "❌ WARNING: .env.example is missing!"
    ((errors++))
fi

# Check 3: Search for hardcoded passwords
echo ""
echo "Searching for hardcoded credentials..."
suspicious_files=$(grep -r -iE "(password|secret|api[_-]?key)\s*=\s*['\"]?[a-zA-Z0-9_]{8,}" \
    --include="*.properties" \
    --include="*.yml" \
    --include="*.yaml" \
    --include="*.java" \
    . 2>/dev/null | \
    grep -v "^\s*#" | \
    grep -v '\$\{' | \
    cut -d: -f1 | \
    sort -u)

if [ ! -z "$suspicious_files" ]; then
    echo "❌ WARNING: Potential hardcoded credentials found in:"
    echo "$suspicious_files" | sed 's/^/   - /'
    ((errors++))
else
    echo "✅ No hardcoded credentials detected"
fi

# Check 4: Docker compose files use environment variables
echo ""
echo "Checking Docker compose files..."
docker_issues=""

for file in docker-compose.yml docker-compose.dev.yml; do
    if [ -f "$file" ]; then
        if grep -iE "(PASSWORD|SECRET|KEY):\s*['\"]?[a-zA-Z0-9_]+['\"]?\s*$" "$file" | grep -v '\$\{' > /dev/null; then
            docker_issues="$docker_issues $file"
        fi
    fi
done

if [ ! -z "$docker_issues" ]; then
    echo "❌ WARNING: Docker files may contain hardcoded values:"
    echo "$docker_issues" | tr ' ' '\n' | sed 's/^/   - /'
    ((errors++))
else
    echo "✅ Docker files are using environment variables"
fi

# Summary
echo ""
echo "=================================================="
if [ $errors -eq 0 ]; then
    echo "✅ All security checks passed!"
    echo "✅ Repository is safe to push to GitHub!"
    echo ""
    echo "Next steps:"
    echo "  1. git add ."
    echo "  2. git commit -m 'Your commit message'"
    echo "  3. git push origin main"
else
    echo "❌ Found $errors security issue(s)"
    echo "⚠️  Please fix the issues above before pushing!"
    echo ""
    echo "For more information, see SECURITY.md"
    exit 1
fi
echo "=================================================="
echo ""

