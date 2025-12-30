Write-Host "================================================" -ForegroundColor Red
Write-Host "  CRITICAL: Cleaning Sensitive Data from Git  " -ForegroundColor Red  
Write-Host "================================================" -ForegroundColor Red
Write-Host ""

$remoteBranches = git branch -r 2>$null
if ($remoteBranches -match "origin/main") 
{
    Write-Host "WARNING: You have already pushed to GitHub!" -ForegroundColor Red
    Write-Host "If your credentials are on GitHub, you MUST:" -ForegroundColor Yellow
    Write-Host "  1. DELETE the GitHub repository immediately" -ForegroundColor Yellow
    Write-Host "  2. CHANGE all exposed passwords" -ForegroundColor Yellow
    Write-Host "  3. Revoke Gmail App Password" -ForegroundColor Yellow
    Write-Host ""
    $continue = Read-Host "Have you deleted the GitHub repo and changed credentials? (yes/no)"
    if ($continue -ne "yes") 
    {
        Write-Host "Please do that first, then run this script again." -ForegroundColor Red
        exit 1
    }
}

Write-Host "Step 1: Backing up your current configuration files..." -ForegroundColor Green
if (Test-Path "src/java/hibernate/hibernate.cfg.xml") 
{
    Copy-Item "src/java/hibernate/hibernate.cfg.xml" "hibernate.cfg.xml.backup" -Force
    Write-Host "  ✓ Backed up hibernate.cfg.xml" -ForegroundColor Green
}
if (Test-Path "src/java/model/Mail.java") 
{
    Copy-Item "src/java/model/Mail.java" "Mail.java.backup" -Force
    Write-Host "  ✓ Backed up Mail.java" -ForegroundColor Green
}

Write-Host ""
Write-Host "Step 2: Removing sensitive files from git tracking..." -ForegroundColor Green
git rm --cached -r build/ 2>$null
git rm --cached src/java/hibernate/hibernate.cfg.xml 2>$null
git rm --cached src/java/model/Mail.java 2>$null
Write-Host "  ✓ Removed from git tracking" -ForegroundColor Green

Write-Host ""
Write-Host "Step 3: Adding new security files..." -ForegroundColor Green
git add .gitignore
git add SECURITY.md
git add SETUP.md
git add GIT_SAFETY_GUIDE.md
git add README.md
git add src/java/hibernate/hibernate.cfg.xml.template
git add src/java/model/Mail.java.template
Write-Host "  ✓ Added security documentation" -ForegroundColor Green

Write-Host ""
Write-Host "Step 4: Committing changes..." -ForegroundColor Green
git commit -m "Security: Remove sensitive config files, add templates and .gitignore"
Write-Host "  ✓ Changes committed" -ForegroundColor Green

Write-Host ""
Write-Host "Step 5: Removing sensitive files from git history..." -ForegroundColor Green
Write-Host "  This may take a moment..." -ForegroundColor Yellow

$filterCommand = "git rm --cached --ignore-unmatch src/java/hibernate/hibernate.cfg.xml src/java/model/Mail.java build/web/WEB-INF/classes/hibernate/hibernate.cfg.xml"
git filter-branch --force --index-filter $filterCommand --prune-empty --tag-name-filter cat -- --all

Write-Host "  ✓ Removed from git history" -ForegroundColor Green

Write-Host ""
Write-Host "Step 6: Cleaning up..." -ForegroundColor Green
git reflog expire --expire=now --all
git gc --prune=now --aggressive
Write-Host "  ✓ Git cleanup complete" -ForegroundColor Green

Write-Host ""
Write-Host "Step 7: Restoring your configuration files (not tracked by git)..." -ForegroundColor Green
if (Test-Path "hibernate.cfg.xml.backup") 
{
    Copy-Item "hibernate.cfg.xml.backup" "src/java/hibernate/hibernate.cfg.xml" -Force
    Remove-Item "hibernate.cfg.xml.backup"
    Write-Host "  ✓ Restored hibernate.cfg.xml" -ForegroundColor Green
}
if (Test-Path "Mail.java.backup") 
{
    Copy-Item "Mail.java.backup" "src/java/model/Mail.java" -Force
    Remove-Item "Mail.java.backup"
    Write-Host "  ✓ Restored Mail.java" -ForegroundColor Green
}

Write-Host ""
Write-Host "================================================" -ForegroundColor Green
Write-Host "  ✓ CLEANUP COMPLETE!" -ForegroundColor Green
Write-Host "================================================" -ForegroundColor Green
Write-Host ""
Write-Host "What happened:" -ForegroundColor Cyan
Write-Host "  • Sensitive files removed from git history" -ForegroundColor White
Write-Host "  • .gitignore added to prevent future accidents" -ForegroundColor White
Write-Host "  • Template files added for others to use" -ForegroundColor White
Write-Host "  • Your working config files restored (not in git)" -ForegroundColor White
Write-Host ""
Write-Host "Next steps:" -ForegroundColor Cyan
Write-Host "  1. Verify: git status (should NOT show hibernate.cfg.xml or Mail.java)" -ForegroundColor White
Write-Host "  2. Verify: git log --all -- src/java/model/Mail.java (should be empty)" -ForegroundColor White
Write-Host "  3. If you had pushed to GitHub: DELETE that repo" -ForegroundColor White
Write-Host "  4. CHANGE all exposed credentials:" -ForegroundColor Yellow
Write-Host "     - Database password" -ForegroundColor Yellow
Write-Host "     - Gmail App Password (revoke and create new)" -ForegroundColor Yellow
Write-Host "  5. Create NEW GitHub repository and push clean code" -ForegroundColor White
Write-Host ""
Write-Host "To push to new GitHub repo:" -ForegroundColor Cyan
Write-Host "  git remote remove origin (if exists)" -ForegroundColor White
Write-Host "  git remote add origin https://github.com/YOUR_USERNAME/YOUR_REPO.git" -ForegroundColor White
Write-Host "  git push -u origin main --force" -ForegroundColor White
Write-Host ""
Write-Host "⚠️  IMPORTANT: Always run 'git status' before committing!" -ForegroundColor Red
Write-Host ""
