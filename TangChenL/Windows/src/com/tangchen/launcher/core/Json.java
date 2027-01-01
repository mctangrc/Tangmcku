package com.tangchen.launcher.core;

import java.util.*;

/** 极简 JSON 解析器（零依赖），只做解析，不做序列化 */
public final class Json {
    private final String src;
    private int pos;

    private Json(String s) { this.src = s; }

    public static Object parse(String text) {
        Json p = new Json(text);
        p.ws();
        Object v = p.value();
        p.ws();
        return v;
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> parseObject(String text) {
        Object o = parse(text);
        if (o instanceof Map) return (Map<String, Object>) o;
        throw new IllegalArgumentException("不是 JSON 对象");
    }

    // ---- 取值辅助 ----
    public static String str(Map<String, Object> m, String key, String def) {
        Object v = m == null ? null : m.get(key);
        return v == null ? def : String.valueOf(v);
    }

    public static Map<String, Object> obj(Map<String, Object> m, String key) {
        Object v = m == null ? null : m.get(key);
        return v instanceof Map ? castMap(v) : null;
    }

    public static List<Object> arr(Map<String, Object> m, String key) {
        Object v = m == null ? null : m.get(key);
        return v instanceof List ? castList(v) : null;
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> asMap(Object o) {
        return o instanceof Map ? (Map<String, Object>) o : null;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> castMap(Object o) { return (Map<String, Object>) o; }

    @SuppressWarnings("unchecked")
    private static List<Object> castList(Object o) { return (List<Object>) o; }

    public static boolean bool(Map<String, Object> m, String key, boolean def) {
        Object v = m == null ? null : m.get(key);
        if (v instanceof Boolean) return (Boolean) v;
        return def;
    }

    public static long num(Map<String, Object> m, String key, long def) {
        Object v = m == null ? null : m.get(key);
        if (v instanceof Number) return ((Number) v).longValue();
        return def;
    }

    // ---- 解析实现 ----
    private void ws() {
        while (pos < src.length()) {
            char c = src.charAt(pos);
            if (c == ' ' || c == '\n' || c == '\r' || c == '\t') pos++;
            else break;
        }
    }

    private Object value() {
        char c = src.charAt(pos);
        switch (c) {
            case '{': return object();
            case '[': return array();
            case '"': return string();
            case 't': expect("true"); return Boolean.TRUE;
            case 'f': expect("false"); return Boolean.FALSE;
            case 'n': expect("null"); return null;
            default: return number();
        }
    }

    private void expect(String lit) {
        if (!src.startsWith(lit, pos)) throw err("期望 " + lit);
        pos += lit.length();
    }

    private Map<String, Object> object() {
        Map<String, Object> m = new LinkedHashMap<>();
        pos++; // {
        ws();
        if (src.charAt(pos) == '}') { pos++; return m; }
        while (true) {
            ws();
            if (src.charAt(pos) != '"') throw err("期望键名");
            String k = string();
            ws();
            if (src.charAt(pos) != ':') throw err("期望 :");
            pos++;
            ws();
            m.put(k, value());
            ws();
            char c = src.charAt(pos);
            if (c == ',') { pos++; continue; }
            if (c == '}') { pos++; break; }
            throw err("期望 , 或 }");
        }
        return m;
    }

    private List<Object> array() {
        List<Object> list = new ArrayList<>();
        pos++; // [
        ws();
        if (src.charAt(pos) == ']') { pos++; return list; }
        while (true) {
            ws();
            list.add(value());
            ws();
            char c = src.charAt(pos);
            if (c == ',') { pos++; continue; }
            if (c == ']') { pos++; break; }
            throw err("期望 , 或 ]");
        }
        return list;
    }

    private String string() {
        StringBuilder sb = new StringBuilder();
        pos++; // "
        while (pos < src.length()) {
            char c = src.charAt(pos++);
            if (c == '"') return sb.toString();
            if (c == '\\') {
                char e = src.charAt(pos++);
                switch (e) {
                    case '"': sb.append('"'); break;
                    case '\\': sb.append('\\'); break;
                    case '/': sb.append('/'); break;
                    case 'b': sb.append('\b'); break;
                    case 'f': sb.append('\f'); break;
                    case 'n': sb.append('\n'); break;
                    case 'r': sb.append('\r'); break;
                    case 't': sb.append('\t'); break;
                    case 'u':
                        sb.append((char) Integer.parseInt(src.substring(pos, pos + 4), 16));
                        pos += 4;
                        break;
                    default: sb.append(e);
                }
            } else {
                sb.append(c);
            }
        }
        throw err("字符串未闭合");
    }

    private Object number() {
        int start = pos;
        while (pos < src.length()) {
            char c = src.charAt(pos);
            if (c == '-' || c == '+' || c == '.' || c == 'e' || c == 'E' || (c >= '0' && c <= '9')) pos++;
            else break;
        }
        String n = src.substring(start, pos);
        if (n.contains(".") || n.contains("e") || n.contains("E")) return Double.parseDouble(n);
        try { return Long.parseLong(n); } catch (NumberFormatException e) { return Double.parseDouble(n); }
    }

    private IllegalArgumentException err(String msg) {
        return new IllegalArgumentException("JSON 解析错误(" + pos + "): " + msg);
    }
}
