package com.greensqa.automation.hooks;

import com.greensqa.automation.config.AutomationConfig;
import com.greensqa.common.config.DatabaseConfig;
import com.greensqa.common.config.Market;
import com.greensqa.common.model.Entity;
import com.greensqa.common.repository.EntityRepositoryImpl;
import com.greensqa.common.repository.IEntityRepository;
import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.Scenario;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DataLifecycleHooks {

    private static final Logger log = LoggerFactory.getLogger(DataLifecycleHooks.class);

    private static final IEntityRepository REPO = new EntityRepositoryImpl();

    @BeforeAll
    public static void beforeAll() {
        if (AutomationConfig.shouldRunGenerator()) {
            runDataGenerator();
        } else {
            log.info("RUN_DATA_GENERATOR=false → no se ejecuta el generador");
        }
        long available = REPO.countPersons();
        log.info("Personas disponibles en BD: {}", available);
        if (available == 0) {
            throw new IllegalStateException("Precondición no cumplida: no hay personas en la BD. "
                    + "Ejecuta el data-generator o ajusta RUN_DATA_GENERATOR=true.");
        }
    }

    @Before
    public void before(Scenario scenario) {
        boolean requiereMultidestino = scenario.getSourceTagNames().contains("@multidestino");
        java.util.List<String> paises = requiereMultidestino ? Market.multiCityCountryNames() : Market.countryNames();
        Entity person = REPO.findRandomPersonInPaises(paises)
                .orElseThrow(() -> new IllegalStateException("No hay personas en la BD para "
                        + (requiereMultidestino ? "un mercado con Multidestino (CO/PE/EC)" : "un mercado LATAM")
                        + ". Genera datos con el data-generator (el enum Market define los países válidos)."));
        Market origin = Market.fromCountryName(person.getPaisResidencia())
                .orElseThrow(() -> new IllegalStateException(
                        "El país '" + person.getPaisResidencia() + "' no es un mercado LATAM."));
        Market destination = Market.internationalDestinationFor(origin);
        SearchContext.set(person, origin, destination);
        log.info(
                "Escenario '{}' → persona doc={} país={} | mercado origen {} ({}), destino internacional {} ({})",
                scenario.getName(),
                person.getDocumento(),
                person.getPaisResidencia(),
                origin,
                origin.urlPath(),
                destination,
                destination.urlPath());
    }

    @After
    public void after(Scenario scenario) {
        SearchContext.clear();
    }

    @AfterAll
    public static void afterAll() {
        DatabaseConfig.close();
    }

    private static void runDataGenerator() {
        log.info("RUN_DATA_GENERATOR=true → ejecutando data-generator como proceso previo");
        Path projectRoot = locateProjectRoot();
        String mvnCmd = System.getProperty("os.name").toLowerCase().contains("win") ? "mvn.cmd" : "mvn";
        List<String> command = new ArrayList<>();
        command.add(mvnCmd);
        command.add("-B");
        command.add("-pl");
        command.add("data-generator");
        command.add("exec:java");

        int exit;
        try {
            log.info("Ejecutando: {} (cwd={})", String.join(" ", command), projectRoot);
            Process p = new ProcessBuilder(command)
                    .directory(projectRoot.toFile())
                    .redirectErrorStream(true)
                    .inheritIO()
                    .start();
            exit = p.waitFor();
        } catch (IOException ioe) {
            throw new IllegalStateException(
                    "No se pudo lanzar el data-generator. Causa probable: 'mvn' no está en el PATH o "
                            + "el directorio raíz no se pudo resolver (cwd="
                            + projectRoot + "). "
                            + "Alternativa: ejecutar manualmente `mvn -pl data-generator exec:java` "
                            + "antes de la suite y poner RUN_DATA_GENERATOR=false.",
                    ioe);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("data-generator interrumpido", ie);
        }

        if (exit != 0) {
            throw new IllegalStateException(
                    "data-generator terminó con exit=" + exit + ". Revisa el log del proceso hijo arriba. "
                            + "Si quieres saltar la generación automática, pon RUN_DATA_GENERATOR=false.");
        }
    }

    private static Path locateProjectRoot() {
        String mvnRoot = System.getProperty("maven.multiModuleProjectDirectory");
        if (mvnRoot != null && !mvnRoot.isBlank()) {
            return Paths.get(mvnRoot);
        }
        Path cursor = Paths.get("").toAbsolutePath();
        while (cursor != null && !Files.exists(cursor.resolve("common"))) {
            cursor = cursor.getParent();
        }
        return cursor != null ? cursor : Paths.get("").toAbsolutePath();
    }
}
