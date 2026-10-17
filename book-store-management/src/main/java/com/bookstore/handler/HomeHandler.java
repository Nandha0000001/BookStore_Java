package com.bookstore.handler;

import com.bookstore.model.Book;
import com.bookstore.model.Category;
import com.bookstore.service.BookService;
import com.bookstore.util.HtmlUtil;
import com.bookstore.util.HttpUtil;
import com.bookstore.util.SessionManager;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class HomeHandler extends BaseHandler {
    private final BookService bookService;

    public HomeHandler(SessionManager sessions, BookService bookService) {
        super(sessions);
        this.bookService = bookService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            if (!"/".equals(exchange.getRequestURI().getPath())) {
                sendPage(exchange, 404, "Page not found", "<section class=\"message-page\"><h1>Page not found</h1><a href=\"/\">Return to the bookshop</a></section>");
                return;
            }
            if (!"GET".equals(method(exchange))) {
                exchange.getResponseHeaders().set("Allow", "GET");
                sendPage(exchange, 405, "Method not allowed", "<section class=\"message-page\"><h1>That request method isn’t supported.</h1></section>");
                return;
            }
            List<Book> featured = bookService.featured();
            List<Category> categories = bookService.categories();
            StringBuilder content = new StringBuilder();
            content.append("<section class=\"hero\"><div class=\"hero-copy\"><span class=\"eyebrow\">THE INDEPENDENT BOOKSHOP</span>")
                    .append("<h1>Find your next<br><em>favorite chapter.</em></h1>")
                    .append("<p>Books for long afternoons, fresh perspectives, and the ideas that stay with you.</p>")
                    .append("<a class=\"button button-dark\" href=\"/books\">Explore the shelves <span>↗</span></a>")
                    .append("<div class=\"hero-caption\"><span class=\"hero-stamp\">P&amp;P</span><span>Selected with curiosity.<br>Read at your own pace.</span></div></div>")
                    .append("<div class=\"hero-art\" aria-label=\"A stack of carefully chosen books\"><div class=\"sun-disc\"></div>")
                    .append("<div class=\"book-illustration book-cream\"><span>THE ART OF<br>NOTICING</span><small>ELENA WARD</small></div>")
                    .append("<div class=\"book-illustration book-rust\"><span>SMALL<br>WONDERS</span><small>J. M. RIVERS</small></div>")
                    .append("<div class=\"book-illustration book-green\"><span>FIELD<br>NOTES</span><small>NOAH BELL</small></div>")
                    .append("<span class=\"art-caption\">A shelf for every kind of curious.</span></div></section>");
            content.append("<div class=\"section-heading\"><div><span class=\"eyebrow\">A FEW GOOD PLACES TO START</span><h2>Browse by mood</h2></div>")
                    .append("<a class=\"text-link\" href=\"/books\">All categories <span>↗</span></a></div><div class=\"category-list\">");
            for (Category category : categories) {
                content.append("<a class=\"category-chip\" href=\"/books?category=").append(category.getId()).append("\">")
                        .append(HtmlUtil.escape(category.getName())).append("<span>↗</span></a>");
            }
            content.append("</div><div class=\"section-heading featured-heading\"><div><span class=\"eyebrow\">HANDPICKED FOR YOU</span>")
                    .append("<h2>On our shelves</h2></div><a class=\"text-link\" href=\"/books\">Shop all books <span>↗</span></a></div>")
                    .append("<div class=\"book-grid\">");
            for (int i = 0; i < featured.size(); i++) content.append(bookCard(featured.get(i), i));
            if (featured.isEmpty()) {
                content.append("<p class=\"muted\">No featured books are in stock right now. Browse the full catalog for current availability.</p>");
            }
            content.append("</div><section class=\"shop-note\"><span class=\"eyebrow\">A NOTE FROM THE BOOKSHOP</span>")
                    .append("<p>“The right book doesn’t tell you what to think. It gives your thoughts somewhere new to go.”</p>")
                    .append("<a class=\"text-link\" href=\"/books\">Come find it <span>↗</span></a></section>");
            sendPage(exchange, 200, "Independent bookshop", content.toString());
        } catch (Exception exception) {
            if (exception instanceof SQLException || exception instanceof IllegalStateException) {
                sendPage(exchange, 503, "Database setup required", databaseSetup());
            } else {
                failure(exchange, exception);
            }
        }
    }

    private String bookCard(Book book, int index) {
        String[] colors = {"cover-olive", "cover-coral", "cover-plum", "cover-blue"};
        String badge = index == 0 ? "EDITOR’S PICK" : book.getCategoryName().toUpperCase();
        return "<article class=\"book-card\"><a class=\"book-cover " + colors[index % colors.length] + "\" href=\"/book?id="
                + book.getId() + "\"><span class=\"cover-badge\">" + HtmlUtil.escape(badge) + "</span>"
                + "<span class=\"cover-title\">" + HtmlUtil.escape(book.getTitle()) + "</span><span class=\"cover-author\">"
                + HtmlUtil.escape(book.getAuthor()) + "</span><span class=\"cover-imprint\">PAPER &amp; PINE</span></a>"
                + "<div class=\"book-card-meta\"><span class=\"book-category\">" + HtmlUtil.escape(book.getCategoryName()) + "</span>"
                + "<a class=\"book-title-link\" href=\"/book?id=" + book.getId() + "\">" + HtmlUtil.escape(book.getTitle()) + "</a>"
                + "<span class=\"book-author-line\">by " + HtmlUtil.escape(book.getAuthor()) + "</span>"
                + "<div class=\"book-card-bottom\"><strong>" + HtmlUtil.money(book.getPrice()) + "</strong><a class=\"add-quick\" href=\"/book?id="
                + book.getId() + "\">View book <span>↗</span></a></div></div></article>";
    }
}
