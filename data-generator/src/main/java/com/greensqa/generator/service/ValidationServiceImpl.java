package com.greensqa.generator.service;

import com.greensqa.common.config.Market;
import com.greensqa.common.model.Company;
import com.greensqa.common.model.Entity;
import com.greensqa.common.model.Person;
import com.greensqa.common.repository.IEntityRepository;
import java.util.Optional;

public class ValidationServiceImpl implements IValidationService {

    private final IEntityRepository repo;

    public ValidationServiceImpl(IEntityRepository repo) {
        this.repo = repo;
    }

    @Override
    public ValidationResult validate(Entity e) {
        if (e.getNombre() == null || e.getNombre().isBlank()) {
            return ValidationResult.fail("nombre vacío");
        }
        if (e.getEdad() == null || e.getEdad() <= 10 || e.getEdad() >= 80) {
            return ValidationResult.fail("edad fuera de rango 11 <-> 79: " + e.getEdad());
        }
        if (e.getDocumento() == null || e.getDocumento().isBlank()) {
            return ValidationResult.fail("documento vacío");
        }
        if (e.getCiudadResidencia() == null || e.getCiudadResidencia().isBlank()) {
            return ValidationResult.fail("ciudad de residencia vacía");
        }
        if (e.getPaisResidencia() == null || e.getPaisResidencia().isBlank()) {
            return ValidationResult.fail("país de residencia vacío");
        }
        if (e.getIdioma() == null || e.getIdioma().isBlank()) {
            return ValidationResult.fail("idioma vacío");
        }
        // El idioma debe coincidir con el idioma oficial del mercado del país.
        Optional<Market> market = Market.fromCountryName(e.getPaisResidencia());
        if (market.isPresent() && !market.get().language().equalsIgnoreCase(e.getIdioma())) {
            return ValidationResult.fail("idioma '" + e.getIdioma() + "' no corresponde al mercado de '"
                    + e.getPaisResidencia() + "' (esperado '" + market.get().language() + "')");
        }
        if (e instanceof Person) {
            if (e.getApellido() == null || e.getApellido().isBlank()) {
                return ValidationResult.fail("Person sin apellido");
            }
            ValidationResult docRule = validatePersonDocument(e);
            if (!docRule.valid()) return docRule;
        }
        if (e instanceof Company) {
            if (e.getApellido() != null && !e.getApellido().isEmpty()) {
                return ValidationResult.fail("Company con apellido no vacío");
            }
            if (!e.getDocumento().startsWith("9")) {
                return ValidationResult.fail("Company doc no inicia con '9'");
            }
        }
        IEntityRepository.DuplicateCheck dup =
                repo.checkDuplicates(e.getDocumento(), e.getNombre(), e.getApellido() == null ? "" : e.getApellido());
        if (dup.documentExists()) {
            return ValidationResult.fail("documento duplicado: " + e.getDocumento());
        }
        if (dup.fullNameExists()) {
            return ValidationResult.fail("nombre+apellido duplicado");
        }
        return ValidationResult.ok();
    }

    private ValidationResult validatePersonDocument(Entity e) {
        String doc = e.getDocumento();
        if (e.getEdad() < 18) {
            try {
                long n = Long.parseLong(doc);
                if (n < 11_000_000L) {
                    return ValidationResult.fail("documento de menor debe ser >= 11000000");
                }
            } catch (NumberFormatException nfe) {
                return ValidationResult.fail("documento de menor no es numérico");
            }
        } else {
            int len = doc.length();
            if (len <= 8 || len >= 12) {
                return ValidationResult.fail("longitud de documento adulto debe ser 9..11 (fue " + len + ")");
            }
        }
        return ValidationResult.ok();
    }
}
