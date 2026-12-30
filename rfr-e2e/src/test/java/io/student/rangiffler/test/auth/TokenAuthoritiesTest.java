package io.student.rangiffler.test.auth;

import static org.assertj.core.api.Assertions.assertThat;

import io.student.rangiffler.api.GqlResponse;
import io.student.rangiffler.api.GraphQlClient;
import io.student.rangiffler.auth.client.OAuthClient;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.data.db.AuthorityGrant;
import io.student.rangiffler.domain.Authority;
import io.student.rangiffler.jupiter.annotation.UiTest;
import io.student.rangiffler.jupiter.annotation.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@UiTest
@DisplayName("Права в токене после изменения грантов")
class TokenAuthoritiesTest {
    private static final String PROFILE_MUTATION =
            "mutation { user(input: {firstname: \"Restricted\"}) { username firstname } }";

    @Test
    @DisplayName("Старый токен проходит мутацию после удаления write в базе")
    void oldTokenStillUpdatesProfileAfterWriteIsRemoved(@User TestUser user) {
        String token = login(user);
        new AuthorityGrant(user.username(), Authority.WRITE).delete();

        GqlResponse mutation = new GraphQlClient().execute(token, PROFILE_MUTATION);
        assertThat(mutation.status()).isEqualTo(200);
        assertThat(mutation.classification()).isEmpty();
        assertThat(mutation.data().path("user").path("firstname").asString()).isEqualTo("Restricted");
    }

    @Test
    @DisplayName("Новый login после удаления write получает FORBIDDEN на мутацию")
    void newLoginIsForbiddenAfterWriteIsRemoved(@User TestUser user) {
        new AuthorityGrant(user.username(), Authority.WRITE).delete();

        GqlResponse mutation = new GraphQlClient().execute(login(user), PROFILE_MUTATION);
        assertThat(mutation.status()).isEqualTo(200);
        assertThat(mutation.classification()).contains("FORBIDDEN");
        assertThat(mutation.data().isNull()).isTrue();
    }

    private static String login(TestUser user) {
        return new OAuthClient().login(user.username(), user.password()).accessToken();
    }
}
