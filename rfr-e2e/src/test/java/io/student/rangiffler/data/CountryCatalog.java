package io.student.rangiffler.data;

import io.student.rangiffler.data.db.Country;

public final class CountryCatalog {
    private CountryCatalog() {
    }

    public static int size() {
        return (int) Country.count();
    }
}
