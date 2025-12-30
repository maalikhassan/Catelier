# Security Policy

## Before Committing to GitHub

This document outlines the security measures taken to protect sensitive information in this project.

## Protected Files

The following files contain sensitive credentials and are **excluded from version control**:

1. **`src/java/hibernate/hibernate.cfg.xml`**
   - Contains: Database connection credentials
   - Template: `hibernate.cfg.xml.template` is provided
   
2. **`src/java/model/Mail.java`**
   - Contains: Gmail SMTP credentials
   - Template: `Mail.java.template` is provided

3. **Build outputs**
   - All files in `build/` and `dist/` directories

## For Repository Maintainers

### Before First Commit

Run this checklist:

```bash
# 1. Verify .gitignore is in place
cat .gitignore

# 2. Check that sensitive files are ignored
git status

# 3. Ensure templates are present
ls src/java/hibernate/*.template
ls src/java/model/*.template

# 4. Verify no credentials in tracked files
git grep -i "password"
git grep -i "smtp"
```

### Checking for Accidentally Committed Secrets

```bash
# Search for potential secrets in git history
git log -p | grep -i "password"
git log -p | grep -i "smtp"
```

### If Credentials Were Committed

If you accidentally committed credentials:

1. **Remove from history:**
   ```bash
   # Use git-filter-repo (recommended)
   git filter-repo --path src/java/hibernate/hibernate.cfg.xml --invert-paths
   git filter-repo --path src/java/model/Mail.java --invert-paths
   ```

2. **Change all exposed credentials immediately:**
   - Database password
   - Email password (revoke and regenerate App Password)
   - Admin credentials
   - Any API keys

3. **Force push (if already pushed):**
   ```bash
   git push origin --force --all
   ```

## Hardcoded Credentials Warning

⚠️ **Known hardcoded credentials that should be addressed:**

1. **Admin Login** (`src/java/controller/AdminSignIn.java`)
   - Currently hardcoded in the servlet
   - **TODO**: Move to database-based authentication
   - **Mitigation**: Change default credentials after deployment

2. **PayHere Keys** (if any)
   - Check payment-related files for exposed keys
   - Use environment variables in production

## Security Best Practices

### For Development

✅ **DO:**
- Use template files for configuration
- Store credentials in local, untracked files
- Use environment variables where possible
- Keep sensitive files in `.gitignore`
- Regularly check `git status` before committing

❌ **DON'T:**
- Commit real passwords or API keys
- Share your `.cfg.xml` or `Mail.java` files
- Post screenshots containing credentials
- Use the same credentials in production and development

### For Production Deployment

1. **Use environment variables:**
   ```java
   String dbPassword = System.getenv("DB_PASSWORD");
   String emailPassword = System.getenv("EMAIL_APP_PASSWORD");
   ```

2. **Use secret management tools:**
   - AWS Secrets Manager
   - Azure Key Vault
   - HashiCorp Vault
   - Kubernetes Secrets

3. **Implement proper authentication:**
   - Move admin credentials to database
   - Add password hashing (BCrypt)
   - Implement password reset functionality
   - Add rate limiting for login attempts

## Reporting Security Issues

If you find a security vulnerability:

1. **DO NOT** open a public GitHub issue
2. Email the maintainer privately (if this becomes a public project)
3. Provide detailed steps to reproduce
4. Wait for confirmation before public disclosure

## Updates

This security policy should be reviewed and updated:
- When adding new configuration files
- When integrating new services
- After security incidents
- At least quarterly

## Additional Resources

- [GitHub Security Best Practices](https://docs.github.com/en/code-security)
- [OWASP Top 10](https://owasp.org/www-project-top-ten/)
- [Git Secrets Tool](https://github.com/awslabs/git-secrets)

---

Last Updated: December 31, 2025
