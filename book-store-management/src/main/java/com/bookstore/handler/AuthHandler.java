package com.bookstore.handler;

import com.bookstore.model.User;
import com.bookstore.service.UserService;
import com.bookstore.util.HtmlUtil;
import com.bookstore.util.HttpUtil;
import com.bookstore.util.SessionManager;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.Map;

public class AuthHandler extends BaseHandler {
    private final UserService userService;

    public AuthHandler(SessionManager sessions, UserService userService) {
        super(sessions);
        this.userService = userService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        try {
            if ("/logout".equals(path)) {
                if (!"POST".equals(method(exchange))) {
                    exchange.getResponseHeaders().set("Allow", "POST");
                    sendPage(exchange, 405, "Method not allowed", "<section class=\"message-page\"><h1>Use the sign-out button to end your session.</h1></section>");
                    return;
                }
                sessions.logout(exchange);
                HttpUtil.redirect(exchange, "/");
                return;
            }
            if ("GET".equals(method(exchange))) {
                if (currentUser(exchange) != null) {
                    HttpUtil.redirect(exchange, "/");
                    return;
                }
                if ("/register".equals(path)) showRegister(exchange, null);
                else showLogin(exchange, null, HttpUtil.query(exchange).get("message"));
                return;
            }
            if (!"POST".equals(method(exchange))) {
                exchange.getResponseHeaders().set("Allow", "GET, POST");
                sendPage(exchange, 405, "Method not allowed", "<section class=\"message-page\"><h1>That request method isn’t supported.</h1></section>");
                return;
            }
            Map<String, String> form = HttpUtil.form(exchange);
            if ("/register".equals(path)) {
                User user = userService.register(form.get("name"), form.get("email"), form.get("password"),
                        form.get("phone"), form.get("address"));
                sessions.login(exchange, user);
                HttpUtil.redirect(exchange, "/");
            } else {
                User user = userService.authenticate(form.get("email"), form.get("password"));
                sessions.login(exchange, user);
                HttpUtil.redirect(exchange, user.isAdmin() ? "/admin" : "/books");
            }
        } catch (Exception exception) {
            if (exception instanceof IllegalArgumentException) {
                if ("/register".equals(path)) showRegister(exchange, exception.getMessage());
                else showLogin(exchange, exception.getMessage(), null);
            } else {
                failure(exchange, exception);
            }
        }
    }

    private void showLogin(HttpExchange exchange, String error, String message) throws IOException {
        StringBuilder content = new StringBuilder("<section class=\"auth-layout\"><div class=\"auth-aside\"><span class=\"eyebrow\">WELCOME BACK</span>")
                .append("<h1>Your next good read is waiting.</h1><p>Sign in to pick up where you left off and keep your reading list close.</p>")
                .append("<div class=\"auth-quote\">“A reader lives a thousand lives before he dies.”<small>— George R. R. Martin</small></div></div>")
                .append("<div class=\"auth-form-wrap\"><span class=\"eyebrow\">YOUR BOOKSHOP ACCOUNT</span><h2>Sign in</h2>");
        if (message != null && !message.isBlank()) content.append(HtmlUtil.notice(message, "success"));
        if (error != null) content.append(HtmlUtil.notice(error, "error"));
        content.append("<form class=\"form-stack\" method=\"post\" action=\"/login\"><label>Email address<input type=\"email\" name=\"email\" autocomplete=\"email\" required maxlength=\"150\"></label>")
                .append("<label>Password<input type=\"password\" name=\"password\" autocomplete=\"current-password\" required></label>")
                .append("<button class=\"button button-dark button-wide\" type=\"submit\">Sign in <span>↗</span></button></form>")
                .append("<p class=\"auth-switch\">New to the bookshop? <a href=\"/register\">Create an account</a></p></div></section>");
        sendPage(exchange, error == null ? 200 : 400, "Sign in", content.toString());
    }

    private void showRegister(HttpExchange exchange, String error) throws IOException {
        StringBuilder content = new StringBuilder("<section class=\"auth-layout\"><div class=\"auth-aside register-aside\"><span class=\"eyebrow\">MAKE YOURSELF AT HOME</span>")
                .append("<h1>A little more room for good stories.</h1><p>Create an account to keep your orders and favorite discoveries in one place.</p>")
                .append("<div class=\"auth-quote\">Good books are better when they find their way to you.</div></div>")
                .append("<div class=\"auth-form-wrap\"><span class=\"eyebrow\">JOIN PAPER &amp; PINE</span><h2>Create account</h2>");
        if (error != null) content.append(HtmlUtil.notice(error, "error"));
        content.append("<form class=\"form-stack\" method=\"post\" action=\"/register\"><label>Your name<input name=\"name\" autocomplete=\"name\" required maxlength=\"100\"></label>")
                .append("<label>Email address<input type=\"email\" name=\"email\" autocomplete=\"email\" required maxlength=\"150\"></label>")
                .append("<label>Phone <span class=\"optional\">optional</span><input type=\"tel\" name=\"phone\" autocomplete=\"tel\" maxlength=\"20\"></label>")
                .append("<label>Password <span class=\"optional\">8 characters minimum</span><input type=\"password\" name=\"password\" autocomplete=\"new-password\" required minlength=\"8\" maxlength=\"128\"></label>")
                .append("<label>Address <span class=\"optional\">optional</span><textarea name=\"address\" autocomplete=\"street-address\" rows=\"3\" maxlength=\"1000\"></textarea></label>")
                .append("<button class=\"button button-dark button-wide\" type=\"submit\">Create account <span>↗</span></button></form>")
                .append("<p class=\"auth-switch\">Already have an account? <a href=\"/login\">Sign in</a></p></div></section>");
        sendPage(exchange, error == null ? 200 : 400, "Create account", content.toString());
    }
}
