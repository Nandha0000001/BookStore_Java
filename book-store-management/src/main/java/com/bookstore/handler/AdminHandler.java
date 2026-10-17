package com.bookstore.handler;

import com.bookstore.model.Book;
import com.bookstore.model.Category;
import com.bookstore.model.Order;
import com.bookstore.model.User;
import com.bookstore.service.BookService;
import com.bookstore.service.OrderService;
import com.bookstore.service.UserService;
import com.bookstore.util.HtmlUtil;
import com.bookstore.util.HttpUtil;
import com.bookstore.util.SessionManager;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class AdminHandler extends BaseHandler {
    private final BookService bookService;
    private final UserService userService;
    private final OrderService orderService;

    public AdminHandler(SessionManager sessions, BookService bookService, UserService userService,
                        OrderService orderService) {
        super(sessions);
        this.bookService = bookService;
        this.userService = userService;
        this.orderService = orderService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!requireAdmin(exchange)) return;
        String path = exchange.getRequestURI().getPath();
        Integer editIdForError = null;
        try {
            if ("GET".equals(method(exchange))) {
                switch (path) {
                    case "/admin", "/admin/" -> dashboard(exchange);
                    case "/admin/books" -> books(exchange);
                    case "/admin/books/add" -> bookForm(exchange, null, null);
                    case "/admin/books/edit" -> bookForm(exchange, parseId(HttpUtil.query(exchange).get("id")), null);
                    case "/admin/categories" -> categories(exchange);
                    case "/admin/orders" -> orders(exchange);
                    case "/admin/customers" -> customers(exchange);
                    case "/admin/inventory" -> inventory(exchange);
                    default -> notFound(exchange);
                }
                return;
            }
            if (!"POST".equals(method(exchange))) {
                exchange.getResponseHeaders().set("Allow", "GET, POST");
                sendPage(exchange, 405, "Method not allowed", "<section class=\"message-page\"><h1>That request method isn’t supported.</h1></section>");
                return;
            }
            Map<String, String> form = HttpUtil.form(exchange);
            switch (path) {
                case "/admin/books/add" -> {
                    bookService.save(null, form);
                    HttpUtil.redirect(exchange, "/admin/books?message=Book%20added");
                }
                case "/admin/books/edit" -> {
                    editIdForError = parseId(form.get("id"));
                    bookService.save(editIdForError, form);
                    HttpUtil.redirect(exchange, "/admin/books?message=Book%20updated");
                }
                case "/admin/books/delete" -> {
                    bookService.delete(parseId(form.get("id")));
                    HttpUtil.redirect(exchange, "/admin/books?message=Book%20removed");
                }
                case "/admin/categories" -> saveCategory(exchange, form);
                case "/admin/categories/delete" -> {
                    bookService.deleteCategory(parseId(form.get("id")));
                    HttpUtil.redirect(exchange, "/admin/categories?message=Category%20removed");
                }
                case "/admin/orders" -> {
                    orderService.updateStatus(parseId(form.get("orderId")), form.get("status"));
                    HttpUtil.redirect(exchange, "/admin/orders?message=Order%20status%20updated");
                }
                default -> notFound(exchange);
            }
        } catch (Exception exception) {
            if ("/admin/books/add".equals(path) || "/admin/books/edit".equals(path)) {
                bookForm(exchange, "/admin/books/edit".equals(path)
                                ? (editIdForError == null ? parseIdSafe(exchange) : editIdForError) : null,
                        exception instanceof IllegalArgumentException ? exception.getMessage() : databaseOrGeneric(exception));
            } else if ("/admin/categories".equals(path) || "/admin/categories/delete".equals(path)) {
                if (exception instanceof SQLException sqlException && sqlException.getSQLState() != null
                        && sqlException.getSQLState().startsWith("23")) {
                    categoriesWithMessage(exchange, "That name may already exist, or the category is still used by a book. Choose a unique name or reassign books before deleting it.");
                } else {
                    failure(exchange, exception);
                }
            } else {
                failure(exchange, exception);
            }
        }
    }

    private void dashboard(HttpExchange exchange) throws Exception {
        int books = bookService.countBooks();
        int customers = userService.customerCount();
        int orders = orderService.countOrders();
        BigDecimal sales = orderService.totalSales();
        List<Book> lowStock = bookService.lowStock();
        List<Order> recentOrders = orderService.recentOrders();
        StringBuilder content = adminHeader("Overview", "A clear look at your bookshop today.");
        content.append("<section class=\"stat-grid\"><article class=\"stat-card\"><span class=\"eyebrow\">BOOKS IN CATALOG</span><strong>")
                .append(books).append("</strong><a href=\"/admin/books\">Manage books ↗</a></article>")
                .append("<article class=\"stat-card\"><span class=\"eyebrow\">CUSTOMERS</span><strong>").append(customers)
                .append("</strong><a href=\"/admin/customers\">View customers ↗</a></article>")
                .append("<article class=\"stat-card\"><span class=\"eyebrow\">ORDERS PLACED</span><strong>").append(orders)
                .append("</strong><a href=\"/admin/orders\">Manage orders ↗</a></article>")
                .append("<article class=\"stat-card stat-accent\"><span class=\"eyebrow\">SALES (NOT CANCELLED)</span><strong>")
                .append(HtmlUtil.money(sales)).append("</strong><span class=\"stat-caption\">Based on placed order totals</span></article></section>")
                .append("<div class=\"admin-dashboard-grid\"><section class=\"admin-panel\"><div class=\"section-heading compact-heading\"><div>")
                .append("<span class=\"eyebrow\">LATEST ACTIVITY</span><h2>Recent orders</h2></div><a class=\"text-link\" href=\"/admin/orders\">All orders ↗</a></div>");
        if (recentOrders.isEmpty()) content.append("<p class=\"muted\">Orders will appear here after a customer checks out.</p>");
        else {
            content.append("<div class=\"table-wrap\"><table><thead><tr><th>Order</th><th>Customer</th><th>Status</th><th>Total</th></tr></thead><tbody>");
            for (Order order : recentOrders) {
                content.append("<tr><td><a class=\"table-link\" href=\"/order?id=").append(order.getId()).append("\">#")
                        .append(order.getId()).append("</a></td><td>").append(HtmlUtil.escape(order.getCustomerName()))
                        .append("</td><td><span class=\"status-pill status-").append(HtmlUtil.escape(order.getStatus().toLowerCase()))
                        .append("\">").append(HtmlUtil.escape(order.getStatus())).append("</span></td><td>")
                        .append(HtmlUtil.money(order.getTotal())).append("</td></tr>");
            }
            content.append("</tbody></table></div>");
        }
        content.append("</section><section class=\"admin-panel\"><div class=\"section-heading compact-heading\"><div><span class=\"eyebrow\">BELOW FIVE COPIES</span>")
                .append("<h2>Low-stock shelf</h2></div><a class=\"text-link\" href=\"/admin/inventory\">Inventory ↗</a></div>");
        if (lowStock.isEmpty()) content.append("<p class=\"muted\">Nothing is running low. The shelves are looking good.</p>");
        else {
            content.append("<ul class=\"low-stock-list\">");
            for (Book book : lowStock) {
                content.append("<li><a href=\"/admin/books/edit?id=").append(book.getId()).append("\">")
                        .append(HtmlUtil.escape(book.getTitle())).append("</a><span class=\"")
                        .append(book.getStockQuantity() == 0 ? "out-stock" : "low-stock").append("\">")
                        .append(book.getStockQuantity() == 0 ? "OUT OF STOCK" : book.getStockQuantity() + " LEFT")
                        .append("</span></li>");
            }
            content.append("</ul>");
        }
        content.append("</section></div><nav class=\"admin-quick-links\"><a href=\"/admin/books/add\">+ Add a book</a>")
                .append("<a href=\"/admin/categories\">Manage categories</a><a href=\"/admin/inventory\">Review inventory</a></nav>");
        sendPage(exchange, 200, "Admin dashboard", content.toString());
    }

    private void books(HttpExchange exchange) throws Exception {
        String search = HttpUtil.query(exchange).getOrDefault("q", "").trim();
        List<Book> books = bookService.all(search);
        StringBuilder content = adminHeader("Book inventory", "Keep the catalog accurate and the shelves in stock.");
        appendMessage(content, HttpUtil.query(exchange).get("message"));
        content.append("<section class=\"admin-panel\"><div class=\"admin-toolbar\"><form method=\"get\" action=\"/admin/books\" class=\"admin-search\">")
                .append("<input type=\"search\" name=\"q\" value=\"").append(HtmlUtil.escape(search))
                .append("\" placeholder=\"Search title, author, or ISBN\"><button class=\"button button-outline\" type=\"submit\">Search</button></form>")
                .append("<a class=\"button button-dark\" href=\"/admin/books/add\">+ Add a book</a></div>")
                .append("<div class=\"table-wrap\"><table><thead><tr><th>Book</th><th>ISBN</th><th>Category</th><th>Price</th><th>Stock</th><th>Actions</th></tr></thead><tbody>");
        for (Book book : books) {
            content.append("<tr><td><strong>").append(HtmlUtil.escape(book.getTitle())).append("</strong><small class=\"table-subline\">")
                    .append(HtmlUtil.escape(book.getAuthor())).append("</small></td><td>").append(HtmlUtil.escape(book.getIsbn()))
                    .append("</td><td>").append(HtmlUtil.escape(book.getCategoryName())).append("</td><td>").append(HtmlUtil.money(book.getPrice()))
                    .append("</td><td><span class=\"").append(book.getStockQuantity() < 5 ? "low-stock" : "in-stock").append("\">")
                    .append(book.getStockQuantity()).append("</span></td><td class=\"table-actions\"><a href=\"/admin/books/edit?id=")
                    .append(book.getId()).append("\">Edit</a><form method=\"post\" action=\"/admin/books/delete\">")
                    .append("<input type=\"hidden\" name=\"id\" value=\"").append(book.getId())
                    .append("\"><button type=\"submit\" class=\"remove-link\">Delete</button></form></td></tr>");
        }
        if (books.isEmpty()) content.append("<tr><td colspan=\"6\" class=\"table-empty\">No books found.</td></tr>");
        content.append("</tbody></table></div></section>");
        sendPage(exchange, 200, "Book inventory", content.toString());
    }

    private void bookForm(HttpExchange exchange, Integer id, String error) throws IOException {
        try {
            Book book = id == null ? null : bookService.find(id);
            if (id != null && book == null) {
                sendPage(exchange, 404, "Book not found", "<section class=\"message-page\"><h1>That book is no longer in the catalog.</h1><a href=\"/admin/books\">Back to inventory</a></section>");
                return;
            }
            List<Category> categories = bookService.categories();
            String action = id == null ? "/admin/books/add" : "/admin/books/edit";
            StringBuilder content = adminHeader(id == null ? "Add a book" : "Edit a book",
                    id == null ? "A new title for the shelves." : "Update the catalog details.");
            if (error != null) content.append(HtmlUtil.notice(error, "error"));
            content.append("<section class=\"admin-form-panel\"><form class=\"admin-book-form\" method=\"post\" action=\"")
                    .append(action).append("\">");
            if (id != null) content.append("<input type=\"hidden\" name=\"id\" value=\"").append(id).append("\">");
            content.append("<label>ISBN<input name=\"isbn\" maxlength=\"30\" required value=\"").append(value(book, "isbn"))
                    .append("\"></label><label>Title<input name=\"title\" maxlength=\"200\" required value=\"").append(value(book, "title"))
                    .append("\"></label><label>Author<input name=\"author\" maxlength=\"150\" required value=\"").append(value(book, "author"))
                    .append("\"></label><label>Category<select name=\"categoryId\" required><option value=\"\">Choose a category</option>");
            for (Category category : categories) {
                content.append("<option value=\"").append(category.getId()).append("\"")
                        .append(book != null && book.getCategoryId() == category.getId() ? " selected" : "")
                        .append(">").append(HtmlUtil.escape(category.getName())).append("</option>");
            }
            content.append("</select></label><label>Price (₹)<input type=\"number\" name=\"price\" min=\"0\" step=\"0.01\" required value=\"")
                    .append(value(book, "price")).append("\"></label><label>Stock quantity<input type=\"number\" name=\"stock\" min=\"0\" required value=\"")
                    .append(value(book, "stock")).append("\"></label><label>Published year <span class=\"optional\">optional</span><input type=\"number\" name=\"publishedYear\" min=\"1000\" max=\"2100\" value=\"")
                    .append(value(book, "year")).append("\"></label><label class=\"wide-field\">Description<textarea name=\"description\" rows=\"6\" maxlength=\"10000\">")
                    .append(value(book, "description")).append("</textarea></label><div class=\"form-actions\"><button class=\"button button-dark\" type=\"submit\">")
                    .append(id == null ? "Add book" : "Save changes").append(" <span>↗</span></button><a class=\"text-link\" href=\"/admin/books\">Cancel</a></div></form></section>");
            sendPage(exchange, error == null ? 200 : 400, id == null ? "Add a book" : "Edit a book", content.toString());
        } catch (Exception exception) {
            failure(exchange, exception);
        }
    }

    private void categories(HttpExchange exchange) throws Exception {
        categoriesWithMessage(exchange, HttpUtil.query(exchange).get("message"));
    }

    private void categoriesWithMessage(HttpExchange exchange, String message) throws IOException {
        try {
            List<Category> categories = bookService.categories();
            StringBuilder content = adminHeader("Categories", "Organize the shelves so readers can find their next favorite.");
            appendMessage(content, message);
            content.append("<section class=\"admin-panel\"><div class=\"table-wrap\"><table><thead><tr><th>Category</th><th>Description</th><th>Actions</th></tr></thead><tbody>");
            for (Category category : categories) {
                content.append("<tr><td colspan=\"2\"><form class=\"category-edit-form\" method=\"post\" action=\"/admin/categories\">")
                        .append("<input type=\"hidden\" name=\"action\" value=\"save\"><input type=\"hidden\" name=\"id\" value=\"")
                        .append(category.getId()).append("\"><input name=\"name\" maxlength=\"100\" required value=\"")
                        .append(HtmlUtil.escape(category.getName())).append("\"><input name=\"description\" maxlength=\"2000\" value=\"")
                        .append(HtmlUtil.escape(category.getDescription())).append("\" placeholder=\"Short description\"><button class=\"small-action\" type=\"submit\">Save</button></form></td>")
                        .append("<td><form method=\"post\" action=\"/admin/categories/delete\"><input type=\"hidden\" name=\"id\" value=\"")
                        .append(category.getId()).append("\"><button class=\"remove-link\" type=\"submit\">Delete</button></form></td></tr>");
            }
            content.append("</tbody></table></div><div class=\"category-add\"><h2>Add a category</h2><form class=\"category-add-form\" method=\"post\" action=\"/admin/categories\">")
                    .append("<input type=\"hidden\" name=\"action\" value=\"save\"><label>Name<input name=\"name\" maxlength=\"100\" required></label>")
                    .append("<label>Description<input name=\"description\" maxlength=\"2000\"></label><button class=\"button button-dark\" type=\"submit\">Add category</button></form>")
                    .append("<p class=\"summary-note\">A category in use by a book cannot be deleted until that book is reassigned.</p></div></section>");
            sendPage(exchange, 200, "Categories", content.toString());
        } catch (Exception exception) {
            failure(exchange, exception);
        }
    }

    private void saveCategory(HttpExchange exchange, Map<String, String> form) throws SQLException, IOException {
        String rawId = form.getOrDefault("id", "").trim();
        Integer id = rawId.isEmpty() ? null : parseId(rawId);
        bookService.saveCategory(id, form);
        HttpUtil.redirect(exchange, "/admin/categories?message=Category%20saved");
    }

    private void orders(HttpExchange exchange) throws Exception {
        List<Order> orders = orderService.allOrders();
        StringBuilder content = adminHeader("Orders", "Review customer orders and keep their status up to date.");
        appendMessage(content, HttpUtil.query(exchange).get("message"));
        content.append("<section class=\"admin-panel\"><div class=\"table-wrap\"><table><thead><tr><th>Order</th><th>Customer</th><th>Date</th><th>Total</th><th>Payment</th><th>Payment status</th><th>Order status</th></tr></thead><tbody>");
        for (Order order : orders) {
            content.append("<tr><td><a class=\"table-link\" href=\"/order?id=").append(order.getId()).append("\">#")
                    .append(order.getId()).append("</a></td><td>").append(HtmlUtil.escape(order.getCustomerName()))
                    .append("</td><td>").append(date(order.getOrderDate())).append("</td><td>").append(HtmlUtil.money(order.getTotal()))
                    .append("</td><td>").append(payment(order.getPaymentMethod())).append("</td><td>")
                    .append(HtmlUtil.escape(order.getPaymentStatus())).append("</td><td><form class=\"status-form\" method=\"post\" action=\"/admin/orders\">")
                    .append("<input type=\"hidden\" name=\"orderId\" value=\"").append(order.getId())
                    .append("\"><select name=\"status\" aria-label=\"Order status for order ").append(order.getId()).append("\">");
            for (String status : List.of("PLACED", "CONFIRMED", "SHIPPED", "DELIVERED", "CANCELLED")) {
                content.append("<option value=\"").append(status).append("\"")
                        .append(status.equals(order.getStatus()) ? " selected" : "").append(">").append(status).append("</option>");
            }
            content.append("</select><button type=\"submit\" class=\"small-action\">Update</button></form></td></tr>");
        }
        if (orders.isEmpty()) content.append("<tr><td colspan=\"7\" class=\"table-empty\">No orders have been placed yet.</td></tr>");
        content.append("</tbody></table></div></section>");
        sendPage(exchange, 200, "Orders", content.toString());
    }

    private void customers(HttpExchange exchange) throws Exception {
        List<User> customers = userService.customers();
        StringBuilder content = adminHeader("Customers", "The readers who have made a home in your bookshop.");
        content.append("<section class=\"admin-panel\"><div class=\"table-wrap\"><table><thead><tr><th>Customer</th><th>Email</th><th>Phone</th><th>Address</th></tr></thead><tbody>");
        for (User customer : customers) {
            content.append("<tr><td><strong>").append(HtmlUtil.escape(customer.getName())).append("</strong></td><td>")
                    .append(HtmlUtil.escape(customer.getEmail())).append("</td><td>")
                    .append(HtmlUtil.escape(customer.getPhone() == null || customer.getPhone().isBlank() ? "—" : customer.getPhone()))
                    .append("</td><td>").append(HtmlUtil.escape(customer.getAddress() == null || customer.getAddress().isBlank() ? "—" : customer.getAddress()))
                    .append("</td></tr>");
        }
        if (customers.isEmpty()) content.append("<tr><td colspan=\"4\" class=\"table-empty\">No customer accounts yet.</td></tr>");
        content.append("</tbody></table></div></section>");
        sendPage(exchange, 200, "Customers", content.toString());
    }

    private void inventory(HttpExchange exchange) throws Exception {
        List<Book> books = bookService.all("");
        StringBuilder content = adminHeader("Inventory", "Monitor current stock across every title.");
        content.append("<section class=\"admin-panel\"><div class=\"table-wrap\"><table><thead><tr><th>Book</th><th>Category</th><th>Current stock</th><th>Stock status</th><th></th></tr></thead><tbody>");
        for (Book book : books) {
            String status = book.getStockQuantity() == 0 ? "OUT OF STOCK"
                    : book.getStockQuantity() < 5 ? "LOW STOCK" : "IN STOCK";
            content.append("<tr><td><strong>").append(HtmlUtil.escape(book.getTitle())).append("</strong><small class=\"table-subline\">")
                    .append(HtmlUtil.escape(book.getAuthor())).append("</small></td><td>").append(HtmlUtil.escape(book.getCategoryName()))
                    .append("</td><td>").append(book.getStockQuantity()).append("</td><td><span class=\"")
                    .append(book.getStockQuantity() < 5 ? "low-stock" : "in-stock").append("\">").append(status)
                    .append("</span></td><td><a class=\"table-link\" href=\"/admin/books/edit?id=").append(book.getId())
                    .append("\">Adjust stock ↗</a></td></tr>");
        }
        if (books.isEmpty()) content.append("<tr><td colspan=\"5\" class=\"table-empty\">No books in the catalog yet.</td></tr>");
        content.append("</tbody></table></div></section>");
        sendPage(exchange, 200, "Inventory", content.toString());
    }

    private StringBuilder adminHeader(String title, String subtitle) {
        return new StringBuilder("<section class=\"admin-page-header\"><div><span class=\"eyebrow\">PAPER &amp; PINE / ADMIN</span><h1>")
                .append(HtmlUtil.escape(title)).append("</h1><p>").append(HtmlUtil.escape(subtitle)).append("</p></div>")
                .append("<nav class=\"admin-nav\"><a href=\"/admin\">Overview</a><a href=\"/admin/books\">Books</a>")
                .append("<a href=\"/admin/categories\">Categories</a><a href=\"/admin/inventory\">Inventory</a>")
                .append("<a href=\"/admin/orders\">Orders</a><a href=\"/admin/customers\">Customers</a></nav></section>");
    }

    private void appendMessage(StringBuilder content, String message) {
        if (message != null && !message.isBlank()) content.append(HtmlUtil.notice(message, "success"));
    }

    private String value(Book book, String field) {
        if (book == null) return "";
        return switch (field) {
            case "isbn" -> HtmlUtil.escape(book.getIsbn());
            case "title" -> HtmlUtil.escape(book.getTitle());
            case "author" -> HtmlUtil.escape(book.getAuthor());
            case "price" -> book.getPrice().toPlainString();
            case "stock" -> String.valueOf(book.getStockQuantity());
            case "year" -> book.getPublishedYear() == null ? "" : book.getPublishedYear().toString();
            case "description" -> HtmlUtil.escape(book.getDescription());
            default -> "";
        };
    }

    private String date(LocalDateTime date) {
        return date == null ? "—" : date.toLocalDate().toString();
    }

    private String payment(String method) {
        if (method == null) return "—";
        return switch (method) {
            case "CASH_ON_DELIVERY" -> "Cash on delivery";
            case "UPI" -> "UPI (simulated)";
            case "CARD" -> "Card (simulated)";
            default -> HtmlUtil.escape(method);
        };
    }

    private int parseId(String value) {
        try {
            int id = Integer.parseInt(value == null ? "" : value);
            if (id > 0) return id;
        } catch (NumberFormatException ignored) {
            // Use the shared validation message below.
        }
        throw new IllegalArgumentException("Choose a valid record.");
    }

    private Integer parseIdSafe(HttpExchange exchange) {
        try {
            Map<String, String> values = "POST".equalsIgnoreCase(exchange.getRequestMethod())
                    ? HttpUtil.form(exchange) : HttpUtil.query(exchange);
            return parseId(values.get("id"));
        } catch (Exception ignored) {
            return null;
        }
    }

    private String databaseOrGeneric(Exception exception) {
        return exception instanceof SQLException ? "Could not save this record. Check for duplicate ISBNs and valid category references."
                : exception.getMessage();
    }

    private void notFound(HttpExchange exchange) throws IOException {
        sendPage(exchange, 404, "Admin page not found",
                "<section class=\"message-page\"><h1>That admin page isn’t available.</h1><a href=\"/admin\">Back to overview</a></section>");
    }
}
