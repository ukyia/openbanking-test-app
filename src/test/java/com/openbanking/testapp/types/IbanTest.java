package com.openbanking.testapp.types;

import com.openbanking.testapp.types.Iban;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class IbanTest {
    @Test void masks() {
        Iban i = Iban.of("UA1234567890123456789012345");
        assertThat(i.toString()).doesNotContain("1234567890");
        assertThat(i.toString()).startsWith("UA").endsWith("2345");
    }
    @Test void validates() {
        assertThatThrownBy(() -> Iban.of("bad")).isInstanceOf(IllegalArgumentException.class);
        assertThatNoException().isThrownBy(() -> Iban.of("UA1234567890123456789012345"));
    }
}
