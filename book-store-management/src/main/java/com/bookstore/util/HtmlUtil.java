package com.bookstore.util;

import com.bookstore.model.User;

public final class HtmlUtil {
    private HtmlUtil() {}

    public static String escape(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    public static String layout(String title, String content, User user) {
        String accountLink = user == null
                ? "<a href=\"/login\">Sign in</a><a class=\"nav-join\" href=\"/register\">Create account</a>"
                : "<span class=\"nav-greeting\">Hi, " + escape(user.getName()) + "</span>"
                    + (user.isAdmin() ? "<a href=\"/admin\">Admin</a>" : "<a href=\"/orders\">My orders</a>")
                    + "<form class=\"inline-form\" method=\"post\" action=\"/logout\"><button class=\"nav-link\" type=\"submit\">Sign out</button></form>";
        String adminLink = user != null && user.isAdmin() ? "<a href=\"/admin\">Admin</a>" : "";
        return "<!doctype html><html lang=\"en\"><head><meta charset=\"utf-8\">"
                + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">"
                + "<meta name=\"theme-color\" content=\"#f7f4ee\"><title>" + escape(title) + " · Paper &amp; Pine</title>"
                + "<link rel=\"stylesheet\" href=\"/assets/style.css\"></head><body>"
                + "<div class=\"announcement\">A good book makes room for a new idea.</div>"
                + "<header class=\"site-header\"><div class=\"header-main\"><a class=\"brand\" href=\"/\" aria-label=\"Paper and Pine home\">"
                + "<span class=\"brand-mark\">P<span>&amp;</span>P</span><span class=\"brand-name\">paper <em>&amp;</em> pine<small>INDEPENDENT BOOKSELLERS</small></span></a>"
                + "<form class=\"header-search\" action=\"/books\" method=\"get\"><label class=\"sr-only\" for=\"global-search\">Search books</label>"
                + "<input id=\"global-search\" type=\"search\" name=\"q\" placeholder=\"Search titles, authors, ISBN…\"><button type=\"submit\" aria-label=\"Search\">⌕</button></form>"
                + "<div class=\"header-account\">" + accountLink + "<a class=\"cart-link\" href=\"/cart\">Bag <span>↗</span></a></div>"
                + "</div><nav class=\"main-nav\" aria-label=\"Main navigation\"><a href=\"/\">Home</a><a href=\"/books\">Browse books</a>"
                + "<a href=\"/books?category=1\">Programming</a><a href=\"/books?category=5\">Fiction</a><a href=\"/cart\">Your bag</a>"
                + adminLink + "</nav></header><main class=\"page-shell\">" + content + "</main>"
                + "<footer class=\"site-footer\"><div><a class=\"footer-brand\" href=\"/\">paper <em>&amp;</em> pine</a>"
                + "<p>Good books, chosen with care.</p></div><div class=\"footer-note\">An independent bookshop for curious minds.<br><span>Read a little. Think a lot.</span></div>"
                + "<div class=\"footer-bottom\"><span>© 2026 Paper &amp; Pine Bookshop</span><span>Thoughtfully selected, always.</span></div></footer>"
                + "</body></html>";
    }

    public static String notice(String message, String kind) {
        return "<div class=\"notice notice-" + escape(kind) + "\" role=\"status\">" + escape(message) + "</div>";
    }

    public static String money(java.math.BigDecimal value) {
        return "₹" + (value == null ? "0.00" : value.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString());
    }
}
