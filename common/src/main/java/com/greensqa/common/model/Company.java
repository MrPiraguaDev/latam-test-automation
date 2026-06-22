package com.greensqa.common.model;

import com.greensqa.common.model.strategy.CompanyDocumentStrategy;
import com.greensqa.common.model.strategy.IDocumentStrategy;
import jakarta.persistence.DiscriminatorValue;

@jakarta.persistence.Entity
@DiscriminatorValue("COMPANY")
public class Company extends Entity {

    private static final IDocumentStrategy DOCUMENT = new CompanyDocumentStrategy();

    @Override
    public String generateDocument() {
        return DOCUMENT.generate();
    }

    @Override
    public String getLastName() {
        return "";
    }
}
