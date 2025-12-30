# Setup Instructions for Developers

This document contains instructions for setting up the Catelier project after cloning from GitHub.

## ⚠️ Important: Configuration Required

Several configuration files contain sensitive credentials and are NOT included in the repository. You must create them from the provided templates.

## Step-by-Step Setup

### 1. Database Configuration

**Create `src/java/hibernate/hibernate.cfg.xml`:**

```bash
# Copy the template
cp src/java/hibernate/hibernate.cfg.xml.template src/java/hibernate/hibernate.cfg.xml
```

Then edit `hibernate.cfg.xml` and replace:
- `your_database_username` with your MySQL username (usually `root`)
- `your_database_password` with your MySQL password

### 2. Email Configuration

**Create `src/java/model/Mail.java`:**

```bash
# Copy the template
cp src/java/model/Mail.java.template src/java/model/Mail.java
```

Then edit `Mail.java` and replace:
- `your_email@gmail.com` with your Gmail address
- `xxxx xxxx xxxx xxxx` with your Gmail App Password

**How to get Gmail App Password:**
1. Go to your [Google Account](https://myaccount.google.com/)
2. Navigate to Security → 2-Step Verification (enable if needed)
3. Scroll down to "App passwords"
4. Select app: Mail, device: Other (Custom name)
5. Generate and copy the 16-character password
6. Paste it in `Mail.java` (remove spaces)

### 3. Admin Credentials

**Edit `src/java/controller/AdminSignIn.java`:**

Change the default admin credentials:
```java
private static final String ADMIN_EMAIL = "your_admin@email.com";
private static final String ADMIN_PASSWORD = "your_secure_password";
```

### 4. Database Setup

```bash
# Login to MySQL
mysql -u root -p

# Run the database script
source catelierDB.sql
```

Or import via MySQL Workbench or phpMyAdmin.

### 5. PayHere Configuration (Optional)

If you're using PayHere payment gateway:
- Sign up at [PayHere](https://www.payhere.lk/)
- Get your Merchant ID and Secret
- Update the credentials in the relevant payment files

### 6. Verify Your Setup

Create a checklist:
- [ ] `hibernate.cfg.xml` created with your database credentials
- [ ] `Mail.java` created with your Gmail App Password
- [ ] Admin credentials updated in `AdminSignIn.java`
- [ ] Database imported successfully
- [ ] All Hibernate JAR files in `lib/` folder
- [ ] GSON library in `lib/` folder

### 7. Build and Run

```bash
# Clean and build
ant clean
ant build

# Deploy to GlassFish or run from NetBeans (F6)
```

## Troubleshooting

### "Configuration file not found"
- Ensure you created the `.xml` and `.java` files from templates
- Check file paths are correct

### "Authentication failed" (Email)
- Verify 2-Step Verification is enabled in Google
- Ensure you're using App Password, not regular password
- Check for typos in email/password

### "Database connection failed"
- Verify MySQL is running
- Check database name is `catelier`
- Verify username/password in `hibernate.cfg.xml`
- Ensure MySQL connector JAR is in `lib/` folder

### "Admin login failed"
- Check credentials in `AdminSignIn.java` match what you're entering
- Credentials are case-sensitive

## Security Reminders

🔒 **NEVER commit these files with real credentials:**
- `src/java/hibernate/hibernate.cfg.xml`
- `src/java/model/Mail.java`

✅ These files are already in `.gitignore` to prevent accidental commits.

## Need Help?

Check the main [README.md](README.md) for:
- Complete feature list
- API documentation
- Project structure
- Troubleshooting guide
