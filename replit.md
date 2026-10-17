# Book Store Management System

A bookstore application for customers and administrators, built with plain HTML/CSS, Core Java, Java's built-in HTTP server, JDBC, and MySQL.

## Run & Operate

- Start the **Book Store Management** workflow to compile and run `book-store-management/`.
- Local command: `cd book-store-management && mvn -q compile exec:java`.
- Required environment: `DB_URL`, `DB_USER`, and `DB_PASSWORD` for a MySQL-compatible server.
- Apply `book-store-management/database/schema.sql` and then `sample_data.sql` before using persisted features.
- The Java app defaults to port 8080 and respects `PORT`.
- The starter API server and canvas remain separate workspace infrastructure; do not route the bookstore through them.

## Stack

- Frontend: HTML5 and CSS3 only
- Backend: Core Java, `com.sun.net.httpserver.HttpServer`, JDBC
- Database: MySQL via MySQL Connector/J
- Build: Maven
- No JavaScript frontend, backend framework, servlet, ORM, or alternate database

## Where things live

- `book-store-management/src/main/java/com/bookstore/` — application entry point and Java packages
- `book-store-management/src/main/java/com/bookstore/dao/` — JDBC persistence
- `book-store-management/src/main/java/com/bookstore/service/` — business validation and checkout rules
- `book-store-management/src/main/java/com/bookstore/handler/` — HTTP routes and HTML responses
- `book-store-management/src/main/resources/static/css/style.css` — responsive storefront styling
- `book-store-management/database/` — MySQL schema and optional demo seed data
- `book-store-management/README.md` — database setup, demo accounts, and run/test instructions

## Architecture decisions

- Keep the user's specified stack: HTML/CSS + Core Java `HttpServer` + JDBC + MySQL.
- Storefront and admin data must come from MySQL; the app does not use mock catalog data or fall back to PostgreSQL/SQLite.
- Checkout is a single JDBC transaction that locks/checks stock, creates order/payment rows, decreases inventory, and clears the cart.
- Demo payment methods are simulated; no gateway or card details are involved.

## Product

- Customers can create accounts, browse/search/filter books, manage a cart, place simulated-payment orders, and view order history.
- Administrators can manage books and categories, inspect stock/customers/orders/sales, and change order status.

## User preferences

- Do not change the requested technology stack for this bookstore.

## Gotchas

- Replit's provisioned PostgreSQL database is not used. Connect a MySQL-compatible service through `DB_URL`, `DB_USER`, and `DB_PASSWORD`.
- Run the SQL setup scripts before using catalog, account, cart, order, or admin features.

## Pointers

- See `book-store-management/README.md` for the complete setup and feature guide.
