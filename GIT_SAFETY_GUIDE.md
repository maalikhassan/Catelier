# Quick Commands to Commit Safely to GitHub

## Before Your First Commit

### 1. Verify .gitignore is working
```bash
git status
```
✅ You should NOT see:
- `src/java/hibernate/hibernate.cfg.xml`
- `src/java/model/Mail.java`
- Files in `build/` directory

❌ If you see these files, they're not being ignored!

### 2. Check for sensitive data in tracked files
```bash
# Search for potential passwords
git grep -i "password" -- '*.java' '*.xml'

# Search for email credentials  
git grep -i "smtp" -- '*.java'

# Check for specific sensitive strings
git grep "mysqllol" 
git grep "maalikhassan132"
git grep "luwg oape"
```

### 3. Initialize git and add files
```bash
# Initialize repository
git init

# Add all files (gitignore will exclude sensitive ones)
git add .

# Verify what's being added
git status

# Check the diff to be absolutely sure
git diff --cached
```

### 4. Make your first commit
```bash
git commit -m "Initial commit - Catelier e-commerce project"
```

## Connecting to GitHub

### Create a new repository on GitHub
1. Go to github.com
2. Click "New repository"
3. Name it "Catelier" or "catelier-ecommerce"
4. **DO NOT** initialize with README (you already have one)
5. **DO NOT** add .gitignore (you already have one)
6. Create repository

### Push to GitHub
```bash
# Add GitHub remote
git remote add origin https://github.com/YOUR_USERNAME/YOUR_REPO_NAME.git

# Push to GitHub
git branch -M main
git push -u origin main
```

## Quick Safety Checks

### Before each commit:
```bash
# Always check what you're committing
git status
git diff

# Search for accidentally added credentials
git diff --cached | grep -i "password"
git diff --cached | grep -i "smtp"
```

### If you accidentally added sensitive files:
```bash
# Remove from staging (before commit)
git reset HEAD src/java/hibernate/hibernate.cfg.xml
git reset HEAD src/java/model/Mail.java

# Or remove all staged files and re-add carefully
git reset HEAD .
git add .
```

### If you already committed sensitive data:
```bash
# Remove the file from git history (BEFORE pushing)
git rm --cached src/java/hibernate/hibernate.cfg.xml
git commit --amend -m "Initial commit - removed sensitive files"

# If already pushed to GitHub - YOU MUST:
# 1. Delete the repository on GitHub
# 2. Change all exposed credentials immediately
# 3. Create a new repository with cleaned history
```

## Useful Git Commands

### View .gitignore in action
```bash
# See all files (including ignored)
git status --ignored

# Verify a specific file is ignored
git check-ignore -v src/java/hibernate/hibernate.cfg.xml
# Should output: .gitignore:18:src/java/hibernate/hibernate.cfg.xml
```

### Clean working directory
```bash
# Remove untracked files (be careful!)
git clean -fd

# Dry run first to see what would be deleted
git clean -fdn
```

### View commit history
```bash
# See all commits
git log --oneline

# See files changed in each commit
git log --stat
```

## Common Scenarios

### Scenario 1: "I already committed but haven't pushed"
```bash
# Remove file from last commit
git rm --cached src/java/model/Mail.java
git commit --amend --no-edit
```

### Scenario 2: "I already pushed to GitHub!"
1. **Delete the GitHub repository immediately**
2. **Change all exposed credentials:**
   - Database password
   - Gmail app password
   - Any API keys
3. **Start fresh:**
   ```bash
   # Clean git history
   rm -rf .git
   git init
   # Follow "Before Your First Commit" steps above
   ```

### Scenario 3: "I want to check before I push"
```bash
# View what will be pushed
git log origin/main..HEAD

# See the actual changes
git diff origin/main..HEAD
```

## Final Checklist Before Going Public

- [ ] `.gitignore` file is present and configured
- [ ] Template files created (`.template` extension)
- [ ] Real config files are NOT in git (`git status` confirms)
- [ ] No passwords in any committed file (`git grep password`)
- [ ] README.md updated with placeholders only
- [ ] SETUP.md explains how to configure
- [ ] SECURITY.md is present
- [ ] You've tested cloning to a new directory and following SETUP.md
- [ ] All credentials in your working copy are different from any defaults

## Emergency Contact

If you discover you've leaked credentials:

1. **Immediately** change all exposed credentials
2. Delete GitHub repository if credentials were pushed
3. Revoke/regenerate:
   - Gmail App Password
   - Database password
   - Any API keys
4. Start with a clean repository

---

Remember: **When in doubt, don't push!** It's better to double-check than to expose credentials.
