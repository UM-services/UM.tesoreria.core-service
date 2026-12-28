package um.tesoreria.core.hexagonal.personas.persona.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.persona.application.service.PersonaKeyService;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.DeudorChequera;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaChequeraCuota;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaChequeraSerie;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaKey;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.FindDeudoresDetalleUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.out.PersonaChequeraGateway;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.out.PersonaCuotaGateway;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@Slf4j
@RequiredArgsConstructor
public class FindDeudoresDetalleUseCaseImpl implements FindDeudoresDetalleUseCase {

    private final PersonaChequeraGateway chequeraGateway;
    private final PersonaCuotaGateway cuotaGateway;
    private final PersonaKeyService personaKeyService;

    @Override
    public List<DeudorChequera> findDeudores(Integer facultadId, Integer lectivoId, Integer geograficaId,
                                             Integer cuotas, Integer tipoChequeraId) {
        OffsetDateTime referencia = OffsetDateTime.now();
        int minimoCuotas = cuotas == null ? 0 : cuotas;

        List<PersonaChequeraSerie> series = chequeraGateway
                .findDeudoresByLectivoIdAndFacultadIdAndGeograficaId(lectivoId, facultadId, geograficaId);
        if (series.isEmpty()) {
            return List.of();
        }
        Map<String, PersonaChequeraSerie> seriesPorClave = series.stream()
                .collect(Collectors.toMap(this::clave, Function.identity(), (a, b) -> a));

        // Una sola consulta de cuotas vencidas para toda la facultad/lectivo/sede: evita el N+1 por chequera.
        Map<String, List<PersonaChequeraCuota>> cuotasPorChequera = cuotaGateway
                .findAllDebidasByFacultadAndLectivoAndGeografica(facultadId,
                        tipoChequeraId == null ? 0 : tipoChequeraId, lectivoId, geograficaId, referencia)
                .stream()
                .collect(Collectors.groupingBy(this::clave));

        List<DeudorChequera> deudores = new ArrayList<>();
        var unifieds = new LinkedHashSet<String>();

        for (var entry : cuotasPorChequera.entrySet()) {
            PersonaChequeraSerie serie = seriesPorClave.get(entry.getKey());
            if (serie == null) {
                continue;
            }
            if (tipoChequeraId != null && tipoChequeraId > 0
                    && !tipoChequeraId.equals(serie.getTipoChequeraId())) {
                continue;
            }
            List<PersonaChequeraCuota> cuotasSerie = entry.getValue().stream()
                    .filter(cuota -> Objects.equals(cuota.getAlternativaId(), serie.getAlternativaId()))
                    .toList();
            if (cuotasSerie.isEmpty() || cuotasSerie.size() < minimoCuotas) {
                continue;
            }

            BigDecimal importeDeuda = cuotasSerie.stream()
                    .map(PersonaChequeraCuota::getImporte1)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            deudores.add(DeudorChequera.builder()
                    .personaId(serie.getPersonaId())
                    .documentoId(serie.getDocumentoId())
                    .personaKey(serie.getPersonaKey())
                    .facultadId(serie.getFacultadId())
                    .tipoChequeraId(serie.getTipoChequeraId())
                    .chequeraSerieId(serie.getChequeraSerieId())
                    .chequeraId(serie.getChequeraId() != null ? serie.getChequeraId()
                            : cuotasSerie.get(0).getChequeraId())
                    .lectivoId(serie.getLectivoId())
                    .geograficaId(serie.getGeograficaId())
                    .cuotasDeuda(cuotasSerie.size())
                    .importeDeuda(importeDeuda)
                    .build());
            unifieds.add(serie.getPersonaKey());
        }

        if (deudores.isEmpty()) {
            return List.of();
        }

        Map<String, PersonaKey> personas = personaKeyService
                .findAllByUnifiedIn(new ArrayList<>(unifieds), List.of("apellido", "nombre")).stream()
                .collect(Collectors.toMap(PersonaKey::getUnified, Function.identity(), (a, b) -> a));

        for (DeudorChequera deudor : deudores) {
            PersonaKey persona = personas.get(deudor.getPersonaKey());
            if (persona == null) {
                deudor.setApellido("");
                deudor.setNombre("");
                deudor.setApellidoNombre(deudor.getPersonaKey());
            } else {
                deudor.setApellido(persona.getApellido());
                deudor.setNombre(persona.getNombre());
                deudor.setApellidoNombre(persona.getApellidoNombre());
            }
            deudor.setPersonaKey(null);
        }

        deudores.sort(Comparator.comparing(
                deudor -> deudor.getApellidoNombre() == null ? "" : deudor.getApellidoNombre(),
                String.CASE_INSENSITIVE_ORDER));
        return deudores;
    }

    private String clave(PersonaChequeraSerie serie) {
        return serie.getTipoChequeraId() + "." + serie.getChequeraSerieId();
    }

    private String clave(PersonaChequeraCuota cuota) {
        return cuota.getTipoChequeraId() + "." + cuota.getChequeraSerieId();
    }

}
