package org.example.genericapi.service;

import org.example.genericapi.context.ContextStore;
import org.example.genericapi.model.ExecutionContext;
import org.example.genericapi.model.StepResult;
import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.jayway.jsonpath.JsonPath;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.regex.Matcher;
import java.util.regex.Pattern;


@Component
public class UrlResolver {

    private final ContextStore contextStore;

    public UrlResolver(ContextStore contextStore) {
        this.contextStore = contextStore;
    }

    /**
     * Resolves placeholders in URL patterns like /users/{getID.id}/albums
     * by looking up previously stored step responses from the ContextStore.
     *
     * @param urlTemplate the raw URL with {stepName.field} placeholders
     * @param requestId   the current execution's request ID
     * @return fully resolved URL string
     */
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

    /**
     * Resolves a single placeholder like "getID.id"
     * -> fetches "getID" step response -> extracts "id" field
     */
    private String resolvePlaceholder(String placeholder, String requestId) {
        String[] parts = placeholder.split("\\.", 2);
        if (parts.length != 2) {
            throw new IllegalArgumentException(
                    "Invalid placeholder format: {" + placeholder + "}. Expected {stepName.field}"
            );
        }

        String stepName = parts[0]; // "getID"
        String fieldName = parts[1]; // "id"

        // Fetch the raw JSON response stored for this step
        String stepResponse = contextStore.getStepResponse(requestId, stepName);
        if (stepResponse == null) {
            throw new IllegalStateException(
                    "No response found for step '" + stepName + "' in request: " + requestId
                            + ". Ensure 'dependsOn' ordering is respected."
            );
        }

        return extractField(stepResponse, fieldName);
    }

    /**
     * Extracts a top-level field value from a JSON string.
     * e.g. {"id": 42, "name": "foo"} + "id" -> "42"
     */
    private String extractField(String json, String fieldName) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(json);

            // Support dot-notation for nested fields e.g. "user.address.city"
            JsonNode node = root;
            for (String key : fieldName.split("\\.")) {
                if (node == null || node.isMissingNode()) break;
                node = node.get(key);
            }

            if (node == null || node.isNull() || node.isMissingNode()) {
                throw new IllegalStateException(
                        "Field '" + fieldName + "' not found in response: " + json
                );
            }

            // Strip quotes for string values so URLs aren't /users/"42"/albums
            return node.isTextual() ? node.asText() : node.toString();

        } catch (Exception e) {
            throw new RuntimeException("Failed to parse step response as JSON: " + json, e);
        }
    }
}
