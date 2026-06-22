package com.greensqa.common.repository;

import com.greensqa.common.config.DatabaseConfig;
import com.greensqa.common.model.Entity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

public class EntityRepositoryImpl implements IEntityRepository {

    @Override
    public void save(Entity entity) {
        runInTx(em -> em.persist(entity));
    }

    @Override
    public DuplicateCheck checkDuplicates(String documento, String nombre, String apellido) {
        EntityManager em = DatabaseConfig.emf().createEntityManager();
        try {
            boolean doc = countByDocument(em, documento) > 0;
            boolean name = countByFullName(em, nombre, apellido) > 0;
            return new DuplicateCheck(doc, name);
        } finally {
            em.close();
        }
    }

    private long countByDocument(EntityManager em, String document) {
        return em.createQuery("SELECT COUNT(e) FROM Entity e WHERE e.documento = :doc", Long.class)
                .setParameter("doc", document)
                .getSingleResult();
    }

    private long countByFullName(EntityManager em, String nombre, String apellido) {
        return em.createQuery(
                        "SELECT COUNT(e) FROM Entity e WHERE e.nombre = :n AND COALESCE(e.apellido,'') = :a",
                        Long.class)
                .setParameter("n", nombre)
                .setParameter("a", apellido == null ? "" : apellido)
                .getSingleResult();
    }

    @Override
    public long countPersons() {
        EntityManager em = DatabaseConfig.emf().createEntityManager();
        try {
            return em.createQuery("SELECT COUNT(e) FROM Person e", Long.class).getSingleResult();
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Entity> findRandomPerson() {
        EntityManager em = DatabaseConfig.emf().createEntityManager();
        try {
            @SuppressWarnings("unchecked")
            List<Number> ids = em.createNativeQuery(
                            "SELECT id FROM entities WHERE dtype = 'PERSON' ORDER BY RANDOM() LIMIT 1")
                    .getResultList();
            if (ids.isEmpty()) {
                return Optional.empty();
            }
            Entity person = em.find(Entity.class, ids.get(0).longValue());
            return Optional.ofNullable(person);
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Entity> findRandomPersonInPaises(Collection<String> paises) {
        if (paises == null || paises.isEmpty()) {
            return Optional.empty();
        }
        EntityManager em = DatabaseConfig.emf().createEntityManager();
        try {
            List<Long> ids = em.createQuery("SELECT e.id FROM Person e WHERE e.paisResidencia IN :paises", Long.class)
                    .setParameter("paises", paises)
                    .getResultList();
            if (ids.isEmpty()) {
                return Optional.empty();
            }
            Long chosen = ids.get(ThreadLocalRandom.current().nextInt(ids.size()));
            return Optional.ofNullable(em.find(Entity.class, chosen));
        } finally {
            em.close();
        }
    }

    private void runInTx(TxOp op) {
        EntityManager em = DatabaseConfig.emf().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            op.run(em);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @FunctionalInterface
    private interface TxOp {
        void run(EntityManager em);
    }
}
