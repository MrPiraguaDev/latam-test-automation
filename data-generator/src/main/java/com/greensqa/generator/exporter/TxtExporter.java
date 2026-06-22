package com.greensqa.generator.exporter;

import com.greensqa.common.model.Company;
import com.greensqa.common.model.Entity;
import com.greensqa.common.model.Person;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TxtExporter implements IExporter {

    private static final Logger log = LoggerFactory.getLogger(TxtExporter.class);

    private static final Path OUTPUT_DIR = Paths.get("output");
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private static final String HEADER = "tipo,nombre,apellido,edad,fecha_nacimiento,documento,genero,email,telefono,"
            + "ciudad_residencia,pais_residencia,idioma,created_at";

    @Override
    public Path export(List<Entity> entities) {
        try {
            Files.createDirectories(OUTPUT_DIR);
            String file = "data_" + LocalDateTime.now().format(STAMP) + ".txt";
            Path target = OUTPUT_DIR.resolve(file);
            List<String> lines = new ArrayList<>(entities.size() + 1);
            lines.add(HEADER);
            for (Entity e : entities) {
                lines.add(toCsvLine(e));
            }
            Files.write(target, lines, StandardCharsets.UTF_8);
            log.info("Archivo exportado: {} ({} registros)", target.toAbsolutePath(), entities.size());
            return target;
        } catch (IOException io) {
            throw new RuntimeException("No se pudo exportar a archivo de texto", io);
        }
    }

    private String toCsvLine(Entity e) {
        String type = (e instanceof Person) ? "PERSON" : (e instanceof Company) ? "COMPANY" : "UNKNOWN";
        return String.join(
                ",",
                type,
                csv(e.getNombre()),
                csv(e.getApellido()),
                csv(e.getEdad() == null ? null : String.valueOf(e.getEdad())),
                csv(
                        e.getFechaNacimiento() == null
                                ? null
                                : e.getFechaNacimiento().toString()),
                csv(e.getDocumento()),
                csv(e.getGenero() == null ? null : e.getGenero().name()),
                csv(e.getEmail()),
                csv(e.getTelefono()),
                csv(e.getCiudadResidencia()),
                csv(e.getPaisResidencia()),
                csv(e.getIdioma()),
                csv(e.getCreatedAt() == null ? null : e.getCreatedAt().toString()));
    }

    private static String csv(String v) {
        if (v == null) return "";
        if (v.contains(",") || v.contains("\"") || v.contains("\n")) {
            return "\"" + v.replace("\"", "\"\"") + "\"";
        }
        return v;
    }
}
