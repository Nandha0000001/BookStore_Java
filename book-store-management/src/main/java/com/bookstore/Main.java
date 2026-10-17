package com.bookstore;

import com.bookstore.config.DatabaseConnection;
import com.bookstore.dao.BookDAO;
import com.bookstore.dao.CartDAO;
import com.bookstore.dao.CategoryDAO;
import com.bookstore.dao.OrderDAO;
import com.bookstore.dao.PaymentDAO;
import com.bookstore.dao.UserDAO;
import com.bookstore.handler.AdminHandler;
import com.bookstore.handler.AuthHandler;
import com.bookstore.handler.BookHandler;
import com.bookstore.handler.CartHandler;
import com.bookstore.handler.HomeHandler;
import com.bookstore.handler.OrderHandler;
import com.bookstore.handler.StaticHandler;
import com.bookstore.service.BookService;
import com.bookstore.service.CartService;
import com.bookstore.service.OrderService;
import com.bookstore.service.UserService;
import com.bookstore.util.SessionManager;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

public final class Main {
    private Main() {}

    public static void main(String[] args) throws IOException {
        int port = readPort();
        SessionManager sessions = new SessionManager();
        UserDAO userDAO = new UserDAO();
        BookDAO bookDAO = new BookDAO();
        CategoryDAO categoryDAO = new CategoryDAO();
        CartDAO cartDAO = new CartDAO();
        OrderDAO orderDAO = new OrderDAO(new PaymentDAO());
        UserService userService = new UserService(userDAO);
        BookService bookService = new BookService(bookDAO, categoryDAO);
        CartService cartService = new CartService(cartDAO, bookDAO);
        OrderService orderService = new OrderService(orderDAO, cartDAO);

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/assets/", new StaticHandler());
        AuthHandler authHandler = new AuthHandler(sessions, userService);
        server.createContext("/login", authHandler);
        server.createContext("/register", authHandler);
        server.createContext("/logout", authHandler);
        server.createContext("/books", new BookHandler(sessions, bookService, cartService));
        server.createContext("/book", new BookHandler(sessions, bookService, cartService));
        server.createContext("/cart", new CartHandler(sessions, cartService));
        OrderHandler orderHandler = new OrderHandler(sessions, orderService, cartService);
        server.createContext("/checkout", orderHandler);
        server.createContext("/orders", orderHandler);
        server.createContext("/order", orderHandler);
        server.createContext("/admin", new AdminHandler(sessions, bookService, userService, orderService));
        server.createContext("/", new HomeHandler(sessions, bookService));
        server.setExecutor(Executors.newFixedThreadPool(Math.max(4, Runtime.getRuntime().availableProcessors())));
        server.start();

        System.out.println("Book Store Management System listening on port " + port);
        if (!DatabaseConnection.isConfigured()) {
            System.err.println("MySQL is not configured. Set DB_URL, DB_USER, and DB_PASSWORD to enable bookstore operations.");
        }
    }

    private static int readPort() {
        String configuredPort = System.getenv("PORT");
        if (configuredPort == null || configuredPort.isBlank()) {
            return 8080;
        }
        try {
            int port = Integer.parseInt(configuredPort);
            if (port < 1 || port > 65535) {
                throw new NumberFormatException("port out of range");
            }
            return port;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("PORT must be a valid TCP port between 1 and 65535.", exception);
        }
    }
}
