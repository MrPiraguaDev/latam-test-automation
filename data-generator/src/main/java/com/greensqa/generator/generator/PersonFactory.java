package com.greensqa.generator.generator;

import com.greensqa.common.model.Entity;
import com.greensqa.common.model.Person;
import com.greensqa.common.model.enums.Genero;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import net.datafaker.Faker;

public class PersonFactory implements IDataFactory {

    private static final ThreadLocal<Faker> FAKER = ThreadLocal.withInitial(() -> new Faker(new Locale("es")));

    private static final Genero[] GENEROS_PERSONA = {Genero.MASCULINO, Genero.FEMENINO};

    @Override
    public Entity create() {
        Faker faker = FAKER.get();
        Person p = new Person();
        p.setNombre(faker.name().firstName());
        p.setApellido(faker.name().lastName());
        BirthDates.apply(p);
        p.setGenero(GENEROS_PERSONA[ThreadLocalRandom.current().nextInt(GENEROS_PERSONA.length)]);
        p.setEmail(faker.internet().emailAddress());
        p.setTelefono(faker.phoneNumber().cellPhone().replaceAll("\\D", ""));
        Residences.apply(p);
        p.setDocumento(p.generateDocument());
        return p;
    }
}
