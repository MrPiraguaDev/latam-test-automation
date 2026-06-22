package com.greensqa.common.model;

import com.greensqa.common.model.strategy.AdultPersonDocumentStrategy;
import com.greensqa.common.model.strategy.IDocumentStrategy;
import com.greensqa.common.model.strategy.MinorPersonDocumentStrategy;
import jakarta.persistence.DiscriminatorValue;

@jakarta.persistence.Entity
@DiscriminatorValue("PERSON")
public class Person extends Entity {

    private static final IDocumentStrategy MINOR = new MinorPersonDocumentStrategy();
    private static final IDocumentStrategy ADULT = new AdultPersonDocumentStrategy();

    @Override
    public String generateDocument() {
        Integer edad = getEdad();
        if (edad == null) {
            throw new IllegalStateException("edad debe estar definida antes de generar el documento");
        }
        return (edad < 18 ? MINOR : ADULT).generate();
    }

    @Override
    public String getLastName() {
        return getApellido() != null ? getApellido() : "";
    }
}
