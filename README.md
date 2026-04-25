# 🛒 Java E-Commerce System

A **complete, internship-ready** console-based E-Commerce System built with **Java JDK 21** using Object-Oriented Programming principles.

---

## 📁 Project Structure

```
Web based Portal/
├── src/
│   └── ecommerce/
│       ├── model/
│       │   ├── User.java          # User entity with roles
│       │   ├── Product.java       # Product catalog entity
│       │   ├── Cart.java          # Shopping cart model
│       │   ├── CartItem.java      # Individual cart item
│       │   ├── Order.java         # Order with status tracking
│       │   └── OrderItem.java     # Java 21 Record (immutable)
│       ├── service/
│       │   ├── UserServiceInterface.java    # Abstraction interface
│       │   ├── ProductServiceInterface.java # Abstraction interface
│       │   ├── UserService.java    # Registration, login, session
│       │   ├── ProductService.java # Catalog with Streams API
│       │   ├── CartService.java    # Cart management
│       │   └── OrderService.java   # Orders + payment simulation
│       ├── exception/
│       │   ├── AuthenticationException.java
│       │   ├── ProductNotFoundException.java
│       │   ├── InsufficientStockException.java
│       │   └── PaymentException.java
│       ├── util/
│       │   ├── ConsoleHelper.java  # Reusable I/O utilities
│       │   └── DisplayHelper.java  # Menu rendering helpers
│       └── main/
│           └── MainApp.java        # Application entry point
├── out/                   # Compiled .class files
├── EcommerceSystem.jar    # Executable JAR
├── build.bat              # Windows build script
├── build.sh               # Linux/macOS build script
└── README.md
```

---

## ✅ OOP Concepts Used

| Concept | Where Applied |
|---|---|
| **Encapsulation** | Private fields + getters/setters in all model classes |
| **Inheritance** | Exception classes extend RuntimeException |
| **Abstraction** | `UserServiceInterface`, `ProductServiceInterface` |
| **Polymorphism** | Interface references used in MainApp |

## 🚀 Java 21 Features Used

| Feature | Where |
|---|---|
| **Records** | `OrderItem.java` – immutable data carrier |
| **Switch Expressions** | `MainApp.java` – menu routing |
| **Text Blocks** | `User.java`, `Product.java`, `DisplayHelper.java` |
| **Streams API** | `ProductService`, `CartService`, `OrderService` |
| **var inference** | Local variable usage throughout |

---

## 🔧 Prerequisites

- **Java JDK 21** or later installed
- Verify: `java --version`

---

## ▶️ How to Run

### Option 1: Run compiled JAR (Recommended)
```bash
java -jar EcommerceSystem.jar
```

### Option 2: Compile and Run manually
```bash
# Windows
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter "*.java" src).FullName
java -cp out ecommerce.main.MainApp

# Linux / macOS
find src -name "*.java" | xargs javac -encoding UTF-8 -d out
java -cp out ecommerce.main.MainApp
```

### Option 3: Use the build script
```bash
# Windows
build.bat

# Linux/macOS
chmod +x build.sh && ./build.sh
```

---

## 🧪 Sample Test Run

```
╔══════════════════════════════════════════════════════════════╗
║        🛒   JAVA E-COMMERCE SYSTEM  v1.0                    ║
║              Built with Java JDK 21 • OOP                   ║
╚══════════════════════════════════════════════════════════════╝

  Initialising system...
  [SEED] Admin account created → admin@shop.com / admin123
  [SEED] 10 sample products added to catalog.

  WELCOME MENU:
  1. Register   2. Login   3. Browse (Guest)   0. Exit

  Enter choice: 1

  Full Name    : Swaraj Kumar
  Email        : swaraj@example.com
  Password     : secret123
  Phone Number : 9876543210
  Address      : Pune, Maharashtra

  ✅ Registration successful! Your User ID: A1B2C3D4

  Enter choice: 2
  Email   : swaraj@example.com
  Password: secret123
  ✅ Welcome back, Swaraj Kumar! [CUSTOMER]

  --- (Customer Menu) ---
  Enter choice: 6   [Add to Cart]
  Product ID: <paste ID from catalog>
  Quantity  : 2
  ✅ Added 2 × 'Samsung Galaxy S24' to cart.

  Enter choice: 9   [Place Order]
  Proceed to checkout? (y/n): y
  Shipping Address: 123 Main St, Pune
  Select payment: 3  (UPI)

  💳 Processing payment of ₹75598.10 via UPI...
  ✅ Payment successful! Transaction ID: TXN-XXXXXX
  🎉 Order placed successfully!
  ℹ️  You saved ₹3978.85 with our discount!
```

---

## 👤 Default Admin Account

| Field | Value |
|---|---|
| Email | `admin@shop.com` |
| Password | `admin123` |

---

## 📋 Features

- ✅ User Registration & Login (with hashed passwords)
- ✅ Product Catalog (10 seed products across 6 categories)
- ✅ Product Search by keyword (name, brand, description)
- ✅ Filter by Category & Price Range
- ✅ Shopping Cart (add / remove / update)
- ✅ Order Placement with Payment Simulation
- ✅ 5% Auto-discount for orders > ₹5,000
- ✅ Order History & Cancellation
- ✅ Admin Panel (add/update/remove products, view all orders & users)
- ✅ Proper exception handling with custom exceptions
- ✅ Clean, modular, reusable code architecture

---

## 👨‍💻 Author

Built for internship portfolio — demonstrates Java OOP, Collections, Streams API, and Java 21 features.
