package com.bookstore.util;

import com.bookstore.model.User;
import com.sun.net.httpserver.HttpExchange;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SessionManager {
    private static final String COOKIE_NAME = "BOOKSTORE_SESSION";
    private final Map<String, User> sessions = new ConcurrentHashMap<>();

    public User currentUser(HttpExchange exchange) {
        String sessionId = readCookie(exchange, COOKIE_NAME);
        return sessionId == null ? null : sessions.get(sessionId);
    }

    public void login(HttpExchange exchange, User user) {
        String previousId = readCookie(exchange, COOKIE_NAME);
        if (previousId != null) {
            sessions.remove(previousId);
        }
        String sessionId = UUID.randomUUID().toString();
        sessions.put(sessionId, user);
        exchange.getResponseHeaders().add("Set-Cookie",
                COOKIE_NAME + "=" + sessionId + "; Path=/; HttpOnly; SameSite=Lax; Max-Age=43200");
    }

    public void logout(HttpExchange exchange) {
        String sessionId = readCookie(exchange, COOKIE_NAME);
        if (sessionId != null) {
            sessions.remove(sessionId);
        }
        exchange.getResponseHeaders().add("Set-Cookie",
                COOKIE_NAME + "=; Path=/; HttpOnly; SameSite=Lax; Max-Age=0");
    }

    private String readCookie(HttpExchange exchange, String name) {
        String cookieHeader = exchange.getRequestHeaders().getFirst("Cookie");
        if (cookieHeader == null) {
            return null;
        }
        for (String cookie : cookieHeader.split(";")) {
            String[] pair = cookie.trim().split("=", 2);
            if (pair.length == 2 && name.equals(pair[0])) {
                return pair[1];
            }
        }
        return null;
    }
}
