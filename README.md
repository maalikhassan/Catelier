# Catelier - Curated Care for the Cultured Cat 🐱

An elegant e-commerce web application for premium cat care products, built with Java Servlets, Hibernate ORM, and modern web technologies.

## 📋 Table of Contents
- [Overview](#overview)
- [Features](#features)
- [Technologies Used](#technologies-used)
- [Database Schema](#database-schema)
- [Project Structure](#project-structure)
- [Setup Instructions](#setup-instructions)
- [API Endpoints](#api-endpoints)
- [Admin Panel](#admin-panel)
- [Payment Integration](#payment-integration)
- [Email Notifications](#email-notifications)

## 🎯 Overview

Catelier is a full-featured e-commerce platform specializing in cat products across four main categories:
- **Food** - Premium cat nutrition
- **Toys** - Interactive and engaging toys
- **Litter** - Quality litter solutions
- **Grooming** - Cat care and grooming essentials

The application provides a seamless shopping experience with user authentication, cart management, order processing, and an admin dashboard for product and order management.

## ✨ Features

### Customer Features
- **User Authentication**
  - Sign up with email verification
  - Secure login/logout
  - Password validation (minimum 8 characters, uppercase, lowercase, numbers, special characters)
  - Account verification via email OTP

- **Product Browsing**
  - Browse products by category
  - Paginated product listings (12 products per page)
  - Search functionality
  - Single product detailed view
  - Product images

- **Shopping Cart**
  - Add/remove items
  - Update quantities
  - Persistent cart (stored in database)
  - Cart session management

- **Checkout & Orders**
  - Multiple address management
  - Delivery type selection (Standard ₹250 / Express ₹500)
  - Order history tracking
  - Order status updates (Pending, Shipped, Delivered)
  - PayHere payment gateway integration

- **User Profile**
  - Account details management
  - Saved addresses
  - Order history with status

### Admin Features
- **Admin Dashboard**
  - User statistics
  - Order analytics
  - Monthly order charts
  - Product brand distribution
  - User signup trends

- **Product Management**
  - Add new products with images
  - Update existing products
  - Product inventory management
  - Category assignment
  - Image upload support

- **Order Management**
  - View all orders
  - Update order status
  - Order details and shipping information

- **User Management**
  - View all registered users
  - User statistics

## 🛠️ Technologies Used

### Backend
- **Java EE 7** - Core application framework
- **Java Servlets** - HTTP request handling
- **Hibernate 4.3.1** - ORM framework
- **MySQL 8.0.35** - Relational database
- **GSON 2.10.1** - JSON processing
- **JavaMail API** - Email notifications

### Frontend
- **HTML5, CSS3, JavaScript**
- **Bootstrap 5.3.3** - UI framework
- **Bootstrap Icons** - Icon library
- **SweetAlert2** - Alert dialogs
- **Google Fonts** (Cormorant Garamond, Inter)

### Payment
- **PayHere** - Sri Lankan payment gateway

### Build Tool
- **Apache Ant** - Build automation
- **NetBeans** - IDE

## 🗄️ Database Schema

### Main Tables

#### `user`
- User authentication and profile information
- Fields: id, first_name, last_name, email, password, verification, created_at

#### `product`
- Product catalog
- Fields: id, title, description, price, qty, category_id, created_at

#### `category`
- Product categories (Food, Toys, Litter, Grooming)
- Fields: id, name

#### `brands`
- Product brands
- Fields: id, name

#### `cart`
- Shopping cart items
- Fields: id, user_id, product_id, qty

#### `orders`
- Customer orders
- Fields: id, user_id, address_id, created_at, order_status_id

#### `order_item`
- Individual items in orders
- Fields: id, orders_id, product_id, qty, delivery_type_id, rating, review

#### `order_status`
- Order status types (Pending, Shipped, Delivered)
- Fields: id, value

#### `address`
- User delivery addresses
- Fields: id, line_1, line_2, postal_code, city_id, user_id

#### `city`
- Available cities (Colombo, Kandy, Galle)
- Fields: id, name

#### `delivery_type`
- Shipping options
- Fields: id, name, price

#### `shipping_details`
- Order shipping information
- Fields: id, first_name, last_name, mobile, line_1, line_2, city_id, postalcode, order_id, total, shipping_cost, gross_amount

#### `requested_product`
- User product requests
- Fields: id, user_id, name, description, status, created_at

## 📁 Project Structure

```
Catelier/
├── src/
│   ├── java/
│   │   ├── controller/          # Servlets
│   │   │   ├── SignUp.java
│   │   │   ├── SignIn.java
│   │   │   ├── SignOut.java
│   │   │   ├── VerifyAccount.java
│   │   │   ├── AddToCart.java
│   │   │   ├── LoadCartItems.java
│   │   │   ├── UpdateCartQuantity.java
│   │   │   ├── RemoveCartItem.java
│   │   │   ├── Checkout.java
│   │   │   ├── VerifyPayments.java
│   │   │   ├── LoadAllProducts.java
│   │   │   ├── LoadSingleProduct.java
│   │   │   ├── SearchProducts.java
│   │   │   ├── OrderHistory.java
│   │   │   ├── AdminSignIn.java
│   │   │   ├── AdminSignOut.java
│   │   │   ├── SaveProduct.java
│   │   │   ├── UpdateProduct.java
│   │   │   ├── LoadAllOrders.java
│   │   │   ├── UpdateOrderStatus.java
│   │   │   ├── LoadAllUsers.java
│   │   │   ├── DashboardStats.java
│   │   │   └── MonthlyOrderChart.java
│   │   ├── hibernate/           # Entity classes
│   │   │   ├── User.java
│   │   │   ├── Product.java
│   │   │   ├── Category.java
│   │   │   ├── Brands.java
│   │   │   ├── Cart.java
│   │   │   ├── Orders.java
│   │   │   ├── OrderItems.java
│   │   │   ├── OrderStatus.java
│   │   │   ├── Address.java
│   │   │   ├── City.java
│   │   │   ├── DeliveryType.java
│   │   │   ├── ShippingDetails.java
│   │   │   ├── HibernateUtil.java
│   │   │   └── hibernate.cfg.xml
│   │   └── model/               # Utility classes
│   │       ├── Util.java
│   │       ├── Mail.java
│   │       ├── PayHere.java
│   │       ├── SessionFilter.java
│   │       └── AdminSignInCheck.java
│   └── conf/
│       └── MANIFEST.MF
├── web/
│   ├── index.html              # Homepage
│   ├── shop.html               # Product listing
│   ├── single-product.html     # Product details
│   ├── cart-page.html          # Shopping cart
│   ├── sign-in.html            # User login
│   ├── sign-up.html            # User registration
│   ├── verify-account.html     # Email verification
│   ├── my-account.html         # User profile
│   ├── order-history.html      # Order tracking
│   ├── admin-login.html        # Admin login
│   ├── admin.html              # Admin dashboard
│   ├── product-update.html     # Product management
│   ├── assets/
│   │   ├── css/                # Stylesheets
│   │   ├── js/                 # JavaScript files
│   │   ├── images/             # Static images
│   │   └── vendor/             # Third-party libraries
│   ├── product-images/         # Product image uploads
│   └── WEB-INF/
│       ├── glassfish-web.xml
│       └── web.xml
├── lib/
│   ├── gson-2.10.1.jar
│   └── Hibernate/              # Hibernate JAR files
├── catelierDB.sql              # Database schema
├── CatelierER.mwb              # MySQL Workbench model
├── build.xml                   # Ant build file
└── README.md

```

## 🚀 Setup Instructions

> **📖 For detailed setup instructions, see [SETUP.md](SETUP.md)**  
> **🔒 For security information, see [SECURITY.md](SECURITY.md)**

### Prerequisites
- **JDK 1.8** or higher
- **MySQL 8.0+**
- **GlassFish Server 5** or any Java EE compatible server
- **NetBeans IDE** (recommended) or any Java IDE
- **Apache Ant** (for building)

### Quick Start

1. **Clone the Repository**
   ```bash
   git clone <repository-url>
   cd Catelier
   ```

2. **Database Setup**
   ```bash
   # Create database and import schema
   mysql -u root -p
   ```
   ```sql
   CREATE DATABASE catelier;
   USE catelier;
   SOURCE catelierDB.sql;
   ```

3. **Configure Database Connection**
   
   Copy the template and configure:
   ```bash
   cp src/java/hibernate/hibernate.cfg.xml.template src/java/hibernate/hibernate.cfg.xml
   ```
   
   Edit `hibernate.cfg.xml` with your credentials:
   ```xml
   <property name="hibernate.connection.username">root</property>
   <property name="hibernate.connection.password">your_password</property>
   ```

4. **Configure Email Service**
   
   Copy the template and configure:
   ```bash
   cp src/java/model/Mail.java.template src/java/model/Mail.java
   ```
   
   Edit `src/java/model/Mail.java`:
   ```java
   private static final String APP_EMAIL = "your_email@gmail.com";
   private static final String APP_PASSWORD = "your_16_char_app_password";
   ```
   
   **Important**: 
   - Use Google App Password, not your regular Gmail password
   - Generate App Password: Google Account → Security → 2-Step Verification → App passwords
   - Never commit real credentials to version control

5. **Configure Admin Credentials**
   
   Edit `src/java/controller/AdminSignIn.java`:
   ```java
   private static final String ADMIN_EMAIL = "admin@gmail.com";
   private static final String ADMIN_PASSWORD = "your_admin_password";
   ```

6. **Build the Project**
   ```bash
   ant clean
   ant build
   ```
   
   Or in NetBeans: Right-click project → Clean and Build

7. **Deploy to Server**
   - Deploy the WAR file to GlassFish Server
   - Or run directly from NetBeans (F6)

8. **Access the Application**
   - Customer Site: `http://localhost:8080/Catelier/`
   - Admin Panel: `http://localhost:8080/Catelier/admin-login.html`

### Default Admin Credentials
- **Email**: admin@example.com
- **Password**: change_this_password

**⚠️ SECURITY WARNING**: 
- These are hardcoded in `AdminSignIn.java`
- **MUST** be changed before any deployment
- Consider implementing database-based admin authentication

## 📡 API Endpoints

### Authentication
| Endpoint | Method | Description |
|----------|--------|-------------|
| `/SignUp` | POST | User registration |
| `/SignIn` | POST | User login |
| `/SignOut` | GET | User logout |
| `/VerifyAccount` | POST | Email verification |
| `/AdminSignIn` | POST | Admin login |
| `/AdminSignOut` | GET | Admin logout |
| `/CheckSession` | GET | Check user session |

### Products
| Endpoint | Method | Description |
|----------|--------|-------------|
| `/LoadAllProducts` | GET | List products (paginated) |
| `/LoadSingleProduct` | GET | Get product details |
| `/SearchProducts` | GET | Search products |
| `/SaveProduct` | POST | Add new product (admin) |
| `/UpdateProduct` | POST | Update product (admin) |
| `/LoadAllProductsToUpdate` | GET | Get products for admin |

### Cart
| Endpoint | Method | Description |
|----------|--------|-------------|
| `/AddToCart` | POST | Add item to cart |
| `/LoadCartItems` | GET | Get cart items |
| `/UpdateCartQuantity` | POST | Update item quantity |
| `/RemoveCartItem` | POST | Remove item from cart |
| `/CheckSessionCart` | GET | Check cart session |

### Orders
| Endpoint | Method | Description |
|----------|--------|-------------|
| `/Checkout` | POST | Process checkout |
| `/VerifyPayments` | POST | Verify payment |
| `/OrderHistory` | GET | User order history |
| `/LoadAllOrders` | GET | All orders (admin) |
| `/UpdateOrderStatus` | POST | Update order status (admin) |

### User Management
| Endpoint | Method | Description |
|----------|--------|-------------|
| `/MyAccount` | GET | User profile |
| `/LoadUserDetails` | GET | Get user details |
| `/LoadUserAddresses` | GET | Get user addresses |
| `/LoadAllUsers` | GET | All users (admin) |
| `/UserName` | GET | Get username |

### Admin Dashboard
| Endpoint | Method | Description |
|----------|--------|-------------|
| `/DashboardStats` | GET | Dashboard statistics |
| `/MonthlyOrderChart` | GET | Monthly order data |
| `/DashboardUserSignupChart` | GET | User signup trends |
| `/ProductBrandDistributionChartData` | GET | Brand distribution |

### Utilities
| Endpoint | Method | Description |
|----------|--------|-------------|
| `/CityData` | GET | Get available cities |
| `/LoadProductData` | GET | Get product form data |

## 👨‍💼 Admin Panel

The admin dashboard provides comprehensive management capabilities:

### Dashboard Features
- **Total Users** - Count of registered users
- **Total Products** - Number of products in catalog
- **Total Orders** - Order count
- **Revenue Statistics** - Total sales
- **Monthly Order Chart** - Visual representation of monthly orders
- **User Signup Chart** - User growth over time
- **Brand Distribution** - Product distribution by brand

### Product Management
- Add products with multiple images
- Update product details
- Manage inventory
- Set prices and descriptions
- Assign categories

### Order Management
- View all orders
- Update order status (Pending → Shipped → Delivered)
- View customer shipping details
- Track order items

### Access
- URL: `/admin-login.html`
- Requires admin credentials

## 💳 Payment Integration

### PayHere Gateway
Catelier uses PayHere, a popular Sri Lankan payment gateway.

#### Configuration
The payment integration includes:
- Hash generation for security
- Order verification
- Payment callback handling
- Transaction status updates

#### Payment Flow
1. Customer selects products and proceeds to checkout
2. Shipping details and delivery type selected
3. PayHere payment modal opens
4. Customer completes payment
5. Payment verified via hash validation
6. Order status updated
7. Cart cleared

#### Security
- MD5 hash verification
- Server-side payment validation
- Secure callback handling

## 📧 Email Notifications

### Email Service Configuration
Uses Gmail SMTP for sending emails.

#### Features
- Account verification OTP
- Order confirmations
- HTML email templates
- Password reset (if implemented)

#### SMTP Configuration
```java
Host: smtp.gmail.com
Port: 587
TLS: Enabled
Authentication: Required
```

#### Email Templates
- Verification Code
- Order Confirmation
- Order Status Updates

## 🔒 Security Features

- **Password Validation**: Enforces strong passwords (8+ chars, mixed case, numbers, special chars)
- **Email Verification**: OTP-based account verification
- **Session Management**: Secure session handling
- **SQL Injection Prevention**: Hibernate ORM with parameterized queries
- **XSS Protection**: Input validation and sanitization
- **Payment Hash**: MD5 hash validation for payment security
- **Admin Authentication**: Separate admin login system

## 📱 Responsive Design

The application is fully responsive and works across:
- Desktop browsers
- Tablets
- Mobile devices

Built with Bootstrap 5 for consistent UI/UX.

## 🐛 Known Issues & Limitations

- ⚠️ **SECURITY**: Admin credentials are hardcoded (should use database)
- ⚠️ **SECURITY**: Email credentials in source code (use environment variables or secure configuration)
- ⚠️ **SECURITY**: Database password in hibernate.cfg.xml (use environment variables)
- No password reset functionality
- Limited to Sri Lankan cities
- Single admin user support
- Product images stored locally (consider cloud storage)
- PayHere credentials may be in code (verify and externalize)

## 🔄 Future Enhancements

- [ ] Product reviews and ratings system
- [ ] Wishlist functionality
- [ ] Advanced product filtering
- [ ] Multi-admin support
- [ ] Email templates management
- [ ] Product stock alerts
- [ ] Promotional codes/discounts
- [ ] Newsletter subscription
- [ ] Social media integration
- [ ] Analytics dashboard improvements
- [ ] PDF invoice generation
- [ ] Multi-language support

## 📝 Database Backup

Regular backups recommended:
```bash
mysqldump -u root -p catelier > backup_$(date +%Y%m%d).sql
```

## 🤝 Contributing

To contribute to this project:
1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request

## 📄 License

This project is for educational/portfolio purposes.

## 👤 Author

Developed as a learning project for Java EE, Hibernate, and e-commerce web development.

## 📞 Support

For issues or questions:
- Check the code documentation
- Review servlet mappings in web.xml
- Verify database connections
- Check server logs in GlassFish

## 🙏 Acknowledgments

- Bootstrap framework
- Hibernate ORM
- MySQL database
- PayHere payment gateway
- Google Fonts
- Bootstrap Icons

---

## ⚠️ IMPORTANT SECURITY NOTICE

**Before making this repository public or deploying:**

1. **Remove all sensitive credentials from source code:**
   - Database passwords in `hibernate.cfg.xml`
   - Email credentials in `Mail.java`
   - Admin credentials in `AdminSignIn.java`
   - PayHere merchant keys (if any)

2. **Use environment variables or secure configuration management:**
   ```java
   String dbPassword = System.getenv("DB_PASSWORD");
   String emailPassword = System.getenv("EMAIL_APP_PASSWORD");
   ```

3. **Add sensitive files to `.gitignore`:**
   ```
   **/hibernate.cfg.xml
   **/application.properties
   .env
   ```

4. **Never commit:**
   - Real email addresses
   - Passwords or API keys
   - Database credentials
   - Payment gateway secrets

5. **Create template configuration files** (e.g., `hibernate.cfg.xml.template`) with placeholder values

**This is a portfolio/learning project. Ensure all credentials are removed or changed before sharing publicly!**
