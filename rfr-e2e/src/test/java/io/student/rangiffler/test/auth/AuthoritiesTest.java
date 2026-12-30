package io.student.rangiffler.test.auth;

import static org.assertj.core.api.Assertions.assertThat;

import io.student.rangiffler.api.GqlResponse;
import io.student.rangiffler.api.GraphQlClient;
import io.student.rangiffler.auth.TokenClaims;
import io.student.rangiffler.auth.client.OAuthClient;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.domain.Authority;
import io.student.rangiffler.jupiter.annotation.UiTest;
import io.student.rangiffler.jupiter.annotation.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@UiTest
@DisplayName("Права пользователя в rfr-api")
class AuthoritiesTest {
    private static final String PROFILE_QUERY = "query { user { username } }";
    private static final String PROFILE_MUTATION = "mutation { user(input: {firstname: \"Restricted\"}) { username firstname } }";

    @Test
    @DisplayName("В access token пользователя только с read лежит одно право read")
    void readOnlyTokenContainsOnlyRead(@User(authorities = Authority.READ) TestUser user) {
        TokenClaims claims = new TokenClaims(login(user));
        assertThat(claims.authorities()).containsExactly("read");
    }

    @Test
    @DisplayName("Пользователь только с read читает свой профиль")
    void readOnlyUserReadsProfile(@User(authorities = Authority.READ) TestUser user) {
        GqlResponse response = execute(user, PROFILE_QUERY);
        assertThat(response.status()).isEqualTo(200);
        assertThat(response.classification()).isEmpty();
        assertThat(response.data().path("user").path("username").asString()).isEqualTo(user.username());
    }

    @Test
    @DisplayName("Пользователь только с read не может изменить профиль")
    void readOnlyUserCannotUpdateProfile(@User(authorities = Authority.READ) TestUser user) {
        assertForbidden(execute(user, PROFILE_MUTATION));
    }

    @Test
    @DisplayName("Пользователь только с write не читает профиль, но может его изменить")
    void writeOnlyUserCannotReadButCanUpdate(@User(authorities = Authority.WRITE) TestUser user) {
        assertForbidden(execute(user, PROFILE_QUERY));

        GqlResponse mutation = execute(user, PROFILE_MUTATION);
        assertThat(mutation.status()).isEqualTo(200);
        assertThat(mutation.classification()).isEmpty();
        assertThat(mutation.data().path("user").path("firstname").asString()).isEqualTo("Restricted");
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {PROFILE_QUERY, PROFILE_MUTATION})
    @DisplayName("Пользователь без прав получает FORBIDDEN на запрос и на мутацию")
    void userWithoutAuthoritiesIsForbidden(String operation, @User(authorities = {}) TestUser user) {
        assertForbidden(execute(user, operation));
    }

    private static void assertForbidden(GqlResponse response) {
        assertThat(response.status()).isEqualTo(200);
        assertThat(response.classification()).contains("FORBIDDEN");
        assertThat(response.data().isNull()).isTrue();
    }

    private static GqlResponse execute(TestUser user, String query) {
        return new GraphQlClient().execute(login(user), query);
    }

    private static String login(TestUser user) {
        return new OAuthClient().login(user.username(), user.password()).accessToken();
    }
}
