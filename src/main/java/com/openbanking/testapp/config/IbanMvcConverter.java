package com.openbanking.testapp.config;

import com.openbanking.testapp.types.Iban;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class IbanMvcConverter implements Converter<String, Iban> {
    @Override
    public Iban convert(String source) {
        return Iban.of(source);
    }
}
