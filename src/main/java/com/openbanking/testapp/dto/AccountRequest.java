package com.openbanking.testapp.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.openbanking.testapp.types.Iban;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AccountRequest(
        @NotNull
        Iban iban,
        @PositiveOrZero
        Integer offset,
        @Positive
        Integer limit
) {
    public int effectiveOffset() {
        return offset == null ? 0 : offset;
    }

    public int effectiveLimitCapped() {
        int l = (limit == null ? 10 : limit);
        return Math.min(l, 50);
    }
}
