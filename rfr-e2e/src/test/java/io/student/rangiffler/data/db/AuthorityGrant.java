package io.student.rangiffler.data.db;

import io.student.rangiffler.domain.Authority;
import org.springframework.jdbc.core.simple.JdbcClient;

public final class AuthorityGrant implements Row {
    private final String username;
    private final Authority authority;
    private final JdbcClient auth = Jdbc.client(Databases.AUTH);

    public AuthorityGrant(String username, Authority authority) {
        this.username = username;
        this.authority = authority;
    }

    @Override
    public void create() {
        Jdbc.requireOneRow(statement("auth/create-authority.sql").update(),
                "authority " + authority + " of " + username);
    }

    @Override
    public void delete() {
        statement("auth/delete-authority.sql").update();
    }

    @Override
    public boolean exists() {
        return statement("auth/count-authority.sql").query(Long.class).single() > 0;
    }

    private JdbcClient.StatementSpec statement(String path) {
        return auth.sql(Jdbc.sql(path))
                .param("username", username)
                .param("authority", authority.toString());
    }
}
