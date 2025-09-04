package com.openbanking.testapp.types;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;
import java.util.regex.Pattern;

public final class Iban {
    private static final java.util.regex.Pattern IBAN_RE = Pattern.compile("^[A-Z0-9]{15,34}$");
    private String raw;

    public Iban() {
    }

    private Iban(String raw) {
        this.raw = raw;
    }

    @JsonCreator
    public static Iban of(String raw) {
        if (raw == null || !IBAN_RE.matcher(raw).matches()) {
            throw new IllegalArgumentException("Invalid IBAN");
        }
        return new Iban(raw);
    }

    @JsonValue
    public String raw() {
        return raw;
    }

    private String masked() {
        if (raw == null || raw.length() < 6) return "***";
        return raw.substring(0, 2) + "***" + raw.substring(raw.length() - 4);
    }

    @Override
    public String toString() {
        return masked();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Iban i)) return false;
        return java.util.Objects.equals(raw, i.raw);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(raw);
    }
}
