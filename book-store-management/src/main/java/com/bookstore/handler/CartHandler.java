package com.bookstore.handler;

import com.bookstore.model.CartItem;
import com.bookstore.model.Cart;
import com.bookstore.model.User;
import com.bookstore.service.CartService;
import com.bookstore.util.HtmlUtil;
import com.bookstore.util.HttpUtil;
import com.bookstore.util.SessionManager;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class CartHandler extends BaseHandler {
    private final CartService cartService;

    public CartHandler(SessionManager sessions, CartService cartService) {
        super(sessions);
        this.cartService = cartService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String path = exchange.getRequestURI().getPath();
            if ("GET".equals(method(exchange)) && "/cart".equals(path)) {
                if (!requireCustomer(exchange)) return;
                showCart(exchange, null);
                return;
            }
            if (!"POST".equals(method(exchange))) {
                exchange.getResponseHeaders().set("Allow", "GET, POST");
                sendPage(exchange, 405, "Method not allowed", "<section class=\"message-page\"><h1>That request method isn’t supported.</h1></section>");
                return;
            }
            if (!requireCustomer(exchange)) return;
            Map<String, String> form = HttpUtil.form(exchange);
            User user = currentUser(exchange);
            if ("/cart/add".equals(path)) {
                int bookId = positiveInt(form.get("bookId"), "Choose a book to add.");
                int quantity = positiveInt(form.get("quantity"), "Choose a valid quantity.");
                cartService.add(user.getId(), bookId, quantity);
                showCart(exchange, "Added to your bag.");
            } else if ("/cart/update".equals(path)) {
                int itemId = positiveInt(form.get("itemId"), "Choose a valid cart item.");
                int quantity = positiveInt(form.get("quantity"), "Choose a valid quantity.");
                cartService.update(user.getId(), itemId, quantity);
                showCart(exchange, "Your bag has been updated.");
            } else if ("/cart/remove".equals(path)) {
                cartService.remove(user.getId(), positiveInt(form.get("itemId"), "Choose a valid cart item."));
                showCart(exchange, "Removed from your bag.");
            } else {
                sendPage(exchange, 404, "Page not found", "<section class=\"message-page\"><h1>That cart action isn’t available.</h1><a href=\"/cart\">View your bag</a></section>");
            }
        } catch (Exception exception) {
            failure(exchange, exception);
        }
    }

    private void showCart(HttpExchange exchange, String message) throws Exception {
        User user = currentUser(exchange);
        Cart cart = cartService.cart(user.getId());
        List<CartItem> items = cart.getItems();
        StringBuilder content = new StringBuilder("<section class=\"page-intro\"><span class=\"eyebrow\">YOUR READING LIST, READY TO GO</span>")
                .append("<h1>Your bag.</h1><p>A good book is always worth making room for.</p></section>");
        if (message != null) content.append(HtmlUtil.notice(message, "success"));
        if (items.isEmpty()) {
            content.append("<section class=\"empty-state\"><span class=\"eyebrow\">NOTHING IN THE BAG YET</span><h2>Let’s find something good.</h2>")
                    .append("<p>Your bag is empty. Browse the catalog and add a book when one catches your eye.</p>")
                    .append("<a class=\"button button-dark\" href=\"/books\">Browse books <span>↗</span></a></section>");
            sendPage(exchange, 200, "Your bag", content.toString());
            return;
        }
        BigDecimal total = BigDecimal.ZERO;
        content.append("<div class=\"cart-layout\"><section class=\"cart-items\" aria-label=\"Items in your bag\">");
        for (CartItem item : items) {
            total = total.add(item.getSubtotal());
            content.append("<article class=\"cart-row\"><div class=\"cart-mini-cover\">")
                    .append(HtmlUtil.escape(initials(item.getBook().getTitle()))).append("</div><div class=\"cart-item-info\"><span class=\"book-category\">")
                    .append(HtmlUtil.escape(item.getBook().getCategoryName())).append("</span><a href=\"/book?id=")
                    .append(item.getBook().getId()).append("\" class=\"book-title-link\">").append(HtmlUtil.escape(item.getBook().getTitle()))
                    .append("</a><span class=\"book-author-line\">by ").append(HtmlUtil.escape(item.getBook().getAuthor()))
                    .append("</span><span class=\"stock-line ").append(item.getBook().getStockQuantity() < 5 ? "low-stock" : "in-stock")
                    .append("\">").append(item.getBook().getStockQuantity()).append(" available</span></div><div class=\"cart-row-price\">")
                    .append(HtmlUtil.money(item.getSubtotal())).append("<small>").append(HtmlUtil.money(item.getBook().getPrice())).append(" each</small></div>")
                    .append("<form class=\"quantity-form\" method=\"post\" action=\"/cart/update\"><input type=\"hidden\" name=\"itemId\" value=\"")
                    .append(item.getCartItemId()).append("\"><label><span class=\"sr-only\">Quantity for ")
                    .append(HtmlUtil.escape(item.getBook().getTitle())).append("</span><input name=\"quantity\" type=\"number\" min=\"1\" max=\"")
                    .append(Math.min(item.getBook().getStockQuantity(), 99)).append("\" value=\"").append(item.getQuantity())
                    .append("\" required></label><button class=\"small-action\" type=\"submit\">Update</button></form>")
                    .append("<form method=\"post\" action=\"/cart/remove\"><input type=\"hidden\" name=\"itemId\" value=\"")
                    .append(item.getCartItemId()).append("\"><button class=\"remove-link\" type=\"submit\">Remove</button></form></article>");
        }
        content.append("</section><aside class=\"order-summary\"><span class=\"eyebrow\">A LITTLE SUMMARY</span><h2>Order total</h2>")
                .append("<div class=\"summary-line\"><span>Subtotal</span><strong>").append(HtmlUtil.money(total)).append("</strong></div>")
                .append("<div class=\"summary-line\"><span>Shipping</span><strong>Calculated at checkout</strong></div>")
                .append("<div class=\"summary-total\"><span>Total</span><strong>").append(HtmlUtil.money(total)).append("</strong></div>")
                .append("<a class=\"button button-dark button-wide\" href=\"/checkout\">Continue to checkout <span>↗</span></a>")
                .append("<p class=\"summary-note\">Payments are simulated for this project. No card details are collected.</p>")
                .append("<a class=\"text-link\" href=\"/books\">← Keep browsing</a></aside></div>");
        sendPage(exchange, 200, "Your bag", content.toString());
    }

    private int positiveInt(String value, String message) {
        try {
            int parsed = Integer.parseInt(value == null ? "" : value);
            if (parsed > 0) return parsed;
        } catch (NumberFormatException ignored) {
            // Use the caller's field-specific message.
        }
        throw new IllegalArgumentException(message);
    }

    private String initials(String title) {
        String[] words = title.trim().split("\\s+");
        if (words.length == 1) return words[0].substring(0, Math.min(2, words[0].length())).toUpperCase();
        return (words[0].charAt(0) + "" + words[1].charAt(0)).toUpperCase();
    }
}
