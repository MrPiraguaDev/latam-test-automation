package com.greensqa.common.repository;

import com.greensqa.common.model.Entity;
import java.util.Collection;
import java.util.Optional;

public interface IEntityRepository {

    record DuplicateCheck(boolean documentExists, boolean fullNameExists) {}

    void save(Entity entity);

    /**
     * Verifica unicidad de documento y nombre+apellido en un solo viaje a la BD
     */
    DuplicateCheck checkDuplicates(String documento, String nombre, String apellido);

    /** Número de personas disponibles (datos reutilizables, sin ciclo de estado). */
    long countPersons();

    /**
     * Devuelve una persona al azar. Los datos son reutilizables entre escenarios
     * (la unicidad solo aplica a nombre+apellido en generación), por eso no hay
     * reserva ni consumo: cada escenario simplemente toma una persona cualquiera.
     */
    Optional<Entity> findRandomPerson();

    /**
     * Persona al azar cuyo paisResidencia esté en paises. Lo usa la automatización
     * para tomar solo personas de países que son mercado LATAM
     * (con URL localizada e IATAs), ignorando datos antiguos de otros países en dado caso de que hayan.
     */
    Optional<Entity> findRandomPersonInPaises(Collection<String> paises);
}
