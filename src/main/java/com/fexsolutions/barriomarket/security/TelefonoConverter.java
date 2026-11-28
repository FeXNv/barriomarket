package com.fexsolutions.barriomarket.security;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.springframework.stereotype.Component;

@Converter
@Component
public class TelefonoConverter implements AttributeConverter<String, String> {

    private final TelefonoCrypto crypto;

    public TelefonoConverter(TelefonoCrypto crypto) {
        this.crypto = crypto;
    }

    @Override
    public String convertToDatabaseColumn(String atributo) {
        return atributo == null ? null : crypto.cifrar(atributo);
    }

    @Override
    public String convertToEntityAttribute(String dato) {
        return dato == null ? null : crypto.descifrar(dato);
    }
}