package io.student.rangiffler.domain;

public enum Authority {
    READ("read"),
    WRITE("write");

    private final String value;

    Authority(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return value;
    }
}
