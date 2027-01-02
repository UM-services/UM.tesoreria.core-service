package um.tesoreria.core.configuration.security;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Guard de cobertura de seguridad: todo handler REST de core debe estar clasificado
 * exactamente como mínimo con uno de: {@code @RequierePermiso}, {@code @AutenticadoEndpoint}
 * o {@code @PublicoEndpoint}. Además valida que cada clave usada exista en permisos.yaml.
 */
class SecurityCoverageGuardTest {

    private static final Path MAIN = Path.of(System.getProperty("user.dir"), "src/main/java");
    private static final Path MANIFEST = Path.of(System.getProperty("user.dir"), "src/main/resources/permisos.yaml");
    private static final Pattern MAPPING = Pattern.compile("@(Get|Post|Put|Delete|Patch|Request)Mapping\\b");
    private static final Pattern PERMISO = Pattern.compile("@RequierePermiso\\s*\\(\\s*(?:value\\s*=\\s*)?\"([^\"]+)\"");

    @Test
    void todosLosHandlersTienenClasificacionDeSeguridad() throws Exception {
        Set<String> permisosValidos = permisosDelManifiesto();
        List<String> sinClasificar = new ArrayList<>();
        List<String> permisosInexistentes = new ArrayList<>();
        int total = 0;

        for (Path file : controllers()) {
            String source = Files.readString(file);
            int classIndex = source.indexOf("public class");
            if (classIndex < 0) {
                continue;
            }
            String preClass = source.substring(0, classIndex);
            boolean classProtected = preClass.contains("@RequierePermiso")
                    || preClass.contains("@AutenticadoEndpoint")
                    || preClass.contains("@PublicoEndpoint");
            String relative = MAIN.relativize(file).toString().replace('\\', '/');
            if (classProtected) {
                Matcher pm = PERMISO.matcher(preClass);
                while (pm.find()) {
                    if (!permisosValidos.contains(pm.group(1))) {
                        permisosInexistentes.add(relative + " -> " + pm.group(1));
                    }
                }
            }
            Matcher matcher = MAPPING.matcher(source);
            while (matcher.find()) {
                if (matcher.start() < classIndex) {
                    continue;
                }
                total++;
                int paren = source.indexOf(')', matcher.end());
                int brace = source.indexOf('{', paren);
                int semicolon = source.indexOf(';', paren);
                int stop = brace != -1 && (semicolon == -1 || brace < semicolon) ? brace : semicolon;
                if (stop == -1) {
                    stop = matcher.end();
                }
                int start = Math.max(source.lastIndexOf(';', matcher.start()),
                        source.lastIndexOf('}', matcher.start()));
                String block = source.substring(start + 1, stop);
                boolean protectedMethod = block.contains("@RequierePermiso")
                        || block.contains("@AutenticadoEndpoint")
                        || block.contains("@PublicoEndpoint");
                if (!classProtected && !protectedMethod) {
                    int line = (int) source.substring(0, matcher.start()).lines().count() + 1;
                    sinClasificar.add(relative + ":" + line);
                }
                Matcher pm = PERMISO.matcher(block);
                while (pm.find()) {
                    if (!permisosValidos.contains(pm.group(1))) {
                        permisosInexistentes.add(relative + " -> " + pm.group(1));
                    }
                }
            }
        }

        assertThat(total).isGreaterThan(700);
        assertThat(sinClasificar)
                .withFailMessage("Handlers REST sin clasificación de seguridad: %s", sinClasificar)
                .isEmpty();
        assertThat(permisosInexistentes)
                .withFailMessage("Claves @RequierePermiso inexistentes en permisos.yaml: %s", permisosInexistentes)
                .isEmpty();
    }

    private Set<String> permisosDelManifiesto() throws Exception {
        String yaml = Files.readString(MANIFEST);
        return Pattern.compile("^\\s*clave:\\s*(\\S+)", Pattern.MULTILINE)
                .matcher(yaml).results()
                .map(m -> m.group(1))
                .collect(Collectors.toSet());
    }

    private List<Path> controllers() throws Exception {
        try (Stream<Path> stream = Files.walk(MAIN)) {
            return stream
                    .filter(path -> path.getFileName().toString().endsWith("Controller.java"))
                    .filter(path -> {
                        try {
                            String text = Files.readString(path);
                            return text.contains("@RestController") || text.contains("@Controller");
                        } catch (Exception e) {
                            return false;
                        }
                    })
                    .collect(Collectors.toList());
        }
    }
}
