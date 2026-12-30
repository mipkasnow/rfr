package io.student.rangiffler.test.auth;

import static org.assertj.core.api.Assertions.assertThat;

import io.student.rangiffler.api.GqlResponse;
import io.student.rangiffler.api.GraphQlClient;
import io.student.rangiffler.auth.Tokens;
import io.student.rangiffler.auth.client.OAuthClient;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.jupiter.annotation.UiTest;
import io.student.rangiffler.jupiter.annotation.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@UiTest
@DisplayName("id_token против rfr-api")
class IdTokenApiTest {
    @Test
    @DisplayName("id_token вместо access token получает HTTP 401 и invalid_token из-за aud")
    void idTokenIsRejectedWithUnauthorized(@User TestUser user) {
        Tokens tokens = new OAuthClient().login(user.username(), user.password());
        GqlResponse response = new GraphQlClient().execute(tokens.idToken(), "query { user { username } }");

        assertThat(response.status()).isEqualTo(401);
        assertThat(response.classification()).isEmpty();
        assertThat(response.header("WWW-Authenticate").orElse(""))
                .contains("invalid_token")
                .contains("aud");
    }
}
