package com.openbanking.testapp.types;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class IbanConverter implements AttributeConverter<Iban, String> {
    @Override
    public String convertToDatabaseColumn(Iban attribute) {
        return attribute == null ? null : attribute.raw();
    }

    @Override
    public Iban convertToEntityAttribute(String dbData) {
        return dbData == null ? null : Iban.of(dbData);
    }
}
