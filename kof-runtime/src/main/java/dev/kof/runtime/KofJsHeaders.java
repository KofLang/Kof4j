package dev.kof.runtime;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Case-insensitive multi-value HTTP header list for the KofJS web server
 * (request and response side). Mirrors the small {@code Headers} surface the
 * JS runtime uses from {@code com.sun.net.httpserver.HttpExchange}:
 * {@code getFirst}, {@code add} (Set-Cookie repeats) and {@code set}
 * (last-wins for every other name).
 */
public final class KofJsHeaders {

    private final List<String[]> entries = new ArrayList<>();

    public synchronized void add(String name, String value) {
        entries.add(new String[]{name, value});
    }

    public synchronized void set(String name, String value) {
        entries.removeIf(e -> e[0].equalsIgnoreCase(name));
        entries.add(new String[]{name, value});
    }

    public synchronized String getFirst(String name) {
        for (String[] e : entries) {
            if (e[0].equalsIgnoreCase(name)) return e[1];
        }
        return null;
    }

    public synchronized List<String> get(String name) {
        List<String> out = new ArrayList<>();
        for (String[] e : entries) {
            if (e[0].equalsIgnoreCase(name)) out.add(e[1]);
        }
        return out;
    }

    synchronized List<String[]> snapshot() {
        return new ArrayList<>(entries);
    }

    /** True when a comma-separated header value carries {@code token} (RFC 7230 list rule). */
    synchronized boolean hasToken(String name, String token) {
        String wanted = token.toLowerCase(Locale.ROOT);
        for (String[] e : entries) {
            if (!e[0].equalsIgnoreCase(name)) continue;
            for (String part : e[1].split(",")) {
                if (part.trim().toLowerCase(Locale.ROOT).equals(wanted)) return true;
            }
        }
        return false;
    }
}
