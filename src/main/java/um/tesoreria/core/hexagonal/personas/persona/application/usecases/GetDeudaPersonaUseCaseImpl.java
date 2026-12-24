package um.tesoreria.core.hexagonal.personas.persona.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaChequeraSerie;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaCuotaDeudaPersona;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaDeuda;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaDeudaChequera;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaVencimiento;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetDeudaPersonaUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.out.PersonaChequeraGateway;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.out.PersonaDeudaGateway;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.out.PersonaMercadoPagoGateway;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
@Slf4j
@RequiredArgsConstructor
public class GetDeudaPersonaUseCaseImpl implements GetDeudaPersonaUseCase {

    private final PersonaChequeraGateway chequeraGateway;
    private final PersonaDeudaGateway deudaGateway;
    private final PersonaMercadoPagoGateway mercadoPagoGateway;

    @Override
    public PersonaDeuda deudaByPersona(BigDecimal personaId, Integer documentoId) {
        var deudaCuotas = 0;
        var deudaTotal = BigDecimal.ZERO;
        List<PersonaDeudaChequera> deudas = new ArrayList<>();
        for (PersonaChequeraSerie chequera : chequeraGateway.findAllByPersonaIdAndDocumentoId(personaId, documentoId)) {
            PersonaDeudaChequera deuda = deudaGateway.calcularDeuda(chequera, false);
            if (deuda.getCuotas() > 0) {
                deudas.add(deuda);
                deudaCuotas += deuda.getCuotas();
                deudaTotal = deudaTotal.add(deuda.getDeuda()).setScale(2, RoundingMode.HALF_UP);
            }
        }
        return PersonaDeuda.builder()
                .personaId(personaId)
                .documentoId(documentoId)
                .cuotas(deudaCuotas)
                .deuda(deudaTotal)
                .deudas(deudas)
                .vencimientos(new ArrayList<>())
                .build();
    }

    @Override
    public PersonaDeuda deudaByPersonaExtended(BigDecimal personaId, Integer documentoId) {
        log.debug("Processing deudaByPersonaExtended");
        var deudaCuotas = 0;
        var deudaTotal = BigDecimal.ZERO;
        List<PersonaDeudaChequera> deudas = new ArrayList<>();
        List<PersonaVencimiento> vencimientoDtos = new ArrayList<>();

        List<PersonaChequeraSerie> series = chequeraGateway.findAllByPersonaIdAndDocumentoId(personaId, documentoId);

        List<PersonaCuotaDeudaPersona> allCuotas = new ArrayList<>();
        Map<String, List<PersonaChequeraSerie>> seriesByGroup = series.stream()
                .collect(Collectors.groupingBy(s -> s.getFacultadId() + "-" + s.getTipoChequeraId()));

        for (Map.Entry<String, List<PersonaChequeraSerie>> entry : seriesByGroup.entrySet()) {
            List<PersonaChequeraSerie> groupSeries = entry.getValue();
            if (groupSeries.isEmpty()) {
                continue;
            }
            Integer facultadId = groupSeries.getFirst().getFacultadId();
            Integer tipoChequeraId = groupSeries.getFirst().getTipoChequeraId();
            List<Long> serieIds = groupSeries.stream().map(PersonaChequeraSerie::getChequeraSerieId)
                    .collect(Collectors.toList());
            allCuotas.addAll(deudaGateway.findCuotasDeuda(facultadId, tipoChequeraId, serieIds));
        }

        Map<String, List<PersonaCuotaDeudaPersona>> cuotasBySerie = allCuotas.stream()
                .collect(Collectors.groupingBy(c -> c.getFacultadId() + "-" + c.getTipoChequeraId()
                        + "-" + c.getChequeraSerieId()));

        for (PersonaChequeraSerie chequera : series) {
            PersonaDeudaChequera deuda = deudaGateway.calcularDeuda(chequera, true);
            if (deuda.getCuotas() > 0) {
                deudas.add(deuda);
                deudaCuotas += deuda.getCuotas();
                deudaTotal = deudaTotal.add(deuda.getDeuda()).setScale(2, RoundingMode.HALF_UP);
            }

            String serieKey = chequera.getFacultadId() + "-" + chequera.getTipoChequeraId()
                    + "-" + chequera.getChequeraSerieId();
            List<PersonaCuotaDeudaPersona> currentCuotas = cuotasBySerie.getOrDefault(serieKey, List.of());

            List<PersonaCuotaDeudaPersona> filteredCuotas = currentCuotas.stream()
                    .filter(c -> Objects.equals(c.getAlternativaId(), chequera.getAlternativaId()))
                    .sorted(Comparator.comparing(PersonaCuotaDeudaPersona::getVencimiento1,
                                    Comparator.nullsLast(Comparator.naturalOrder()))
                            .thenComparing(PersonaCuotaDeudaPersona::getProductoId,
                                    Comparator.nullsLast(Comparator.naturalOrder()))
                            .thenComparing(PersonaCuotaDeudaPersona::getCuotaId,
                                    Comparator.nullsLast(Comparator.naturalOrder())))
                    .toList();

            for (PersonaCuotaDeudaPersona chequeraCuota : filteredCuotas) {
                if (chequeraCuota.getPagado() == 0 && chequeraCuota.getBaja() == 0
                        && chequeraCuota.getCompensada() == 0
                        && chequeraCuota.getImporte1().compareTo(BigDecimal.ZERO) != 0) {

                    var preferencia = mercadoPagoGateway.isPreferenceOnDeuda()
                            ? mercadoPagoGateway.makePreference(chequeraCuota.getChequeraCuotaId())
                            : mercadoPagoGateway.makeContextCuota(chequeraCuota.getChequeraCuotaId());

                    if (preferencia != null) {
                        String fechaVencimientoFormatted = preferencia.getFechaVencimiento()
                                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                        vencimientoDtos.add(PersonaVencimiento.builder()
                                .chequeraCuotaId(chequeraCuota.getChequeraCuotaId())
                                .mercadoPagoContextId(preferencia.getMercadoPagoContextId())
                                .producto(Objects.requireNonNull(chequeraCuota.getProductoNombre()))
                                .periodo(chequeraCuota.getMes() + "/" + chequeraCuota.getAnho())
                                .vencimiento(fechaVencimientoFormatted)
                                .importe(preferencia.getImporte())
                                .initPoint(preferencia.getInitPoint())
                                .build());
                    }
                }
            }
        }

        return PersonaDeuda.builder()
                .personaId(personaId)
                .documentoId(documentoId)
                .cuotas(deudaCuotas)
                .deuda(deudaTotal)
                .deudas(deudas)
                .vencimientos(vencimientoDtos)
                .build();
    }

}
