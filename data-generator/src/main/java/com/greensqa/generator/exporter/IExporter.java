package com.greensqa.generator.exporter;

import com.greensqa.common.model.Entity;
import java.nio.file.Path;
import java.util.List;

public interface IExporter {
    Path export(List<Entity> entities);
}
