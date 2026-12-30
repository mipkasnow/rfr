package io.student.rangiffler.api;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.Map;
import java.util.Optional;

public final class GqlResponse {
    private final int status;
    private final JsonNode payload;
    private final Map<String, String> headers;

    public GqlResponse(int status, String body, Map<String, String> headers) {
        this.status = status;
        this.payload = payload(body);
        this.headers = Map.copyOf(headers);
    }

    public int status() {
        return status;
    }

    public Optional<String> header(String name) {
        return headers.entrySet().stream()
                .filter(entry -> entry.getKey().equalsIgnoreCase(name))
                .map(Map.Entry::getValue)
                .findFirst();
    }

    public Optional<String> classification() {
        JsonNode errors = payload.get("errors");
        if (errors == null || !errors.isArray() || errors.isEmpty()) {
            return Optional.empty();
        }
        JsonNode classification = errors.required(0).path("extensions").path("classification");
        if (classification.isMissingNode() || classification.isNull()) {
            return Optional.empty();
        }
        return Optional.of(classification.asString());
    }

    public JsonNode data() {
        JsonNode data = payload.get("data");
        if (data == null || data.isMissingNode()) {
            return JsonMapper.shared().nullNode();
        }
        return data;
    }

    @Override
    public String toString() {
        return "GqlResponse[status=" + status + ", classification=" + classification().orElse("-") + "]";
    }

    private static JsonNode payload(String body) {
        if (body == null || body.isBlank()) {
            return JsonMapper.shared().createObjectNode();
        }
        try {
            return JsonMapper.shared().readTree(body);
        } catch (JacksonException error) {
            return JsonMapper.shared().createObjectNode();
        }
    }
}
