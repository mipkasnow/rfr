package io.student.rangiffler.test.auth;

import static org.assertj.core.api.Assertions.assertThat;

import io.student.rangiffler.auth.TokenClaims;
import io.student.rangiffler.auth.Tokens;
import io.student.rangiffler.auth.client.OAuthClient;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.jupiter.annotation.UiTest;
import io.student.rangiffler.jupiter.annotation.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;

@UiTest
@DisplayName("Claims токенов rfr-auth")
class TokenClaimsTest {
    @Test
    @DisplayName("Access token выдан пользователю: sub — его username, aud — rangiffler-api")
    void accessTokenIssuedToUser(@User TestUser user) {
        TokenClaims claims = accessClaims(user);
        assertThat(claims.subject()).isEqualTo(user.username());
        assertThat(claims.audience()).containsExactly("rangiffler-api");
    }

    @Test
    @DisplayName("В access token права пользователя по умолчанию: read и write")
    void accessTokenHasDefaultAuthorities(@User TestUser user) {
        assertThat(accessClaims(user).authorities()).containsExactly("read", "write");
    }

    @Test
    @DisplayName("Access token живёт 30 минут, как настроено в rfr-auth")
    void accessTokenLivesThirtyMinutes(@User TestUser user) {
        assertThat(accessClaims(user).lifetime()).isEqualTo(Duration.ofMinutes(30));
    }

    @Test
    @DisplayName("id_token выдан фронту: aud — client, claim authorities нет")
    void idTokenIssuedToFrontWithoutAuthorities(@User TestUser user) {
        TokenClaims claims = new TokenClaims(login(user).idToken());
        assertThat(claims.audience()).containsExactly("client");
        assertThat(claims.authorities()).isEmpty();
    }

    private static TokenClaims accessClaims(TestUser user) {
        return new TokenClaims(login(user).accessToken());
    }

    private static Tokens login(TestUser user) {
        return new OAuthClient().login(user.username(), user.password());
    }
}
