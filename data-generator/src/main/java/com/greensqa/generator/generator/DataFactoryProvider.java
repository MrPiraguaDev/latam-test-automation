package com.greensqa.generator.generator;

public class DataFactoryProvider {

    public enum Type {
        PERSON,
        COMPANY
    }

    private final IDataFactory personFactory = new PersonFactory();
    private final IDataFactory companyFactory = new CompanyFactory();

    public IDataFactory factoryFor(Type type) {
        return switch (type) {
            case PERSON -> personFactory;
            case COMPANY -> companyFactory;
        };
    }
}
