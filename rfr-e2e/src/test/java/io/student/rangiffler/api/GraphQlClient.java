package io.student.rangiffler.api;

import static io.qameta.allure.model.Parameter.Mode.MASKED;

import io.qameta.allure.Param;
import io.qameta.allure.Step;
import io.qameta.allure.okhttp3.AllureOkHttp3;
import io.student.rangiffler.config.TestConfig;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Response;
import retrofit2.Retrofit;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.LinkedHashMap;
import java.util.Map;

public final class GraphQlClient {
    private static final MediaType JSON = MediaType.get("application/json");
    private static final OkHttpClient HTTP = new OkHttpClient.Builder()
            .addInterceptor(new AllureOkHttp3())
            .build();

    private final GraphQlApi api;

    public GraphQlClient() {
        this(new Retrofit.Builder()
                .baseUrl(TestConfig.apiUrl() + "/")
                .client(HTTP)
                .build()
                .create(GraphQlApi.class));
    }

    private GraphQlClient(GraphQlApi api) {
        this.api = api;
    }

    @Step("Выполнить GraphQL в rfr-api")
    public GqlResponse execute(@Param(mode = MASKED) String accessToken, String query) {
        ObjectNode body = JsonMapper.shared().createObjectNode();
        body.put("query", query);
        try {
            Response<ResponseBody> response = api.execute(
                    "Bearer " + accessToken,
                    RequestBody.create(body.toString(), JSON)
            ).execute();
            try (ResponseBody content = response.isSuccessful() ? response.body() : response.errorBody()) {
                return new GqlResponse(
                        response.code(),
                        content == null ? "" : content.string(),
                        headers(response)
                );
            }
        } catch (IOException error) {
            throw new UncheckedIOException("POST " + TestConfig.apiUrl() + "/graphql failed", error);
        }
    }

    @Override
    public String toString() {
        return "GraphQlClient";
    }

    private static Map<String, String> headers(Response<?> response) {
        Map<String, String> headers = new LinkedHashMap<>();
        for (String name : response.headers().names()) {
            headers.put(name, response.headers().get(name));
        }
        return headers;
    }
}
