package com.codemyth.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Converts Java Boolean to String ("1"/"0") for database (Oracle CHAR/VARCHAR2).
 */
@Converter(autoApply = false) // Change to true if you want this to apply globally
public class BooleanToStringConverter implements AttributeConverter<Boolean, String> {

    @Override
    public String convertToDatabaseColumn(Boolean attribute) {
        return (attribute != null && attribute) ? "1" : "0";
    }

    @Override
    public Boolean convertToEntityAttribute(String dbData) {
        return dbData != null && dbData.equals("1");
    }
}
