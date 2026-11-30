package org.delcom.ifs25053springbootcashflow.adapter.ai;

import org.delcom.ifs25053springbootcashflow.domain.exception.DomainException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class Json {
    private final String s;
    private int i;

    private Json(String s) { this.s = s; }

    static Object parse(String text) throws DomainException {
        Json j = new Json(text);
        Object value = j.value();
        j.ws();
        if (j.i != text.length()) throw j.err();
        return value;
    }

    static String quote(String v) {
        StringBuilder b = new StringBuilder("\"");
        for (char c : v.toCharArray()) {
            switch (c) {
                case '"' -> b.append("\\\"");
                case '\\' -> b.append("\\\\");
                case '\n' -> b.append("\\n");
                case '\r' -> b.append("\\r");
                case '\t' -> b.append("\\t");
                default -> {
                    if (c < 0x20) b.append(String.format("\\u%04x", (int) c)); else b.append(c);
                }
            }
        }
        return b.append('"').toString();
    }

    private DomainException err() { return new DomainException("JSON tidak valid pada posisi " + i); }

    private void ws() { while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++; }

    private boolean peek(char c) { return i < s.length() && s.charAt(i) == c; }

    private boolean take(char c) {
        if (peek(c)) { i++; return true; }
        return false;
    }

    private void expect(char c) throws DomainException { if (!take(c)) throw err(); }

    private Object value() throws DomainException {
        ws();
        if (i >= s.length()) throw err();
        char c = s.charAt(i);
        if (c == '{') return object();
        if (c == '[') return array();
        if (c == '"') return string();
        if (s.startsWith("true", i)) { i += 4; return Boolean.TRUE; }
        if (s.startsWith("false", i)) { i += 5; return Boolean.FALSE; }
        if (s.startsWith("null", i)) { i += 4; return null; }
        return number();
    }

    private Map<String, Object> object() throws DomainException {
        Map<String, Object> map = new LinkedHashMap<>();
        i++;
        ws();
        if (take('}')) return map;
        do {
            ws();
            String key = string();
            ws();
            expect(':');
            map.put(key, value());
            ws();
        } while (take(','));
        expect('}');
        return map;
    }

    private List<Object> array() throws DomainException {
        List<Object> list = new ArrayList<>();
        i++;
        ws();
        if (take(']')) return list;
        do {
            list.add(value());
            ws();
        } while (take(','));
        expect(']');
        return list;
    }

    private String string() throws DomainException {
        expect('"');
        StringBuilder b = new StringBuilder();
        while (i < s.length()) {
            char c = s.charAt(i++);
            if (c == '"') return b.toString();
            if (c != '\\') { b.append(c); continue; }
            if (i >= s.length()) break;
            char e = s.charAt(i++);
            switch (e) {
                case 'n' -> b.append('\n');
                case 't' -> b.append('\t');
                case 'r' -> b.append('\r');
                case 'u' -> b.append(unicode());
                default -> b.append(e);
            }
        }
        throw err();
    }

    private char unicode() throws DomainException {
        if (i + 4 > s.length()) throw err();
        try {
            char ch = (char) Integer.parseInt(s.substring(i, i + 4), 16);
            i += 4;
            return ch;
        } catch (NumberFormatException e) {
            throw err();
        }
    }

    private Object number() throws DomainException {
        int start = i;
        while (i < s.length() && "+-0123456789.eE".indexOf(s.charAt(i)) >= 0) i++;
        if (start == i) throw err();
        try {
            return Double.parseDouble(s.substring(start, i));
        } catch (NumberFormatException e) {
            throw err();
        }
    }
}