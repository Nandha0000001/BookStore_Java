package com.bookstore.handler;

import com.bookstore.model.User;
import com.bookstore.util.HtmlUtil;
import com.bookstore.util.HttpUtil;
import com.bookstore.util.SessionManager;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;

public abstract class BaseHandler implements HttpHandler {
    protected final SessionManager sessions;

    protected BaseHandler(SessionManager sessions) {
        this.sessions = sessions;
    }

    protected User currentUser(HttpExchange exchange) {
        return sessions.currentUser(exchange);
    }

    protected void sendPage(HttpExchange exchange, int status, String title, String content) throws IOException {
        HttpUtil.html(exchange, status, HtmlUtil.layout(title, content, currentUser(exchange)));
    }

    protected boolean requireCustomer(HttpExchange exchange) throws IOException {
        User user = currentUser(exchange);
        if (user == null) {
            HttpUtil.redirect(exchange, "/login?message=Please%20sign%20in%20to%20continue");
            return false;
        }
        return true;
    }

    protected boolean requireAdmin(HttpExchange exchange) throws IOException {
        User user = currentUser(exchange);
        if (user == null) {
            HttpUtil.redirect(exchange, "/login?message=Please%20sign%20in%20to%20continue");
            return false;
        }
        if (!user.isAdmin()) {
            sendPage(exchange, 403, "Access denied",
                    "<section class=\"empty-state\"><span class=\"eyebrow\">NOT AVAILABLE</span><h1>Admin access only</h1>"
                            + "<p>Your customer account does not have permission to open this page.</p><a class=\"button\" href=\"/\">Return home</a></section>");
            return false;
        }
        return true;
    }

    protected void failure(HttpExchange exchange, Exception exception) throws IOException {
        if (exception instanceof IllegalArgumentException) {
            sendPage(exchange, 400, "Please check your details",
                    "<section class=\"message-page\"><span class=\"eyebrow\">A QUICK CHECK</span><h1>That didn’t work</h1>"
                            + HtmlUtil.notice(exception.getMessage(), "error") + "<a class=\"text-link\" href=\"/\">Return to the bookshop</a></section>");
            return;
        }
        if (exception instanceof IllegalStateException) {
            sendPage(exchange, 503, "Database setup required", databaseSetup());
            return;
        }
        System.err.println("Book Store Management System request failed:");
        exception.printStackTrace(System.err);
        sendPage(exchange, 500, "Something went wrong",
                "<section class=\"message-page\"><span class=\"eyebrow\">TEMPORARY ISSUE</span><h1>We couldn’t complete that request.</h1>"
                        + "<p>Please try again in a moment. Technical details have been written to the server log.</p>"
                        + "<a class=\"button\" href=\"/\">Back to the bookshop</a></section>");
    }

    protected String databaseSetup() {
        return "<section class=\"message-page database-message\"><span class=\"eyebrow\">DATABASE CONNECTION REQUIRED</span>"
                + "<h1>Connect the bookshop to MySQL</h1><p>This application uses MySQL through JDBC and does not substitute another database.</p>"
                + "<div class=\"setup-panel\"><h2>Configure these environment variables</h2><ul>"
                + "<li><code>DB_URL</code> — MySQL JDBC URL, for example <code>jdbc:mysql://host:3306/bookstore_db</code></li>"
                + "<li><code>DB_USER</code> — a MySQL user with access to <code>bookstore_db</code></li>"
                + "<li><code>DB_PASSWORD</code> — that user’s password</li></ul>"
                + "<p>Then run <code>database/schema.sql</code> followed by <code>database/sample_data.sql</code> against the database.</p>"
                + "</div><a class=\"button\" href=\"/\">Try again</a></section>";
    }

    protected String method(HttpExchange exchange) {
        return exchange.getRequestMethod().toUpperCase();
    }
}
