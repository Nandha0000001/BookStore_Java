package com.bookstore.handler;

import com.bookstore.model.Book;
import com.bookstore.model.Category;
import com.bookstore.model.User;
import com.bookstore.service.BookService;
import com.bookstore.service.CartService;
import com.bookstore.util.HtmlUtil;
import com.bookstore.util.HttpUtil;
import com.bookstore.util.SessionManager;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class BookHandler extends BaseHandler {
    private final BookService bookService;
    private final CartService cartService;

    public BookHandler(SessionManager sessions, BookService bookService, CartService cartService) {
        super(sessions);
        this.bookService = bookService;
        this.cartService = cartService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String path = exchange.getRequestURI().getPath();
            if (!"GET".equals(method(exchange))) {
                exchange.getResponseHeaders().set("Allow", "GET");
                sendPage(exchange, 405, "Method not allowed", "<section class=\"message-page\"><h1>That request method isn’t supported.</h1></section>");
                return;
            }
            if ("/book".equals(path)) showDetail(exchange);
            else showCatalog(exchange);
        } catch (Exception exception) {
            failure(exchange, exception);
        }
    }

    private void showCatalog(HttpExchange exchange) throws SQLException, IOException {
        Map<String, String> query = HttpUtil.query(exchange);
        String search = query.getOrDefault("q", "").trim();
        String selectedCategory = query.getOrDefault("category", "");
        List<Book> books = bookService.search(search, selectedCategory);
        List<Category> categories = bookService.categories();
        StringBuilder content = new StringBuilder("<section class=\"page-intro\"><span class=\"eyebrow\">THE COMPLETE CATALOG</span>")
                .append("<h1>Browse the shelves.</h1><p>Take your time. There’s no wrong place to start.</p></section>")
                .append("<section class=\"catalog-tools\"><form method=\"get\" action=\"/books\" class=\"catalog-filter\">")
                .append("<label class=\"search-field\"><span class=\"sr-only\">Search title, author, or ISBN</span><input type=\"search\" name=\"q\" value=\"")
                .append(HtmlUtil.escape(search)).append("\" placeholder=\"Title, author, or ISBN\"></label><label><span class=\"sr-only\">Filter by category</span>")
                .append("<select name=\"category\"><option value=\"\">All categories</option>");
        for (Category category : categories) {
            content.append("<option value=\"").append(category.getId()).append("\"")
                    .append(String.valueOf(category.getId()).equals(selectedCategory) ? " selected" : "")
                    .append(">").append(HtmlUtil.escape(category.getName())).append("</option>");
        }
        content.append("</select></label><button class=\"button button-dark\" type=\"submit\">Find books</button>")
                .append("<a class=\"text-link clear-filter\" href=\"/books\">Clear</a></form><p class=\"result-count\">")
                .append(books.size()).append(books.size() == 1 ? " book" : " books").append(" found</p></section>")
                .append("<div class=\"book-grid catalog-grid\">");
        for (int i = 0; i < books.size(); i++) content.append(bookCard(books.get(i), i));
        if (books.isEmpty()) {
            content.append("<div class=\"empty-state full-width\"><span class=\"eyebrow\">NOT ON THIS SHELF</span><h2>No books matched that search.</h2>")
                    .append("<p>Try a different title, author, or category.</p><a class=\"button button-outline\" href=\"/books\">Browse all books</a></div>");
        }
        content.append("</div>");
        sendPage(exchange, 200, "Browse books", content.toString());
    }

    private void showDetail(HttpExchange exchange) throws SQLException, IOException {
        int id = parsePositive(HttpUtil.query(exchange).get("id"), "That book could not be found.");
        Book book = bookService.find(id);
        if (book == null) {
            sendPage(exchange, 404, "Book not found", "<section class=\"message-page\"><span class=\"eyebrow\">EMPTY SPACE ON THE SHELF</span><h1>We couldn’t find that book.</h1><a class=\"button\" href=\"/books\">Back to books</a></section>");
            return;
        }
        String stock = book.getStockQuantity() == 0 ? "Out of stock" : book.getStockQuantity() < 5
                ? "Only " + book.getStockQuantity() + " left" : "In stock";
        String content = "<div class=\"breadcrumb\"><a href=\"/books\">Books</a><span>/</span><span>"
                + HtmlUtil.escape(book.getCategoryName()) + "</span></div><section class=\"detail-layout\">"
                + "<div class=\"detail-cover cover-olive\"><span class=\"cover-badge\">" + HtmlUtil.escape(book.getCategoryName().toUpperCase())
                + "</span><span class=\"cover-title\">" + HtmlUtil.escape(book.getTitle()) + "</span><span class=\"cover-author\">"
                + HtmlUtil.escape(book.getAuthor()) + "</span><span class=\"cover-imprint\">PAPER &amp; PINE</span></div>"
                + "<div class=\"detail-copy\"><span class=\"eyebrow\">" + HtmlUtil.escape(book.getCategoryName()) + "</span><h1>"
                + HtmlUtil.escape(book.getTitle()) + "</h1><p class=\"detail-author\">by " + HtmlUtil.escape(book.getAuthor()) + "</p>"
                + "<p class=\"detail-price\">" + HtmlUtil.money(book.getPrice()) + "</p><div class=\"detail-description\">"
                + HtmlUtil.escape(book.getDescription()) + "</div><dl class=\"book-facts\"><div><dt>ISBN</dt><dd>" + HtmlUtil.escape(book.getIsbn())
                + "</dd></div><div><dt>Published</dt><dd>" + (book.getPublishedYear() == null ? "—" : book.getPublishedYear())
                + "</dd></div><div><dt>Availability</dt><dd class=\"" + (book.getStockQuantity() == 0 ? "out-stock" : "in-stock")
                + "\">" + HtmlUtil.escape(stock) + "</dd></div></dl>"
                + (book.getStockQuantity() > 0 ? "<form class=\"add-to-cart-form\" method=\"post\" action=\"/cart/add\"><input type=\"hidden\" name=\"bookId\" value=\""
                    + book.getId() + "\"><label>Quantity<input name=\"quantity\" type=\"number\" min=\"1\" max=\""
                    + Math.min(book.getStockQuantity(), 99) + "\" value=\"1\" required></label><button class=\"button button-dark\" type=\"submit\">Add to bag <span>↗</span></button></form>"
                    : "<button class=\"button button-outline\" type=\"button\" disabled>Currently unavailable</button>")
                + "<a class=\"text-link back-books\" href=\"/books\">← Back to the shelves</a></div></section>";
        sendPage(exchange, 200, book.getTitle(), content);
    }

    private String bookCard(Book book, int index) {
        String[] covers = {"cover-olive", "cover-coral", "cover-plum", "cover-blue"};
        String stockClass = book.getStockQuantity() == 0 ? "out-stock" : "in-stock";
        String stockText = book.getStockQuantity() == 0 ? "Out of stock"
                : book.getStockQuantity() < 5 ? "Only " + book.getStockQuantity() + " left" : "In stock";
        String add = book.getStockQuantity() > 0
                ? "<form class=\"quick-add-form\" method=\"post\" action=\"/cart/add\"><input type=\"hidden\" name=\"bookId\" value=\""
                    + book.getId() + "\"><input type=\"hidden\" name=\"quantity\" value=\"1\"><button type=\"submit\" aria-label=\"Add "
                    + HtmlUtil.escape(book.getTitle()) + " to bag\">+</button></form>"
                : "<span class=\"disabled-add\" aria-label=\"Out of stock\">—</span>";
        return "<article class=\"book-card\"><a class=\"book-cover " + covers[index % covers.length] + "\" href=\"/book?id="
                + book.getId() + "\"><span class=\"cover-badge\">" + HtmlUtil.escape(book.getCategoryName()) + "</span>"
                + "<span class=\"cover-title\">" + HtmlUtil.escape(book.getTitle()) + "</span><span class=\"cover-author\">"
                + HtmlUtil.escape(book.getAuthor()) + "</span><span class=\"cover-imprint\">PAPER &amp; PINE</span></a>"
                + "<div class=\"book-card-meta\"><span class=\"book-category\">" + HtmlUtil.escape(book.getCategoryName()) + "</span>"
                + "<a class=\"book-title-link\" href=\"/book?id=" + book.getId() + "\">" + HtmlUtil.escape(book.getTitle()) + "</a>"
                + "<span class=\"book-author-line\">by " + HtmlUtil.escape(book.getAuthor()) + "</span><span class=\"stock-line "
                + stockClass + "\">" + HtmlUtil.escape(stockText) + "</span><div class=\"book-card-bottom\"><strong>"
                + HtmlUtil.money(book.getPrice()) + "</strong><div class=\"book-card-actions\"><a class=\"add-quick\" href=\"/book?id="
                + book.getId() + "\">Details</a>" + add + "</div></div></div></article>";
    }

    private int parsePositive(String value, String message) {
        try {
            int id = Integer.parseInt(value == null ? "" : value);
            if (id > 0) return id;
        } catch (NumberFormatException ignored) {
            // A missing or malformed ID is presented as the same missing-book state.
        }
        throw new IllegalArgumentException(message);
    }
}
