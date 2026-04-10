package org.example.genericapi.service;

import org.example.genericapi.context.ContextStore;
import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;




@Component
public class UrlResolver {

    private final ContextStore contextStore;

    public UrlResolver(ContextStore contextStore) {
        this.contextStore = contextStore;
    }

    public String resolve(String urlTemplate, String requestId) {
        if (urlTemplate == null || !urlTemplate.contains("{")) {
            return urlTemplate;
        }

        StringBuffer resolved = new StringBuffer();
        Pattern pattern = Pattern.compile("\\{([^}]+)}");
        Matcher matcher = pattern.matcher(urlTemplate);

        while (matcher.find()) {
            String placeholder = matcher.group(1); // e.g. "getID.id"
            String value = resolvePlaceholder(placeholder, requestId);
            matcher.appendReplacement(resolved, Matcher.quoteReplacement(value));
        }

        matcher.appendTail(resolved);
        return resolved.toString();
    }

    private String resolvePlaceholder(String placeholder, String requestId) {
        String[] parts = placeholder.split("\\.", 2);
        if (parts.length != 2) {
            throw new IllegalArgumentException(
                    "Invalid placeholder format: {" + placeholder + "}. Expected {stepName.field}"
            );
        }

        String stepName = parts[0]; // "getID"
        String field = parts[1];    // "id"

        Object value = contextStore.getExtractedValue(requestId, stepName, field);
        if (value == null) {
            throw new IllegalStateException(
                    "No extracted value found for '" + placeholder + "' in request: " + requestId
            );
        }

        return value.toString();
    }
}