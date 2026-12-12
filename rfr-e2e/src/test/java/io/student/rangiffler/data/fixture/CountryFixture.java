package io.student.rangiffler.data.fixture;

import io.student.rangiffler.data.TearDown;
import io.student.rangiffler.data.db.Country;

public final class CountryFixture implements AutoCloseable {
    private final Country country;

    public CountryFixture(String code, String name) {
        this.country = new Country(code, name);
    }

    public String name() {
        return country.name();
    }

    public void create() {
        country.create();
    }

    @Override
    public void close() {
        new TearDown().with(country::delete).run();
    }
}
