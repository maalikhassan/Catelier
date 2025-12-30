# Manual Git Cleanup Steps
# Run these commands one by one in PowerShell

# Step 1: Check if you've pushed to GitHub
git remote -v
# If you see "origin" pointing to GitHub and you've pushed, DELETE that repository NOW!

# Step 2: Backup your configuration files
Copy-Item "src/java/hibernate/hibernate.cfg.xml" "hibernate.cfg.xml.backup" -Force
Copy-Item "src/java/model/Mail.java" "Mail.java.backup" -Force
Write-Host "✓ Configuration files backed up"

# Step 3: Remove sensitive files from git tracking
git rm --cached -r build/
git rm --cached src/java/hibernate/hibernate.cfg.xml
git rm --cached src/java/model/Mail.java
Write-Host "✓ Files removed from tracking"

# Step 4: Add new security files
git add .gitignore
git add SECURITY.md
git add SETUP.md
git add GIT_SAFETY_GUIDE.md
git add README.md
git add URGENT_READ_FIRST.md
git add QUICK_START.md
git add src/java/hibernate/hibernate.cfg.xml.template
git add src/java/model/Mail.java.template
Write-Host "✓ Security files added"

# Step 5: Commit these changes
git commit -m "Security: Remove sensitive config files, add templates and .gitignore"
Write-Host "✓ Changes committed"

# Step 6: Remove files from git history (THIS IS THE IMPORTANT PART)
git filter-branch --force --index-filter "git rm --cached --ignore-unmatch src/java/hibernate/hibernate.cfg.xml src/java/model/Mail.java build/web/WEB-INF/classes/hibernate/hibernate.cfg.xml" --prune-empty --tag-name-filter cat -- --all
Write-Host "✓ Files removed from history"

# Step 7: Clean up git
git reflog expire --expire=now --all
git gc --prune=now --aggressive
Write-Host "✓ Git cleanup complete"

# Step 8: Restore your configuration files (NOT tracked by git)
Copy-Item "hibernate.cfg.xml.backup" "src/java/hibernate/hibernate.cfg.xml" -Force
Copy-Item "Mail.java.backup" "src/java/model/Mail.java" -Force
Remove-Item "hibernate.cfg.xml.backup"
Remove-Item "Mail.java.backup"
Write-Host "✓ Configuration files restored"

Write-Host ""
Write-Host "================================================" -ForegroundColor Green
Write-Host "  ✓ CLEANUP COMPLETE!" -ForegroundColor Green
Write-Host "================================================" -ForegroundColor Green
Write-Host ""
Write-Host "Now verify:"
Write-Host "  git status  # Should NOT show hibernate.cfg.xml or Mail.java"
Write-Host "  git log --all -- src/java/model/Mail.java  # Should be empty"
