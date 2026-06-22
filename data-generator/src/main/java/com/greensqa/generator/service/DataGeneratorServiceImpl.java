package com.greensqa.generator.service;

import com.greensqa.common.config.EnvConfig;
import com.greensqa.common.model.Company;
import com.greensqa.common.model.Entity;
import com.greensqa.common.model.Person;
import com.greensqa.common.repository.IEntityRepository;
import com.greensqa.generator.exporter.IExporter;
import com.greensqa.generator.generator.DataFactoryProvider;
import com.greensqa.generator.generator.DataFactoryProvider.Type;
import com.greensqa.generator.generator.IDataFactory;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DataGeneratorServiceImpl implements IDataGeneratorService {

    private static final Logger log = LoggerFactory.getLogger(DataGeneratorServiceImpl.class);

    private static final int MAX_RETRIES_PER_SLOT = 3;

    private final DataFactoryProvider provider;
    private final IValidationService validator;
    private final IEntityRepository repo;
    private final IExporter exporter;
    private final IEmailService email;
    private final EnvConfig env;

    public DataGeneratorServiceImpl(
            DataFactoryProvider provider,
            IValidationService validator,
            IEntityRepository repo,
            IExporter exporter,
            IEmailService email,
            EnvConfig env) {
        this.provider = provider;
        this.validator = validator;
        this.repo = repo;
        this.exporter = exporter;
        this.email = email;
        this.env = env;
    }

    @Override
    public void run() {
        int nPersons = env.getNPersons();
        int nCompanies = env.getNCompanies();
        int requested = nPersons + nCompanies;
        log.info("Solicitud: {} personas + {} empresas (total {})", nPersons, nCompanies, requested);

        List<Entity> generated = new CopyOnWriteArrayList<>();

        if (env.isParallelEnabled()) {
            runParallel(Type.PERSON, nPersons, generated);
            runParallel(Type.COMPANY, nCompanies, generated);
        } else {
            runSequential(Type.PERSON, nPersons, generated);
            runSequential(Type.COMPANY, nCompanies, generated);
        }

        Path file = exporter.export(generated);
        if (env.isEmailEnabled()) {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
            long personas = generated.stream().filter(Person.class::isInstance).count();
            long empresas = generated.stream().filter(Company.class::isInstance).count();
            email.sendWithAttachment(
                    file,
                    GenerationEmail.subject(timestamp),
                    GenerationEmail.body(
                            timestamp,
                            personas,
                            empresas,
                            generated.size(),
                            file.getFileName().toString()));
        }

        int discarded = requested - generated.size();
        log.info("Resultado: {} generados / {} solicitados ({} descartados)", generated.size(), requested, discarded);
    }

    private void runSequential(Type type, int n, List<Entity> sink) {
        IDataFactory factory = provider.factoryFor(type);
        for (int i = 0; i < n; i++) {
            attemptSlot(factory, sink, i, type);
        }
    }

    private void runParallel(Type type, int n, List<Entity> sink) {
        if (n <= 0) return;
        IDataFactory factory = provider.factoryFor(type);
        int threads = Math.min(env.getParallelThreads(), n);
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            List<Future<?>> futures = new ArrayList<>(n);
            for (int i = 0; i < n; i++) {
                final int slot = i;
                futures.add(pool.submit(() -> attemptSlot(factory, sink, slot, type)));
            }
            for (Future<?> f : futures) {
                try {
                    f.get();
                } catch (InterruptedException | ExecutionException ex) {
                    log.warn("Slot {} terminó con error: {}", type, ex.getMessage());
                }
            }
        } finally {
            pool.shutdown();
            try {
                if (!pool.awaitTermination(60, TimeUnit.SECONDS)) {
                    pool.shutdownNow();
                }
            } catch (InterruptedException ie) {
                pool.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }

    private void attemptSlot(IDataFactory factory, List<Entity> sink, int slot, Type type) {
        for (int attempt = 1; attempt <= MAX_RETRIES_PER_SLOT; attempt++) {
            Entity candidate = factory.create();
            IValidationService.ValidationResult vr = validator.validate(candidate);
            if (vr.valid()) {
                try {
                    repo.save(candidate);
                    sink.add(candidate);
                    return;
                } catch (RuntimeException race) {
                    log.warn("Slot {}/{} colisión al guardar (intento {}): {}", type, slot, attempt, race.getMessage());
                }
            } else {
                log.debug("Slot {}/{} intento {} inválido: {}", type, slot, attempt, vr.reason());
            }
        }
        log.warn("Slot {}/{} descartado tras {} intentos", type, slot, MAX_RETRIES_PER_SLOT);
    }
}
