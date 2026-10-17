# Book Store Management System

A working web-based bookstore built to demonstrate Core Java, OOP, Java Collections, exception handling, JDBC, SQL, and transaction processing. The browser receives regular HTML forms styled with CSS; Java's built-in `com.sun.net.httpserver.HttpServer` handles requests.

## Features

### Customers

- Register, sign in, and sign out
- Browse, search by title/author/ISBN, and filter by category
- View book details and stock availability
- Add books to a persistent cart, update quantities, and remove items
- Checkout with simulated cash-on-delivery, UPI, or card selection
- View order history, order details, and current order status

### Administrators

- Dashboard with book, customer, order, sales, and low-stock summaries
- Add, edit, search, and delete books
- Add, edit, and delete categories (deleting a category still used by a book is blocked by the database)
- View inventory, customers, and orders
- Update order statuses

## Technology stack

- HTML5 and CSS3 only for the frontend (no JavaScript, UI frameworks, or template engines)
- Core Java 17+ with Java Collections and exception handling
- `com.sun.net.httpserver.HttpServer`
- JDBC with MySQL Connector/J
- MySQL 8.0.16+ (for enforced `CHECK` constraints) or a compatible MySQL server
- Maven for the build and JDBC driver dependency

No Spring, servlet container, ORM, SQLite, PostgreSQL, or payment gateway is used.

## Architecture

```text
Browser: HTML forms + CSS
        ↓
Java HttpServer contexts
        ↓
Handlers: parse requests, enforce sessions/roles, render HTML
        ↓
Services: input validation and business rules
        ↓
DAOs: PreparedStatement-based JDBC queries
        ↓
MySQL
```

Checkout runs as one JDBC transaction: lock and validate cart stock, insert the order, insert order items, reduce stock, record the simulated payment, clear the cart, and commit. Any failure rolls back the full transaction.

## Folder structure

```text
book-store-management/
├── database/
│   ├── schema.sql
│   └── sample_data.sql
├── src/main/
│   ├── java/com/bookstore/
│   │   ├── Main.java
│   │   ├── config/DatabaseConnection.java
│   │   ├── model/
│   │   ├── dao/
│   │   ├── service/
│   │   ├── handler/
│   │   └── util/
│   └── resources/static/css/style.css
├── pom.xml
└── README.md
```

## Database setup

This project requires a real MySQL-compatible database. Replit's PostgreSQL database is not used and is not a drop-in replacement. If the runtime environment does not provide MySQL, create a MySQL database with an external MySQL provider and supply its connection details.

1. Create a MySQL database user with permission to create/use the `bookstore_db` database, or create the database yourself.
2. Run `database/schema.sql` using a MySQL client. It creates `bookstore_db` and all tables, keys, checks, and indexes.
3. Run `database/sample_data.sql` against the same server to insert eight categories, six demo accounts, and twenty-one books.
4. Configure the environment:

```text
DB_URL=jdbc:mysql://YOUR_MYSQL_HOST:3306/bookstore_db?useSSL=true&serverTimezone=UTC
DB_USER=YOUR_DATABASE_USER
DB_PASSWORD=YOUR_DATABASE_PASSWORD
```

Keep the password in Replit Secrets or another environment-secret manager. Do not commit a `.env` file or put credentials in source code. The app refuses non-MySQL JDBC URLs and never falls back to a different database.

## Run locally

Requirements: JDK 17 or later, Maven 3.8+, and a reachable MySQL server.

From the repository root:

```sh
cd book-store-management
export DB_URL='jdbc:mysql://127.0.0.1:3306/bookstore_db?serverTimezone=UTC'
export DB_USER='your_mysql_user'
export DB_PASSWORD='your_mysql_password'
mvn -q compile exec:java
```

Open `http://localhost:8080`. Set `PORT` to choose a different port. The server defaults to 8080 when `PORT` is not set.

## Run on Replit

Add `DB_URL`, `DB_USER`, and `DB_PASSWORD` to the Repl's Secrets/environment configuration, then start the **Book Store Management** workflow. It compiles and starts the Java server using the workflow port. Run the two SQL files against the MySQL server before using the store.

The web server can start without database credentials so its setup page is visible. Catalog, account, cart, order, and admin operations require a working MySQL connection; no hard-coded or in-memory sample catalog is served.

## Demo credentials

After applying `database/sample_data.sql`:

| Role | Email | Password |
|---|---|---|
| Admin | `admin@bookstore.local` | `BookstoreDemo!2026` |
| Customer | `aarav.reader@example.com` | `ReaderDemo!2026` |

The other sample customers use the same reader demo password. Seeded accounts are for local learning only. Do not expose the demo administrator account publicly.

## Screenshots

_Add screenshots of the storefront, catalog, checkout, and admin dashboard here after connecting a MySQL database._

## Testing checklist

- [ ] Apply schema and sample data to MySQL; verify the 8 categories and 20 books.
- [ ] Register a customer; try a duplicate email and invalid form values.
- [ ] Sign out and sign back in; confirm the session cookie does not contain a password.
- [ ] Search by title, author, and ISBN; filter by category.
- [ ] Add books to the cart, update quantity, exceed stock, and remove an item.
- [ ] Place COD, UPI, and card-simulation orders; verify order/payment rows and stock changes in MySQL.
- [ ] Cause checkout to fail (for example, reduce stock after adding to cart); verify order creation, inventory, and cart all roll back.
- [ ] Verify customers can see only their own orders and cannot access `/admin`.
- [ ] Sign in as admin; add/edit/delete books, manage categories, view customers/inventory/orders, and update an order status.

## Known limitations

- A configured, reachable MySQL-compatible server is required for all persisted features. This Replit project does not silently substitute another database.
- Sessions are in memory and expire when the Java process restarts.
- UPI and card are simulated choices only; there is no payment gateway and no card number or CVV field.
- Demo data uses shared sample passwords; use only on a private learning database.
- Customers can see order status but do not have a self-service cancel action.

## How the main modules work

- `Main` builds the DAO/service graph, registers HTTP contexts, and starts the built-in server.
- `DatabaseConnection` reads `DB_URL`, `DB_USER`, and `DB_PASSWORD`; JDBC resources are managed with try-with-resources.
- `model` holds user, book, category, cart, and order objects.
- `dao` contains database-only operations. User-provided values are bound with `PreparedStatement`.
- `service` contains validation, password verification, stock checks, status rules, and checkout method rules.
- `handler` checks HTTP methods and role/session access, calls services, and builds HTML pages.
- `util` contains HTML escaping, form decoding, password hashing, and cookie-session handling.
- `database/schema.sql` defines relational constraints; `database/sample_data.sql` supplies demo content.

Passwords are stored as salted PBKDF2-HMAC-SHA256 hashes. The simulated checkout stores only the chosen payment method and status.

## Future enhancements

- Customer profile editing and password change
- Server-side pagination for large book and order catalogs
- Production-grade session persistence and CSRF tokens
- More comprehensive automated JDBC transaction tests against a disposable MySQL database
