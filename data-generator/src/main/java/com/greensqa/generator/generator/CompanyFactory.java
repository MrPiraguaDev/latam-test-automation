package com.greensqa.generator.generator;

import com.greensqa.common.model.Company;
import com.greensqa.common.model.Entity;
import com.greensqa.common.model.enums.Genero;
import java.util.Locale;
import net.datafaker.Faker;

public class CompanyFactory implements IDataFactory {

    private static final ThreadLocal<Faker> FAKER = ThreadLocal.withInitial(() -> new Faker(new Locale("es")));

    @Override
    public Entity create() {
        Faker faker = FAKER.get();
        Company c = new Company();
        c.setNombre(faker.company().name());
        c.setApellido("");
        BirthDates.apply(c);
        c.setEmail(faker.internet().emailAddress());
        c.setTelefono(faker.phoneNumber().cellPhone().replaceAll("\\D", ""));
        c.setGenero(Genero.NO_APLICA);
        Residences.apply(c);
        c.setDocumento(c.generateDocument());
        return c;
    }
}
