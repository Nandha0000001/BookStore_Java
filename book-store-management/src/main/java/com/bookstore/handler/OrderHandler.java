package com.bookstore.handler;

import com.bookstore.model.CartItem;
import com.bookstore.model.OrderItem;
import com.bookstore.model.Order;
import com.bookstore.model.User;
import com.bookstore.service.CartService;
import com.bookstore.service.OrderService;
import com.bookstore.util.HtmlUtil;
import com.bookstore.util.HttpUtil;
import com.bookstore.util.SessionManager;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class OrderHandler extends BaseHandler {
    private final OrderService orderService;
    private final CartService cartService;

    public OrderHandler(SessionManager sessions, OrderService orderService, CartService cartService) {
        super(sessions);
        this.orderService = orderService;
        this.cartService = cartService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String path = exchange.getRequestURI().getPath();
            if (!requireCustomer(exchange)) return;
            if ("GET".equals(method(exchange))) {
                if ("/checkout".equals(path)) showCheckout(exchange, null);
                else if ("/orders".equals(path)) showOrders(exchange);
                else if ("/order".equals(path)) showOrder(exchange);
                else notFound(exchange);
                return;
            }
            if (!"POST".equals(method(exchange))) {
                exchange.getResponseHeaders().set("Allow", "GET, POST");
                sendPage(exchange, 405, "Method not allowed", "<section class=\"message-page\"><h1>That request method isn’t supported.</h1></section>");
                return;
            }
            if (!"/checkout".equals(path)) {
                notFound(exchange);
                return;
            }
            Map<String, String> form = HttpUtil.form(exchange);
            int orderId = orderService.placeOrder(currentUser(exchange).getId(), form.get("paymentMethod"));
            HttpUtil.redirect(exchange, "/order?id=" + orderId + "&placed=1");
        } catch (Exception exception) {
            if (exception instanceof IllegalArgumentException && "/checkout".equals(exchange.getRequestURI().getPath())) {
                try {
                    showCheckout(exchange, exception.getMessage());
                } catch (Exception renderException) {
                    failure(exchange, renderException);
                }
            } else {
                failure(exchange, exception);
            }
        }
    }

    private void showCheckout(HttpExchange exchange, String error) throws Exception {
        User user = currentUser(exchange);
        List<CartItem> items = cartService.items(user.getId());
        if (items.isEmpty()) {
            HttpUtil.redirect(exchange, "/cart");
            return;
        }
        BigDecimal total = items.stream().map(CartItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        StringBuilder content = new StringBuilder("<section class=\"page-intro\"><span class=\"eyebrow\">ONE LAST STEP</span><h1>Checkout.</h1>")
                .append("<p>Review your details and choose a simulated payment method.</p></section>");
        if (error != null) content.append(HtmlUtil.notice(error, "error"));
        content.append("<div class=\"checkout-layout\"><section class=\"checkout-main\"><div class=\"checkout-block\"><span class=\"eyebrow\">01 / CUSTOMER</span>")
                .append("<h2>Delivery details</h2><div class=\"customer-card\"><strong>").append(HtmlUtil.escape(user.getName()))
                .append("</strong><span>").append(HtmlUtil.escape(user.getEmail())).append("</span><span>")
                .append(HtmlUtil.escape(user.getPhone() == null || user.getPhone().isBlank() ? "No phone number added" : user.getPhone()))
                .append("</span><span>").append(HtmlUtil.escape(user.getAddress() == null || user.getAddress().isBlank()
                        ? "No address added — add one in your account profile." : user.getAddress())).append("</span></div></div>")
                .append("<div class=\"checkout-block\"><span class=\"eyebrow\">02 / PAYMENT</span><h2>How would you like to pay?</h2>")
                .append("<form class=\"form-stack\" method=\"post\" action=\"/checkout\"><label class=\"payment-choice\"><input type=\"radio\" name=\"paymentMethod\" value=\"CASH_ON_DELIVERY\" checked>")
                .append("<span><strong>Cash on delivery</strong><small>Pay when your books arrive</small></span><b>COD</b></label>")
                .append("<label class=\"payment-choice\"><input type=\"radio\" name=\"paymentMethod\" value=\"UPI\"><span><strong>UPI</strong><small>Simulated payment — no UPI details needed</small></span><b>UPI</b></label>")
                .append("<label class=\"payment-choice\"><input type=\"radio\" name=\"paymentMethod\" value=\"CARD\"><span><strong>Card</strong><small>Simulated payment — no card details collected</small></span><b>CARD</b></label>")
                .append("<button class=\"button button-dark button-wide\" type=\"submit\">Place order · ").append(HtmlUtil.money(total)).append(" <span>↗</span></button></form>")
                .append("<p class=\"summary-note\">This is a demo payment flow; it does not contact a bank or payment provider.</p></div></section>")
                .append("<aside class=\"order-summary\"><span class=\"eyebrow\">03 / YOUR BOOKS</span><h2>Order summary</h2>");
        for (CartItem item : items) {
            content.append("<div class=\"summary-book\"><span>").append(item.getQuantity()).append(" × ")
                    .append(HtmlUtil.escape(item.getBook().getTitle())).append("</span><strong>")
                    .append(HtmlUtil.money(item.getSubtotal())).append("</strong></div>");
        }
        content.append("<div class=\"summary-total\"><span>Total</span><strong>").append(HtmlUtil.money(total)).append("</strong></div>")
                .append("<a class=\"text-link\" href=\"/cart\">← Back to your bag</a></aside></div>");
        sendPage(exchange, error == null ? 200 : 400, "Checkout", content.toString());
    }

    private void showOrders(HttpExchange exchange) throws Exception {
        List<Order> orders = orderService.customerOrders(currentUser(exchange).getId());
        StringBuilder content = new StringBuilder("<section class=\"page-intro\"><span class=\"eyebrow\">YOUR PAPER TRAIL</span><h1>My orders.</h1>")
                .append("<p>Every good read starts somewhere.</p></section>");
        if (orders.isEmpty()) {
            content.append("<section class=\"empty-state\"><span class=\"eyebrow\">NO ORDERS YET</span><h2>Your next chapter is out there.</h2>")
                    .append("<p>When you place an order, you’ll find its status and details here.</p><a class=\"button button-dark\" href=\"/books\">Browse the catalog <span>↗</span></a></section>");
        } else {
            content.append("<div class=\"table-wrap\"><table><thead><tr><th>Order</th><th>Date</th><th>Payment</th><th>Status</th><th>Total</th><th></th></tr></thead><tbody>");
            for (Order order : orders) content.append(orderRow(order));
            content.append("</tbody></table></div>");
        }
        sendPage(exchange, 200, "My orders", content.toString());
    }

    private void showOrder(HttpExchange exchange) throws Exception {
        int id = parseId(HttpUtil.query(exchange).get("id"));
        User user = currentUser(exchange);
        Integer owner = user.isAdmin() ? null : user.getId();
        Order order = orderService.find(id, owner);
        if (order == null) {
            sendPage(exchange, 404, "Order not found", "<section class=\"message-page\"><span class=\"eyebrow\">NOT HERE</span><h1>We couldn’t find that order.</h1><a class=\"button\" href=\"/orders\">View my orders</a></section>");
            return;
        }
        List<OrderItem> lines = orderService.lines(id);
        StringBuilder content = new StringBuilder("<section class=\"page-intro\"><span class=\"eyebrow\">ORDER #")
                .append(order.getId()).append("</span><h1>Thank you for your order.</h1><p>Placed ")
                .append(formatDate(order)).append(" · ").append(HtmlUtil.escape(order.getStatus())).append("</p></section>");
        if ("1".equals(HttpUtil.query(exchange).get("placed"))) content.append(HtmlUtil.notice("Your order has been placed successfully.", "success"));
        content.append("<div class=\"order-detail-layout\"><section class=\"checkout-block\"><span class=\"eyebrow\">THE BOOKS</span><h2>What’s on the way</h2>");
        for (OrderItem line : lines) {
            content.append("<div class=\"order-line\"><span><strong>").append(HtmlUtil.escape(line.getTitle()))
                    .append("</strong><small>").append(line.getQuantity()).append(" × ").append(HtmlUtil.money(line.getPrice()))
                    .append("</small></span><strong>").append(HtmlUtil.money(line.getSubtotal())).append("</strong></div>");
        }
        content.append("</section><aside class=\"order-summary\"><span class=\"eyebrow\">ORDER SUMMARY</span><h2>")
                .append(HtmlUtil.money(order.getTotal())).append("</h2><div class=\"summary-line\"><span>Order status</span><strong>")
                .append(HtmlUtil.escape(order.getStatus())).append("</strong></div><div class=\"summary-line\"><span>Payment method</span><strong>")
                .append(paymentLabel(order.getPaymentMethod())).append("</strong></div><div class=\"summary-line\"><span>Payment status</span><strong>")
                .append(HtmlUtil.escape(order.getPaymentStatus())).append("</strong></div><a class=\"text-link\" href=\"/orders\">← All orders</a></aside></div>");
        sendPage(exchange, 200, "Order " + order.getId(), content.toString());
    }

    private String orderRow(Order order) {
        return "<tr><td><a class=\"table-link\" href=\"/order?id=" + order.getId() + "\">#" + order.getId() + "</a></td><td>"
                + formatDate(order) + "</td><td>" + paymentLabel(order.getPaymentMethod()) + "</td><td><span class=\"status-pill status-"
                + HtmlUtil.escape(order.getStatus().toLowerCase()) + "\">" + HtmlUtil.escape(order.getStatus()) + "</span></td><td>"
                + HtmlUtil.money(order.getTotal()) + "</td><td><a class=\"table-link\" href=\"/order?id=" + order.getId() + "\">Details ↗</a></td></tr>";
    }

    private String formatDate(Order order) {
        return order.getOrderDate() == null ? "—"
                : order.getOrderDate().toLocalDate().toString() + " · " + order.getOrderDate().toLocalTime().withSecond(0).withNano(0);
    }

    private String paymentLabel(String method) {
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
            // The standard missing-order view handles malformed IDs.
        }
        throw new IllegalArgumentException("Choose a valid order.");
    }

    private void notFound(HttpExchange exchange) throws IOException {
        sendPage(exchange, 404, "Page not found", "<section class=\"message-page\"><h1>That page isn’t available.</h1><a href=\"/orders\">View my orders</a></section>");
    }
}
