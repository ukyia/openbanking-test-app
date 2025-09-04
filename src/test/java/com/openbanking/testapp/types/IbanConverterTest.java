package com.openbanking.testapp.types;

import com.openbanking.testapp.types.Iban;
import com.openbanking.testapp.types.IbanConverter;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class IbanConverterTest {
    @Test void roundtrip() {
        IbanConverter c = new IbanConverter();
        Iban i = Iban.of("UA1234567890123456789012345");
        String db = c.convertToDatabaseColumn(i);
        assertThat(db).isEqualTo(i.raw());
        Iban back = c.convertToEntityAttribute(db);
        assertThat(back).isEqualTo(i);
    }
}
