package um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.ports.in.GetAllArancelTiposUseCase;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.ChequeraEnvioAlta;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.entity.ChequeraEnvioAltaEntity;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.GetAllTipoChequeraUseCase;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in.GetAllDomiciliosByUnifiedsUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.FindUnifiedsUseCase;
import um.tesoreria.core.hexagonal.sistema.tool.domain.ports.in.ToolUseCase;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ChequeraEnvioAltaEnricher {

    static final Comparator<ChequeraEnvioAlta> ORDEN = Comparator
            .comparing((ChequeraEnvioAlta alta) -> collationKey(alta.apellido()),
                    Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(alta -> collationKey(alta.nombre()), Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(ChequeraEnvioAlta::chequeraSerieId, Comparator.nullsLast(Comparator.naturalOrder()));

    private final FindUnifiedsUseCase findUnifiedsUseCase;
    private final GetAllDomiciliosByUnifiedsUseCase getAllDomiciliosByUnifiedsUseCase;
    private final GetAllTipoChequeraUseCase getAllTipoChequeraUseCase;
    private final GetAllArancelTiposUseCase getAllArancelTiposUseCase;
    private final ToolUseCase toolUseCase;

    public Optional<ChequeraEnvioAlta> enrich(ChequeraEnvioAltaEntity entity) {
        if (entity == null) {
            return Optional.empty();
        }
        return enrich(List.of(entity)).stream().findFirst();
    }

    public List<ChequeraEnvioAlta> enrich(List<ChequeraEnvioAltaEntity> entities) {
        if (entities == null || entities.isEmpty()) {
            return List.of();
        }
        List<String> unifieds = entities.stream()
                .map(this::unified)
                .filter(unified -> unified != null)
                .distinct()
                .toList();
        var personas = findUnifiedsUseCase.findByUnifieds(unifieds).stream()
                .collect(Collectors.toMap(persona -> persona.getUnified(), persona -> persona, (a, b) -> a));
        var domicilios = getAllDomiciliosByUnifiedsUseCase.getAllByUnifieds(unifieds).stream()
                .collect(Collectors.toMap(domicilio -> domicilio.getUnified(), domicilio -> domicilio, (a, b) -> a));
        var tipos = getAllTipoChequeraUseCase.getAllTipoChequera().stream()
                .collect(Collectors.toMap(tipo -> tipo.getTipoChequeraId(), tipo -> tipo, (a, b) -> a));
        var aranceles = getAllArancelTiposUseCase.getAllArancelTipos().stream()
                .collect(Collectors.toMap(arancel -> arancel.getArancelTipoId(), arancel -> arancel, (a, b) -> a));

        List<ChequeraEnvioAlta> altas = new ArrayList<>(entities.size());
        for (ChequeraEnvioAltaEntity entity : entities) {
            String unified = unified(entity);
            var persona = unified == null ? null : personas.get(unified);
            var tipoChequera = tipos.get(entity.getTipoChequeraId());
            if (persona == null || tipoChequera == null) {
                continue;
            }
            var domicilio = domicilios.get(unified);
            String emailPersonal = domicilio == null ? null : domicilio.getEmailPersonal();
            String emailInstitucional = domicilio == null ? null : domicilio.getEmailInstitucional();
            String arancelTipo = null;
            if (entity.getArancelTipoId() != null) {
                var arancel = aranceles.get(entity.getArancelTipoId());
                if (arancel != null) {
                    arancelTipo = arancel.getDescripcion();
                }
            }
            Byte enviado = entity.getEnviado();
            altas.add(new ChequeraEnvioAlta(
                    entity.getChequeraId(),
                    entity.getFacultadId(),
                    entity.getTipoChequeraId(),
                    entity.getChequeraSerieId(),
                    entity.getAlternativaId(),
                    entity.getPersonaId(),
                    entity.getDocumentoId(),
                    entity.getLectivoId(),
                    entity.getGeograficaId(),
                    persona.getApellido(),
                    persona.getNombre(),
                    tipoChequera.getNombre(),
                    arancelTipo,
                    emailPersonal,
                    emailInstitucional,
                    esValido(emailPersonal),
                    esValido(emailInstitucional),
                    enviado != null && enviado != 0));
        }
        return altas;
    }

    private String unified(ChequeraEnvioAltaEntity entity) {
        if (entity.getPersonaId() == null || entity.getDocumentoId() == null) {
            return null;
        }
        return plain(entity.getPersonaId()) + "." + entity.getDocumentoId();
    }

    private static String plain(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }

    private boolean esValido(String email) {
        return email != null && !email.isBlank() && Boolean.TRUE.equals(toolUseCase.mailValidate(email.trim()));
    }

    /** Clave de orden equivalente a la colación legacy de las columnas de persona (insensible a acentos). */
    private static String collationKey(String valor) {
        if (valor == null) {
            return null;
        }
        String normalizado = valor.replace('Ü', 'Y').replace('ü', 'Y')
                .replace('Ñ', 'N').replace('ñ', 'N');
        String descompuesto = Normalizer.normalize(normalizado, Normalizer.Form.NFD);
        return descompuesto.replaceAll("\\p{M}", "").toUpperCase(Locale.ROOT);
    }

}
