# Quick Start - Safe GitHub Upload

## Step 1: Clean Up (5 minutes)

```powershell
cd "c:\Users\Dell\Documents\NetBeansProjects\Catelier"
.\clean-git-history.ps1
```

Wait for it to complete, then verify:

```powershell
git status  # Should NOT show hibernate.cfg.xml or Mail.java
```

## Step 2: Create GitHub Repo

1. Go to https://github.com/new
2. Name: `catelier` or `catelier-ecommerce`
3. **Don't** check "Add README" or ".gitignore"
4. Click "Create repository"

## Step 3: Push Code

```powershell
# If you had an old origin, remove it
git remote remove origin

# Add your new GitHub repo
git remote add origin https://github.com/YOUR_USERNAME/catelier.git

# Push everything
git push -u origin main --force
```

## Step 4: Verify on GitHub

Visit your repo and check:
- ✅ README.md looks good
- ✅ No hibernate.cfg.xml in src/java/hibernate/
- ✅ No Mail.java in src/java/model/
- ✅ You see .template files instead
- ✅ SETUP.md, SECURITY.md are there

## Done! 🎉

Your project is now safely on GitHub with:
- No exposed credentials
- Professional documentation
- Setup instructions for others
- Security best practices

## If Someone Clones Your Repo

They'll need to:
1. Copy .template files to actual files
2. Add their own credentials
3. Follow SETUP.md instructions

---

**Tip**: Add a nice description and topics to your GitHub repo!

**Topics to add**: `java` `hibernate` `ecommerce` `mysql` `servlet` `jsp` `bootstrap` `payhere` `cat-products`
