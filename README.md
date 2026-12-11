# Book Store Management System

A web-based bookstore application for customers and administrators built with:
- **Core Java 17+**
- Java built-in **`com.sun.net.httpserver.HttpServer`**
- **JDBC** (MySQL Connector/J)
- **MySQL** database
- Plain **HTML5 & CSS3** (no external frontend or backend frameworks)
- **Maven** for build and dependency management

---

## Project Structure

```text
Book-Store-Management-System/
├── book-store-management/
│   ├── database/
│   │   ├── schema.sql         # Database schema & tables
│   │   └── sample_data.sql     # Seed data (demo books, categories, accounts)
│   ├── src/
│   │   └── main/
│   │       ├── java/com/bookstore/
│   │       │   ├── config/    # DatabaseConnection.java
│   │       │   ├── dao/       # Data Access Objects (JDBC)
│   │       │   ├── handler/   # HTTP route handlers
│   │       │   ├── model/     # Data models
│   │       │   ├── service/   # Business logic & validation
│   │       │   ├── util/      # Utility helpers (HTML, sessions, passwords)
│   │       │   └── Main.java  # Application entry point
│   │       └── resources/
│   │           └── static/css/style.css  # Application stylesheet
│   ├── pom.xml                # Maven project configuration
│   ├── README.md              # Detailed documentation & setup guide
│   └── .gitignore
└── README.md
```

---

## Quick Start Guide

### 1. Prerequisites
- **Java Development Kit (JDK) 17** or higher
- **Apache Maven 3.8+**
- **MySQL Server 8.0+**

### 2. Database Setup
1. Start your local MySQL server.
2. Execute the schema script:
   ```sh
   mysql -u root -p < book-store-management/database/schema.sql
   ```
3. (Optional) Load sample catalog & demo accounts:
   ```sh
   mysql -u root -p < book-store-management/database/sample_data.sql
   ```

### 3. Environment Configuration
Set the following environment variables (Windows PowerShell):
```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/bookstore_db?serverTimezone=UTC"
$env:DB_USER="root"
$env:DB_PASSWORD="YOUR_MYSQL_PASSWORD"
```

Or on Linux/macOS / Git Bash:
```sh
export DB_URL='jdbc:mysql://localhost:3306/bookstore_db?serverTimezone=UTC'
export DB_USER='root'
export DB_PASSWORD='YOUR_MYSQL_PASSWORD'
```

### 4. Build and Run
Navigate into the `book-store-management` directory and run:
```sh
cd book-store-management
mvn compile exec:java
```

Once started, open your browser and visit:
```text
http://localhost:8080
```

---

## Demo Accounts (when using `sample_data.sql`)

| Role | Email | Password |
|---|---|---|
| **Admin** | `admin@bookstore.local` | `BookstoreDemo!2026` |
| **Customer** | `aarav.reader@example.com` | `ReaderDemo!2026` |

For more details on features, architecture, and testing checklists, see [`book-store-management/README.md`](book-store-management/README.md).
