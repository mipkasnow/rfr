package io.student.rangiffler.auth;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public final class TokenClaims {
    private final JsonNode payload;

    public TokenClaims(String token) {
        this.payload = payload(token);
    }

    public String subject() {
        return payload.required("sub").asString();
    }

    public List<String> audience() {
        JsonNode aud = payload.required("aud");
        if (aud.isArray()) {
            List<String> values = new ArrayList<>(aud.size());
            for (int i = 0; i < aud.size(); i++) {
                values.add(aud.required(i).asString());
            }
            return List.copyOf(values);
        }
        return List.of(aud.asString());
    }

    public List<String> authorities() {
        JsonNode claim = payload.get("authorities");
        if (claim == null || claim.isNull() || claim.isMissingNode()) {
            return List.of();
        }
        if (!claim.isArray()) {
            return List.of(claim.asString());
        }
        List<String> values = new ArrayList<>(claim.size());
        for (int i = 0; i < claim.size(); i++) {
            values.add(claim.required(i).asString());
        }
        return List.copyOf(values);
    }

    public Duration lifetime() {
        return Duration.ofSeconds(payload.required("exp").asLong() - payload.required("iat").asLong());
    }

    @Override
    public String toString() {
        return "TokenClaims[sub=" + subject() + "]";
    }

    private static JsonNode payload(String token) {
        String[] parts = token.split("\\.", -1);
        if (parts.length != 3) {
            throw new IllegalStateException(
                    "JWT must have three Base64URL parts separated by dots, got " + parts.length
            );
        }
        byte[] decoded = Base64.getUrlDecoder().decode(parts[1]);
        return JsonMapper.shared().readTree(new String(decoded, StandardCharsets.UTF_8));
    }
}
