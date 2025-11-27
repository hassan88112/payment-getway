# Security Best Practices

## 🔒 Overview

This document outlines security best practices for the Payment Gateway project to ensure no sensitive information is exposed in the repository.

---

## ✅ What Should Be Pushed to GitHub

### Safe to Push:
- ✅ **Source code** (`src/` directory)
- ✅ **Configuration templates** (`.env.example`)
- ✅ **Docker files** (`Dockerfile`, `docker-compose.yml`, `docker-compose.dev.yml`)
  - **ONLY if they use environment variables** (no hardcoded credentials)
- ✅ **Documentation** (`README.md`, `*.md` files)
- ✅ **Build files** (`pom.xml`)
- ✅ **Scripts** (`start.sh`, `start.bat`)
- ✅ **Database migrations** (`src/main/resources/db/migration/`)
- ✅ **Application properties** (`application.properties`)
  - **ONLY if using `${ENV_VAR}` syntax** (no hardcoded secrets)

---

## ❌ What Should NEVER Be Pushed to GitHub

### Never Push:
- ❌ **`.env` file** (contains real credentials)
- ❌ **Any file with hardcoded passwords**
- ❌ **API keys or tokens**
- ❌ **Database credentials**
- ❌ **SSL certificates or private keys**
- ❌ **`application-*.properties`** with real credentials
- ❌ **Any backup files** containing sensitive data
- ❌ **IDE-specific files** with credentials (already in `.gitignore`)

---

## 🛡️ Security Checklist Before Pushing

Before pushing to GitHub, verify:

1. **Check `.gitignore` is working:**
   ```bash
   git status
   # Ensure .env is NOT listed
   ```

2. **Search for hardcoded passwords:**
   ```bash
   # PowerShell
   Get-ChildItem -Recurse -Include *.properties,*.yml,*.yaml,*.java | Select-String -Pattern "password.*=.*[^$]" -CaseSensitive:$false
   
   # Linux/Mac
   grep -r -i "password.*=.*[^$]" --include="*.properties" --include="*.yml" --include="*.java" .
   ```

3. **Search for API keys:**
   ```bash
   # PowerShell
   Get-ChildItem -Recurse -Include *.properties,*.yml,*.yaml,*.java | Select-String -Pattern "(api[_-]?key|secret[_-]?key|token).*=.*[^$]" -CaseSensitive:$false
   
   # Linux/Mac
   grep -r -iE "(api[_-]?key|secret[_-]?key|token).*=.*[^$]" --include="*.properties" --include="*.yml" --include="*.java" .
   ```

4. **Verify environment variables are used:**
   ```bash
   # All sensitive configs should use ${VARIABLE_NAME} format
   # ✅ GOOD: password=${DB_PASSWORD}
   # ❌ BAD:  password=mypassword123
   ```

---

## 🔐 Secure Configuration Guidelines

### 1. Database Configuration
**✅ CORRECT (using environment variables):**
```properties
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
```

**❌ WRONG (hardcoded credentials):**
```properties
spring.datasource.username=root
spring.datasource.password=mypassword123
```

### 2. Docker Compose Configuration
**✅ CORRECT:**
```yaml
environment:
  MYSQL_PASSWORD: ${DB_PASSWORD}
  MYSQL_ROOT_PASSWORD: ${DB_ROOT_PASSWORD}
```

**❌ WRONG:**
```yaml
environment:
  MYSQL_PASSWORD: password123
  MYSQL_ROOT_PASSWORD: rootpass456
```

### 3. API Keys
**✅ CORRECT:**
```properties
payment.gateway.stripe.secret-key=${STRIPE_SECRET_KEY}
```

**❌ WRONG:**
```properties
payment.gateway.stripe.secret-key=sk_live_1234567890abcdef
```

---

## 📝 Setting Up for New Team Members

When someone clones the repository:

1. **Copy the template:**
   ```bash
   cp .env.example .env
   ```

2. **Fill in real credentials in `.env`:**
   ```env
   DB_PASSWORD=their_actual_password
   STRIPE_SECRET_KEY=sk_test_their_actual_key
   # ... etc
   ```

3. **Verify `.env` is ignored:**
   ```bash
   git status
   # .env should NOT appear in the list
   ```

---

## 🔍 How to Check for Accidentally Committed Secrets

### Before Committing:
```bash
# View what will be committed
git diff --cached

# Search staged files for potential secrets
git diff --cached | grep -iE "(password|secret|key|token)"
```

### If You Accidentally Committed a Secret:

**⚠️ IMPORTANT:** If you already pushed a secret to GitHub:

1. **Immediately revoke/regenerate the compromised credential**
   - Change database passwords
   - Regenerate API keys
   - Update tokens

2. **Remove from Git history** (if just committed locally):
   ```bash
   # If not pushed yet
   git reset HEAD~1
   git add <files>
   git commit -m "Your message"
   ```

3. **If already pushed to GitHub:**
   - You must assume the secret is compromised
   - Immediately revoke and regenerate
   - Consider using tools like `git-filter-repo` to clean history (advanced)
   - Notify your team

---

## 🐳 Docker & Docker Compose Security

### Safe Practices:

1. **Use `.env` file with docker-compose:**
   ```bash
   docker-compose up -d
   # Automatically reads .env file
   ```

2. **Never commit docker-compose overrides with credentials:**
   - ❌ Don't create `docker-compose.local.yml` with secrets and commit it
   - ✅ Use `.env` file instead (it's already in `.gitignore`)

3. **Use secrets for production:**
   ```yaml
   # For production, use Docker secrets instead of env vars
   secrets:
     db_password:
       external: true
   ```

---

## 📋 Pre-Push Verification Script

Create a git pre-push hook to automatically check:

```bash
# .git/hooks/pre-push
#!/bin/bash

echo "🔍 Checking for potential secrets..."

# Check for common patterns
if git diff origin/main..HEAD | grep -iE "(password|secret|key).*=.*['\"]?[a-zA-Z0-9]{8,}"; then
    echo "❌ Potential secret detected! Please review your changes."
    exit 1
fi

echo "✅ No obvious secrets detected."
exit 0
```

---

## 🚨 Emergency Response

If you discover a committed secret:

1. ⚠️ **IMMEDIATELY revoke the credential**
2. 🔄 Generate a new credential
3. 📝 Update `.env` locally (never commit)
4. 🧹 Clean Git history if necessary
5. 📢 Notify team members
6. 📊 Review access logs for suspicious activity

---

## 📚 Additional Resources

- [GitHub: Removing sensitive data](https://docs.github.com/en/authentication/keeping-your-account-and-data-secure/removing-sensitive-data-from-a-repository)
- [OWASP: Secrets Management](https://cheatsheetseries.owasp.org/cheatsheets/Secrets_Management_Cheat_Sheet.html)
- [12-Factor App: Config](https://12factor.net/config)

---

## ✅ Current Repository Security Status

- ✅ `.env` is in `.gitignore`
- ✅ `.env.example` provides template
- ✅ `application.properties` uses environment variables
- ✅ Docker files use environment variables
- ✅ No hardcoded credentials in source code

**Repository is safe to push to GitHub! 🚀**

