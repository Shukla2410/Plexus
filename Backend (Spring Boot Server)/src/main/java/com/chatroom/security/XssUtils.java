package com.chatroom.security;

import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;

import java.util.regex.Pattern;

/**
 * XSS (Cross-Site Scripting) prevention utility.
 * Sanitizes user input to prevent script injection attacks.
 */
@Component
public class XssUtils {

    // Pattern to detect script tags and javascript: URLs
    private static final Pattern SCRIPT_TAG_PATTERN = Pattern.compile(
            "<script[^>]*>.*?</script>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    private static final Pattern JAVASCRIPT_PATTERN = Pattern.compile(
            "javascript\\s*:",
            Pattern.CASE_INSENSITIVE);

    private static final Pattern EVENT_HANDLER_PATTERN = Pattern.compile(
            "on\\w+\\s*=",
            Pattern.CASE_INSENSITIVE);

    private static final Pattern DATA_URL_PATTERN = Pattern.compile(
            "data\\s*:",
            Pattern.CASE_INSENSITIVE);

    /**
     * Sanitize input string to prevent XSS attacks.
     * Escapes HTML entities and removes dangerous patterns.
     */
    public static String sanitize(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }

        // First, escape HTML entities
        String sanitized = HtmlUtils.htmlEscape(input);

        // Remove any remaining script patterns (should be escaped, but double-check)
        sanitized = SCRIPT_TAG_PATTERN.matcher(sanitized).replaceAll("");
        sanitized = JAVASCRIPT_PATTERN.matcher(sanitized).replaceAll("");
        sanitized = EVENT_HANDLER_PATTERN.matcher(sanitized).replaceAll("");
        sanitized = DATA_URL_PATTERN.matcher(sanitized).replaceAll("");

        return sanitized.trim();
    }

    /**
     * Sanitize for display - lighter sanitization that preserves more formatting.
     * Use this for content that will be displayed as text, not HTML.
     */
    public static String sanitizeForDisplay(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }

        // Just escape HTML entities for display
        return HtmlUtils.htmlEscape(input);
    }

    /**
     * Sanitize username - only allow alphanumeric and underscores.
     */
    public static String sanitizeUsername(String username) {
        if (username == null || username.isEmpty()) {
            return username;
        }

        // Remove any non-alphanumeric characters except underscore
        return username.replaceAll("[^a-zA-Z0-9_]", "").toLowerCase();
    }

    /**
     * Check if input contains potentially dangerous content.
     */
    public static boolean containsDangerousContent(String input) {
        if (input == null || input.isEmpty()) {
            return false;
        }

        String lowerInput = input.toLowerCase();
        return lowerInput.contains("<script") ||
                lowerInput.contains("javascript:") ||
                lowerInput.contains("onerror=") ||
                lowerInput.contains("onload=") ||
                lowerInput.contains("onclick=") ||
                lowerInput.contains("onmouseover=");
    }
}
