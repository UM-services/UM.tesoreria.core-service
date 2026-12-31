package um.tesoreria.core.architecture;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Guardrail de la política global de dependencias entre slices
 * (<code>~/.config/opencode/rules/cross-slice.md</code>):
 *
 * <ul>
 *   <li>{@code domain/} sólo importa {@code java.*}, Lombok y su propio slice.</li>
 *   <li>{@code application/} no importa otro slice, su propia infraestructura ni paquetes legacy.</li>
 *   <li>{@code infrastructure/} sólo puede importar otro slice a través de su puerto público
 *       ({@code domain.ports.in}); nunca entidades, modelos, repositorios ni servicios de otro slice.</li>
 *   <li>Los controllers de slices no importan entidades JPA ni modelos legacy.</li>
 *   <li>No se agregan anotaciones {@code @Query} nuevas.</li>
 * </ul>
 *
 * <p>La deuda previa queda fijada en las allowlists de
 * {@code src/test/resources/architecture/}. Son listas shrink-only: un archivo nuevo que
 * viole la regla rompe el test; cuando un archivo de la lista deja de violar, hay que
 * quitar su entrada (también rompe el test).</p>
 */
class CrossSliceArchitectureGuardTest {

    private static final Path CORE_ROOT = Path.of(System.getProperty("user.dir"), "src/main/java/um/tesoreria/core");
    private static final Path HEXAGONAL_ROOT = CORE_ROOT.resolve("hexagonal");
    private static final Path MAIN_JAVA_ROOT = Path.of(System.getProperty("user.dir"), "src/main/java");
    private static final Path BASELINE_DIR = Path.of(System.getProperty("user.dir"), "src/test/resources/architecture");
    private static final Pattern IMPORT_PATTERN = Pattern.compile("^import\\s+(?:static\\s+)?([\\w.]+);", Pattern.MULTILINE);
    private static final Set<String> LAYER_MARKERS = Set.of("domain", "application", "infrastructure", "legacy");

    @Test
    void noHayDependenciasCruzadasNiImportsLegacyNuevos() throws IOException {
        Set<String> current = crossSliceViolations();
        assertBaseline("cross-slice-baseline.txt", current,
                "Imports cruzados o legacy nuevos. Resolvé con un puerto en domain/ports/out y un "
                        + "adaptador que consuma el domain/ports/in del slice dueño, o con referencias por ID.");
    }

    @Test
    void todosLosArchivosHexagonalesPertenecenAUnaCapaReconocida() throws IOException {
        Set<String> invalidos = new LinkedHashSet<>();
        for (Path file : javaFiles(HEXAGONAL_ROOT)) {
            Path relative = HEXAGONAL_ROOT.relativize(file);
            if (layerOf(parts(relative)) == null) {
                invalidos.add(relative.toString().replace('\\', '/'));
            }
        }
        assertThat(invalidos)
                .withFailMessage("Archivos bajo hexagonal/ fuera de domain/application/infrastructure "
                                + "(revisar directorios con puntos o nombres no estándar como application.service): %s",
                        invalidos)
                .isEmpty();
    }

    @Test
    void controllersHexagonalesNoImportanEntidadesNiModelosLegacy() throws IOException {
        Set<String> current = controllerEntityViolations();
        assertBaseline("controller-entity-baseline.txt", current,
                "Controllers con imports de entidades JPA o modelos legacy. Exponé DTOs propios del slice.");
    }

    @Test
    void noSeAgreganAnotacionesQuery() throws IOException {
        Set<String> current = queryAnnotationFiles();
        assertBaseline("query-annotation-baseline.txt", current,
                "Archivos con @Query. Usá consultas derivadas o Criteria API en un *RepositoryCustomImpl.");
    }

    @Test
    void noSeUsanAnotacionesEntityGraph() throws IOException {
        Set<String> withEntityGraph = new LinkedHashSet<>();
        for (Path file : javaFiles(MAIN_JAVA_ROOT)) {
            try (var lines = Files.lines(file)) {
                boolean hasEntityGraph = lines.anyMatch(line -> line.trim().matches("^@(?:[\\w]+\\.)*EntityGraph\\b.*"));
                if (hasEntityGraph) {
                    withEntityGraph.add(MAIN_JAVA_ROOT.relativize(file).toString().replace('\\', '/'));
                }
            }
        }
        assertThat(withEntityGraph)
                .withFailMessage("No se permiten @EntityGraph: usá proyecciones o Criteria explícito en *CustomImpl. Archivos: %s",
                        withEntityGraph)
                .isEmpty();
    }

    @Test
    void noSeUsanJdbcNiSqlManualNiFormulaEnHexagonal() throws IOException {
        Set<String> violations = new LinkedHashSet<>();
        Pattern sqlTextual = Pattern.compile("createQuery\\s*\\(\\s*\"");
        for (Path file : javaFiles(HEXAGONAL_ROOT)) {
            String content = Files.readString(file);
            boolean prohibido = content.contains("NamedParameterJdbcTemplate")
                    || content.contains("JdbcTemplate")
                    || content.contains("JdbcClient")
                    || content.contains("SimpleJdbcInsert")
                    || content.contains("@Formula")
                    || content.contains("createNativeQuery")
                    || content.contains("prepareStatement")
                    || sqlTextual.matcher(content).find();
            if (prohibido) {
                violations.add(HEXAGONAL_ROOT.relativize(file).toString().replace('\\', '/'));
            }
        }
        assertThat(violations)
                .withFailMessage("No se permiten JDBC, SQL manual ni @Formula en nuevos slices: usá "
                                + "derived queries, Criteria API con proyección de tuplas en *CustomImpl "
                                + "o puertos públicos de los slices dueños. Archivos: %s", violations)
                .isEmpty();
    }

    private void assertBaseline(String baselineFile, Set<String> current, String message) throws IOException {
        Set<String> baseline = readBaseline(baselineFile);

        List<String> nuevos = current.stream()
                .filter(path -> !baseline.contains(path))
                .sorted()
                .toList();
        assertThat(nuevos)
                .withFailMessage(() -> """
                        %s
                        Archivos nuevos:
                        %s
                        Actualizá la implementación; no agregues entradas a %s.""".formatted(
                        message, String.join("\n", nuevos), baselineFile))
                .isEmpty();

        List<String> obsoletos = baseline.stream()
                .filter(path -> !current.contains(path))
                .sorted()
                .toList();
        assertThat(obsoletos)
                .withFailMessage(() -> """
                        La baseline %s tiene entradas que ya no violan la regla (archivo limpio o eliminado):
                        %s
                        Quitalas de src/test/resources/architecture/%s.""".formatted(
                        baselineFile, String.join("\n", obsoletos), baselineFile))
                .isEmpty();
    }

    private Set<String> crossSliceViolations() throws IOException {
        Set<String> violations = new LinkedHashSet<>();
        for (Path file : javaFiles(HEXAGONAL_ROOT)) {
            Path relative = HEXAGONAL_ROOT.relativize(file);
            List<String> parts = parts(relative);
            if (parts.contains("legacy")) {
                continue;
            }
            String layer = layerOf(parts);
            if (layer == null) {
                continue;
            }
            String slice = sliceOf(parts);
            String ownPackage = "um.tesoreria.core.hexagonal." + slice.replace('/', '.') + ".";
            for (String imported : imports(file)) {
                if (isForbiddenImport(layer, ownPackage, imported)) {
                    violations.add(relative.toString().replace('\\', '/'));
                    break;
                }
            }
        }
        return violations;
    }

    private boolean isForbiddenImport(String layer, String ownPackage, String imported) {
        return switch (layer) {
            case "domain" -> !(imported.startsWith("java.")
                    || imported.startsWith("lombok.")
                    || imported.startsWith(ownPackage));
            case "application" -> (imported.startsWith("um.tesoreria.core.hexagonal.") && !imported.startsWith(ownPackage))
                    || imported.startsWith(ownPackage + "infrastructure.")
                    || imported.startsWith("um.tesoreria.core.client.")
                    || imported.startsWith("um.tesoreria.core.configuration.")
                    || isLegacyRootImport(imported);
            case "infrastructure" -> isForbiddenInfrastructureImport(ownPackage, imported);
            default -> false;
        };
    }

    private boolean isForbiddenInfrastructureImport(String ownPackage, String imported) {
        if (imported.startsWith("um.tesoreria.core.hexagonal.") && !imported.startsWith(ownPackage)) {
            String rest = imported.substring("um.tesoreria.core.hexagonal.".length());
            if (!rest.contains(".domain.ports.in.")) {
                return true;
            }
        }
        return isLegacyRootImport(imported) && !imported.equals("um.tesoreria.core.model.Auditable");
    }

    private boolean isLegacyRootImport(String imported) {
        return imported.startsWith("um.tesoreria.core.model.")
                || imported.startsWith("um.tesoreria.core.repository.")
                || imported.startsWith("um.tesoreria.core.service.")
                || imported.startsWith("um.tesoreria.core.controller.")
                || imported.startsWith("um.tesoreria.core.exception.")
                || imported.startsWith("um.tesoreria.core.extern.");
    }

    private Set<String> controllerEntityViolations() throws IOException {
        Set<String> violations = new LinkedHashSet<>();
        for (Path file : javaFiles(HEXAGONAL_ROOT)) {
            Path relative = HEXAGONAL_ROOT.relativize(file);
            List<String> parts = parts(relative);
            if (parts.contains("legacy")
                    || !relative.getFileName().toString().endsWith("Controller.java")
                    || !parts.contains("infrastructure")
                    || !parts.contains("web")
                    || !parts.contains("controller")) {
                continue;
            }
            for (String imported : imports(file)) {
                if (imported.contains(".infrastructure.persistence.entity.")
                        || imported.contains(".legacy.model.")
                        || imported.startsWith("um.tesoreria.core.model.")) {
                    violations.add(relative.toString().replace('\\', '/'));
                    break;
                }
            }
        }
        return violations;
    }

    private Set<String> queryAnnotationFiles() throws IOException {
        Set<String> violations = new LinkedHashSet<>();
        for (Path file : javaFiles(MAIN_JAVA_ROOT)) {
            try (var lines = Files.lines(file)) {
                boolean hasQuery = lines.anyMatch(line -> line.trim().matches("^@(?:[\\w]+\\.)*Query\\b.*"));
                if (hasQuery) {
                    violations.add(MAIN_JAVA_ROOT.relativize(file).toString().replace('\\', '/'));
                }
            }
        }
        return violations;
    }

    private Set<String> readBaseline(String file) throws IOException {
        Set<String> entries = new LinkedHashSet<>();
        for (String line : Files.readAllLines(BASELINE_DIR.resolve(file))) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                entries.add(trimmed);
            }
        }
        return entries;
    }

    private Set<String> imports(Path file) throws IOException {
        Set<String> imports = new LinkedHashSet<>();
        Matcher matcher = IMPORT_PATTERN.matcher(Files.readString(file));
        while (matcher.find()) {
            imports.add(matcher.group(1));
        }
        return imports;
    }

    private List<Path> javaFiles(Path root) throws IOException {
        if (!Files.isDirectory(root)) {
            return List.of();
        }
        try (var stream = Files.walk(root)) {
            return stream.filter(path -> path.toString().endsWith(".java")).sorted().toList();
        }
    }

    private List<String> parts(Path relative) {
        List<String> parts = new ArrayList<>();
        for (Path part : relative) {
            parts.add(part.toString());
        }
        return parts;
    }

    private String sliceOf(List<String> parts) {
        int index = firstLayerIndex(parts);
        if (index > 0) {
            return String.join("/", parts.subList(0, index));
        }
        if (index == 0) {
            return parts.getFirst();
        }
        return String.join("/", parts.subList(0, parts.size() - 1));
    }

    private String layerOf(List<String> parts) {
        if (parts.contains("domain")) {
            return "domain";
        }
        if (parts.contains("application")) {
            return "application";
        }
        if (parts.contains("infrastructure")) {
            return "infrastructure";
        }
        return null;
    }

    private int firstLayerIndex(List<String> parts) {
        for (int i = 0; i < parts.size(); i++) {
            if (LAYER_MARKERS.contains(parts.get(i))) {
                return i;
            }
        }
        return -1;
    }
}
