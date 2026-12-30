package io.student.rangiffler.api;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.Optional;

public final class GqlResponse {
    private final int status;
    private final JsonNode payload;

    public GqlResponse(int status, String body) {
        this.status = status;
        this.payload = JsonMapper.shared().readTree(body == null || body.isBlank() ? "{}" : body);
    }

    public int status() {
        return status;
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
}
