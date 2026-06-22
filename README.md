# GreenSQA — Prueba técnica Latam

Monorepo Maven multi-módulo en Java 17 con dos entregables:

- **Parte 1 — `data-generator`**: genera datos ficticios (personas y empresas) bajo reglas de negocio, los persiste en PostgreSQL y exporta un `.txt`. Bonus: envío por correo y ejecución en paralelo.
- **Parte 2 — `automation`**: framework Serenity Screenplay + Cucumber + JUnit 5 que valida la búsqueda de vuelos en `latamairlines.com` para tres tipos de viaje (solo ida, ida y vuelta, multidestino) y las tres cabinas. Cada escenario toma una persona generada en la Parte 1 como input.

Ambos comparten el módulo `common` (modelo + repositorio JPA).

---

## Estructura

```
latam-test-automation/
├── pom.xml              ← POM padre (BOMs, versiones)
├── .env.example         ← plantilla de variables
├── common/              ← Entity (abstracta) + Person, Company, Repository JPA
├── data-generator/      ← Parte 1
└── automation/          ← Parte 2 (Serenity Screenplay + Cucumber)
```

---

## Stack

| Capa            | Tecnología                                |
|-----------------|-------------------------------------------|
| Lenguaje        | Java 17                                   |
| Build           | Maven 3.9+ multi-módulo                   |
| Persistencia    | JPA + Hibernate 6 (SINGLE_TABLE)          |
| Base de datos   | PostgreSQL (recomendado Railway)          |
| Generación      | Datafaker                                 |
| Correo          | Jakarta Mail                              |
| Automatización  | Serenity 5.3.7 (Screenplay) + Cucumber 7  |
| Runner          | JUnit 5 + cucumber-junit-platform-engine  |
| Driver          | WebDriverManager + Chrome                 |
| Logs            | SLF4J + Logback                           |

---

## Prerrequisitos

- JDK 17 o superior (probado con Temurin 21)
- Maven 3.9+
- PostgreSQL accesible (Railway, Docker local o instancia propia)
- Chrome instalado (para los tests UI)

---

## Configuración

1. Copiar `.env.example` a `.env` y completar variables:

   ```bash
   cp .env.example .env
   ```

2. Variables clave:

   | Variable               | Para qué sirve                                                  |
   |------------------------|------------------------------------------------------------------|
   | `DB_URL`               | JDBC URL de PostgreSQL (`jdbc:postgresql://host:5432/db`)        |
   | `DB_USER` / `DB_PASSWORD` | Credenciales de la BD                                         |
   | `N_PERSONS`            | Cuántas personas generar                                         |
   | `N_COMPANIES`          | Cuántas empresas generar                                         |
   | `PARALLEL_ENABLED`     | `true` para generar en paralelo                                  |
   | `PARALLEL_THREADS`     | Tamaño del pool si paralelo está activo                          |
   | `EMAIL_ENABLED`        | `true` para enviar el `.txt` por correo                          |
   | `EMAIL_*`              | Parámetros SMTP (Gmail/Outlook/etc.)                             |
   | `RUN_DATA_GENERATOR`   | Si `true`, la suite UI lanza el generator antes de correr        |
   | `FLIGHT_*`             | Fechas, origen y destino para los escenarios UI                  |

   > El esquema de la tabla `entities` se crea automáticamente (`hibernate.hbm2ddl.auto=update`) en la primera ejecución.

---

## Parte 1 — Generación de datos

### Reglas de negocio implementadas

- **Nombre**: aleatorio.
- **Apellido**: aleatorio para personas; vacío para empresas.
- **Combinación nombre+apellido**: única (validada contra BD e índice UNIQUE).
- **Edad**: 11–79.
- **Documento**:
  - Empresa → inicia con `9`.
  - Menor de edad → ≥ 11000000.
  - Adulto → entre 9 y 11 dígitos.
  - Único (validado contra BD e índice UNIQUE).
- **Idioma**: si el país ≠ Colombia, no puede ser Español.

### Pilares OOP

| Pilar             | Dónde                                                       |
|-------------------|-------------------------------------------------------------|
| Encapsulamiento   | `Entity` — campos privados con getters/setters              |
| Abstracción       | `Entity` — clase abstracta con `generateDocument()`         |
| Herencia          | `Person`, `Company` extienden `Entity`                      |
| Polimorfismo      | `generateDocument()` y `getLastName()` con impl distintas   |

### Patrones de diseño

| Patrón     | Ubicación                                                                    |
|------------|------------------------------------------------------------------------------|
| Factory    | `IDataFactory`, `PersonFactory`, `CompanyFactory`, `DataFactoryProvider`     |
| Repository | `IEntityRepository`, `EntityRepositoryImpl`                                  |
| Strategy   | `IDocumentStrategy` + `MinorPerson…`, `AdultPerson…`, `CompanyDocument…`     |
| Singleton  | `EnvConfig`, `DatabaseConfig`                                                |

### Principios SOLID

| Principio | Cómo se demuestra                                                              |
|-----------|--------------------------------------------------------------------------------|
| SRP       | Cada clase con una sola responsabilidad (validar, exportar, enviar, generar)   |
| OCP       | `IExporter` y `IDocumentStrategy` permiten agregar variantes sin tocar el core |
| LSP       | `Person` y `Company` son intercambiables como `Entity`                         |
| ISP       | Interfaces específicas (`IValidationService`, `IEmailService`, `IExporter`…)   |
| DIP       | Los servicios dependen de interfaces, las implementaciones se inyectan en `Main` |

### Ejecutar el generador

```bash
mvn -B install -DskipTests        # deja 'common' en .m2 (solo la primera vez)
mvn -pl data-generator exec:java  # ejecuta el generador (sin -am)
```

Salidas:

- Tabla `entities` en PostgreSQL con los registros nuevos.
- Archivo `output/data_yyyyMMdd_HHmmss.txt` (contenido CSV; extensión `.txt`) con los registros de **esta ejecución**.
- Si `EMAIL_ENABLED=true`, se envía el archivo por correo a `EMAIL_RECIPIENT`.

### Gestión de datos generados

Los datos son **reutilizables entre escenarios**: la unicidad solo se exige al generarlos (índices UNIQUE de `documento` y `(nombre, apellido)`), no al consumirlos. Por eso **no hay ciclo de estados ni reserva** — cada escenario toma una persona al azar de un país que sea mercado LATAM y la usa como input. El repositorio expone:

- `countPersons()` — número de personas disponibles.
- `findRandomPerson()` — una persona al azar.
- `findRandomPersonInPaises(paises)` — una persona al azar cuyo país de residencia esté en la lista (mercados LATAM).
- `checkDuplicates(doc, nombre, apellido)` — verificación de unicidad en generación.

### Ejecución en paralelo (bonus)

```env
PARALLEL_ENABLED=true
PARALLEL_THREADS=4
```

El servicio usa un `ExecutorService`. La unicidad se protege por:

1. Validación contra la BD antes de insertar.
2. Índices UNIQUE en `documento` y `(nombre, apellido)` — si dos hilos pasan la validación con datos iguales, el segundo `INSERT` falla y el reintento (hasta 3 por slot) genera otro candidato.

---

## Parte 2 — Automatización UI

### Casos de prueba

Tres `Esquema del escenario`, cada uno ejecutado para las tres cabinas (**Economy**, **Premium Economy**, **Premium Business**) → 9 escenarios:

1. **Solo ida** internacional (`@solo_ida`).
2. **Ida y vuelta** internacional (`@ida_vuelta`).
3. **Multidestino** nacional (`@multidestino`).

El origen, el destino y las fechas **no están quemados**: se derivan del país de la persona tomada de la BD (su mercado LATAM → URL localizada + códigos IATA).

**Alcance y muro anti-bot**: LATAM bloquea el contenido de la página de resultados para tráfico automatizado, por lo que la validación es sobre la **URL de resultados** (los códigos IATA viajan como parámetros `origin`/`destination` y el path identifica el tipo de viaje), no sobre el DOM de resultados ni una página de pago.

Archivo: [automation/src/test/resources/features/flight_search.feature](automation/src/test/resources/features/flight_search.feature)

### Lineamientos de arquitectura

- **Screenplay (no Page Object)**: los Actors ejecutan Tasks que componen Interactions sobre Targets.
- **Tareas atómicas** por paso del feature (`OpenLatamHome`, `EnterOrigin`, `SelectCabin`, …) — testeables y reutilizables.
- **Locators centralizados** en `LatamFlightSearchPage` — único punto de cambio si el DOM de LATAM cambia.
- **Hooks** (`DataLifecycleHooks`):
  - `@BeforeAll`: lanza el `data-generator` como proceso aparte si `RUN_DATA_GENERATOR=true`, y verifica la precondición (`countPersons() > 0`).
  - `@Before`: toma una persona al azar de un país que sea mercado LATAM (`findRandomPersonInPaises`) y deriva origen/destino en un `SearchContext` thread-local. Sin reserva ni estados: los datos son reutilizables.
  - `@After`: limpia el `SearchContext` del hilo.
  - `@AfterAll`: cierra el `EntityManagerFactory`.
- **Sin acoplamiento de módulos**: `automation` no depende de `data-generator` vía Maven; lo invoca via `ProcessBuilder`.

### Ejecutar la suite UI

La suite necesita personas en la BD. Hay dos formas, según quién las genera:

**Opción A — Generación automática (end-to-end en un solo flujo).** Con `RUN_DATA_GENERATOR=true` en el `.env`, el hook `@BeforeAll` lanza el `data-generator` antes de los escenarios:

```bash
mvn -B install -DskipTests        # 1) deja common + data-generator instalados en .m2
mvn -pl automation -am verify     # 2) el hook genera los datos y luego corre la suite
```

El paso 1 usa `-DskipTests` a propósito: solo **prepara los artefactos** (no ejecuta la suite). Es necesario porque el hook invoca el generador como proceso aparte (`mvn -pl data-generator exec:java`) y así encuentra `common` en `.m2`. Además, sin `-DskipTests` un `mvn install` arrancaría la suite UI completa, ya que `verify` ocurre **antes** que `install` en el ciclo de Maven.

> Nota: el generador se invoca **sin `-am`**. Con `-am` el reactor incluiría el POM raíz y `exec:java` se ejecutaría primero ahí, donde no está el `mainClass`, fallando con *"mainClass missing"*. Por eso el paso 1 (`install`) es el que deja `common` disponible.

**Opción B — Datos ya existentes (sin regenerar).** Si ya hay personas en la BD (o las generaste a mano), pon `RUN_DATA_GENERATOR=false` y corre solo la suite:

```bash
mvn -pl automation -am verify
```

> Requisitos: BD configurada en el `.env` (`DB_URL`, `DB_USER`, `DB_PASSWORD`) y Chrome instalado. La cantidad de datos a generar se controla con `N_PERSONS` / `N_COMPANIES`.

Reporte agregado de Serenity:

```
automation/target/site/serenity/index.html
```

### Nota sobre selectores reales

Los selectores en [LatamFlightSearchPage.java](automation/src/test/java/com/greensqa/automation/screenplay/ui/LatamFlightSearchPage.java) parten de los `data-testid` y patrones públicos del sitio. LATAM cambia su DOM frecuentemente; ante un fallo, ese archivo es el único lugar donde tocar para actualizar locators.

---

## Convenciones

- `output/` y `.env` están en `.gitignore`; solo `.env.example` va al repo.
- Las credenciales nunca van hardcodeadas.
- Los reintentos por duplicado tienen un máximo de **3 por slot**; si los 3 fallan se descarta el slot y se reporta en el log.
- El `.txt` exportado contiene **solo los registros insertados en esa ejecución**, no el histórico de la BD.

---

## Comandos rápidos

```bash
# Compilar e instalar artefactos en .m2 (sin ejecutar la suite)
mvn -B install -DskipTests

# Generar datos manualmente (requiere 'common' en .m2: corre antes el install de arriba)
mvn -pl data-generator exec:java

# Correr la suite UI (con RUN_DATA_GENERATOR=true el hook genera los datos antes)
mvn -pl automation -am verify

# Ver el reporte
start automation/target/site/serenity/index.html   # Windows
xdg-open automation/target/site/serenity/index.html # Linux
open automation/target/site/serenity/index.html     # macOS
```
