package com.greensqa.generator;

import com.greensqa.common.config.DatabaseConfig;
import com.greensqa.common.config.EnvConfig;
import com.greensqa.common.repository.EntityRepositoryImpl;
import com.greensqa.common.repository.IEntityRepository;
import com.greensqa.generator.exporter.IExporter;
import com.greensqa.generator.exporter.TxtExporter;
import com.greensqa.generator.generator.DataFactoryProvider;
import com.greensqa.generator.service.DataGeneratorServiceImpl;
import com.greensqa.generator.service.EmailServiceImpl;
import com.greensqa.generator.service.IDataGeneratorService;
import com.greensqa.generator.service.IEmailService;
import com.greensqa.generator.service.IValidationService;
import com.greensqa.generator.service.ValidationServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        EnvConfig env = EnvConfig.get();
        IEntityRepository repo = new EntityRepositoryImpl();
        IValidationService validator = new ValidationServiceImpl(repo);
        DataFactoryProvider provider = new DataFactoryProvider();
        IExporter exporter = new TxtExporter();
        IEmailService email = new EmailServiceImpl(env);

        IDataGeneratorService svc = new DataGeneratorServiceImpl(provider, validator, repo, exporter, email, env);

        try {
            svc.run();
        } catch (Exception e) {
            log.error("Falla en la generación de datos: {}", e.getMessage(), e);
            System.exit(1);
        } finally {
            DatabaseConfig.close();
        }
    }
}
