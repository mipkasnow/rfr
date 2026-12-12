package io.student.rangiffler.data.db;

import org.springframework.jdbc.core.simple.JdbcClient;

public final class Country implements Row {
    private final String code;
    private final String name;
    private final JdbcClient api = Jdbc.client(Databases.API);

    public Country(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String code() {
        return code;
    }

    public String name() {
        return name;
    }

    public static long count() {
        return Jdbc.client(Databases.API).sql(Jdbc.sql("api/count-country.sql")).query(Long.class).single();
    }

    @Override
    public void create() {
        Jdbc.requireOneRow(api.sql(Jdbc.sql("api/create-country.sql"))
                .param("code", code)
                .param("name", name)
                .update(), "country " + code);
    }

    @Override
    public void delete() {
        if (exists()) {
            api.sql(Jdbc.sql("api/delete-country.sql")).param("code", code).update();
        }
    }

    @Override
    public boolean exists() {
        return api.sql(Jdbc.sql("api/count-country-by-code.sql"))
                .param("code", code)
                .query(Long.class)
                .single() > 0;
    }
}
