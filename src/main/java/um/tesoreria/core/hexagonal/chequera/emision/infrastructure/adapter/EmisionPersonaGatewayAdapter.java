package um.tesoreria.core.hexagonal.chequera.emision.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.DeudaEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.DomicilioEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.PersonaEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionPersonaGateway;
import um.tesoreria.core.hexagonal.chequera.emision.domain.service.ReglasEmision;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in.GetDomicilioByUniqueUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetDeudaPersonaUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetInscripcionFullUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByUniqueUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.PersonaKeyQueryUseCase;
import um.tesoreria.core.hexagonal.setup.domain.ports.in.GetLastSetupUseCase;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.domain.ports.in.GetPermisosEfectivosUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.ports.in.FindUsuarioByLoginUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.ports.in.GetUsuarioByIdUseCase;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class EmisionPersonaGatewayAdapter implements EmisionPersonaGateway {

    private final GetPersonaByUniqueUseCase getPersonaByUniqueUseCase;
    private final GetDomicilioByUniqueUseCase getDomicilioByUniqueUseCase;
    private final GetDeudaPersonaUseCase getDeudaPersonaUseCase;
    private final GetLastSetupUseCase getLastSetupUseCase;
    private final GetPermisosEfectivosUseCase getPermisosEfectivosUseCase;
    private final GetUsuarioByIdUseCase getUsuarioByIdUseCase;
    private final FindUsuarioByLoginUseCase findUsuarioByLoginUseCase;
    private final PersonaKeyQueryUseCase personaKeyQueryUseCase;
    private final GetInscripcionFullUseCase getInscripcionFullUseCase;

    @Override
    public PersonaEmision findPersona(BigDecimal personaId, Integer documentoId) {
        var persona = getPersonaByUniqueUseCase.findOptionalByUnique(personaId, documentoId)
                .orElseThrow(() -> new IllegalStateException("No existe la persona " + personaId + "/" + documentoId));
        return PersonaEmision.builder()
                .personaId(personaId)
                .documentoId(documentoId)
                .apellido(persona.getApellido())
                .nombre(persona.getNombre())
                .hpum(persona.getHpum())
                .build();
    }

    @Override
    public DomicilioEmision findDomicilio(BigDecimal personaId, Integer documentoId) {
        try {
            var domicilio = getDomicilioByUniqueUseCase.findOptionalByUnique(personaId, documentoId).orElse(null);
            if (domicilio == null) {
                return null;
            }
            return DomicilioEmision.builder()
                    .domicilioId(domicilio.getDomicilioId())
                    .emailPersonal(domicilio.getEmailPersonal())
                    .emailInstitucional(domicilio.getEmailInstitucional())
                    .emailPagador(domicilio.getEmailPagador())
                    .emailPersonalValido(ReglasEmision.emailValido(domicilio.getEmailPersonal()))
                    .emailInstitucionalValido(ReglasEmision.emailValido(domicilio.getEmailInstitucional()))
                    .build();
        } catch (RuntimeException e) {
            return null;
        }
    }

    @Override
    public DeudaEmision deuda(BigDecimal personaId, Integer documentoId) {
        int cuotas = 0;
        BigDecimal importe = BigDecimal.ZERO;
        try {
            var deuda = getDeudaPersonaUseCase.deudaByPersona(personaId, documentoId);
            if (deuda != null) {
                cuotas = deuda.getCuotas() == null ? 0 : deuda.getCuotas();
                importe = deuda.getDeuda() == null ? BigDecimal.ZERO : deuda.getDeuda();
            }
        } catch (RuntimeException ignored) {
            // Mantiene el criterio original: sin deuda calculable se informa deuda cero.
        }
        Integer permitidas = null;
        try {
            var setup = getLastSetupUseCase.getLastSetup().orElse(null);
            if (setup != null) {
                permitidas = setup.getCuotasPermitidas();
            }
        } catch (RuntimeException ignored) {
            // Sin setup no hay tope configurado.
        }
        return DeudaEmision.builder()
                .cuotas(cuotas)
                .importe(importe)
                .cuotasPermitidas(permitidas)
                .excedida(permitidas != null && cuotas > permitidas)
                .build();
    }

    @Override
    public Set<String> claves(Long usuarioId) {
        if (usuarioId == null) {
            return Set.of();
        }
        try {
            var efectivo = getPermisosEfectivosUseCase.getPermisosEfectivos(usuarioId);
            return efectivo == null || efectivo.getPermisos() == null
                    ? Set.of() : new LinkedHashSet<>(efectivo.getPermisos());
        } catch (RuntimeException e) {
            return Set.of();
        }
    }

    @Override
    public String loginByUserId(Long usuarioId) {
        if (usuarioId == null) {
            return null;
        }
        try {
            return getUsuarioByIdUseCase.getUsuarioById(usuarioId)
                    .map(usuario -> usuario.getLogin())
                    .orElse(null);
        } catch (RuntimeException e) {
            return null;
        }
    }

    @Override
    public String loginDisponible(String login) {
        if (login == null || login.isBlank()) {
            return null;
        }
        try {
            return findUsuarioByLoginUseCase.findUsuarioByLogin(login)
                    .map(usuario -> usuario.getLogin())
                    .orElse(null);
        } catch (RuntimeException e) {
            return null;
        }
    }

    @Override
    public String nombreUsuario(String usuarioId) {
        if (usuarioId == null) {
            return null;
        }
        try {
            Long userId = Long.valueOf(usuarioId);
            var usuario = getUsuarioByIdUseCase.getUsuarioById(userId).orElse(null);
            return usuario == null ? usuarioId
                    : nombreCompleto(usuario.getApellido(), usuario.getNombre(), usuario.getLogin());
        } catch (NumberFormatException e) {
            try {
                var usuario = findUsuarioByLoginUseCase.findUsuarioByLogin(usuarioId).orElse(null);
                return usuario == null ? usuarioId
                        : nombreCompleto(usuario.getApellido(), usuario.getNombre(), usuario.getLogin());
            } catch (RuntimeException ex) {
                return usuarioId;
            }
        } catch (RuntimeException e) {
            return usuarioId;
        }
    }

    @Override
    public Map<String, PersonaEmision> personas(List<String> claves) {
        if (claves == null || claves.isEmpty()) {
            return Map.of();
        }
        Map<String, PersonaEmision> resultado = new LinkedHashMap<>();
        for (var persona : personaKeyQueryUseCase.findAllByUnifiedIn(claves, List.of("apellido", "nombre"))) {
            resultado.putIfAbsent(persona.getUnified(), PersonaEmision.builder()
                    .personaId(persona.getPersonaId())
                    .documentoId(persona.getDocumentoId())
                    .apellido(persona.getApellido())
                    .nombre(persona.getNombre())
                    .hpum(persona.getHpum())
                    .build());
        }
        return resultado;
    }

    @Override
    public Integer cursoInscripcion(Integer facultadId, BigDecimal personaId, Integer documentoId, Integer lectivoId) {
        var inscripcion = getInscripcionFullUseCase.findInscripcionFull(facultadId, personaId, documentoId, lectivoId);
        if (inscripcion == null || inscripcion.getInscripcion() == null
                || inscripcion.getInscripcion().getCurso() == null
                || inscripcion.getInscripcion().getCurso() <= 0) {
            return null;
        }
        return inscripcion.getInscripcion().getCurso();
    }

    private static String nombreCompleto(String apellidoRaw, String nombreRaw, String login) {
        String apellido = apellidoRaw == null ? "" : apellidoRaw.trim();
        String nombre = nombreRaw == null ? "" : nombreRaw.trim();
        String completo = (apellido + ", " + nombre).replaceAll("^,\\s*", "").trim();
        return completo.isEmpty() ? login : completo;
    }
}
