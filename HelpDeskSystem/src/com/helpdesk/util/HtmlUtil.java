package com.helpdesk.util;

public final class HtmlUtil {

    private HtmlUtil() {
    }

    /**
     * Escapes text for safe inclusion inside HTML body text and quoted attributes.
     */
    public static String escape(Object value) {
        if (value == null) {
            return "";
        }
        String text = value.toString();
        StringBuilder sb = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '&' -> sb.append("&amp;");
                case '<' -> sb.append("&lt;");
                case '>' -> sb.append("&gt;");
                case '"' -> sb.append("&quot;");
                case '\'' -> sb.append("&#39;");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * Returns the dashboard path matching the given role.
     */
    public static String dashboardPath(String role) {
        if ("Admin".equalsIgnoreCase(role)) {
            return "admin-dashboard.jsp";
        }
        if ("Agent".equalsIgnoreCase(role)) {
            return "agent-dashboard";
        }
        if ("User".equalsIgnoreCase(role)) {
            return "user-dashboard";
        }
        return "login.jsp";
    }

    /**
     * Parses a positive integer (> 0) from a request parameter, returning -1 if invalid.
     */
    public static int parsePositiveInt(String value) {
        if (value == null || value.trim().isEmpty()) {
            return -1;
        }
        try {
            int parsed = Integer.parseInt(value.trim());
            return parsed > 0 ? parsed : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
