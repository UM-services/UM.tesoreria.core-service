package um.tesoreria.core.hexagonal.personas.persona.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.client.tesoreria.mercadopago.PreferenceClient;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaDeudaPersona;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.DeudaChequera;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.CalculateDeudaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.FindCuotasDeudaPersonaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity.ChequeraSerieEntity;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetDeudaPersonaUseCase;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.DeudaChequeraDto;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.DeudaPersonaDto;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.VencimientoDto;
import um.tesoreria.core.hexagonal.mercadoPagoContext.application.service.MercadoPagoProperties;
import um.tesoreria.core.hexagonal.mercadoPagoContext.application.service.MercadoPagoCoreService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Component
@Slf4j
@RequiredArgsConstructor
public class GetDeudaPersonaUseCaseImpl implements GetDeudaPersonaUseCase {

    private final ChequeraSerieService chequeraSerieService;
    private final CalculateDeudaUseCase calculateDeudaUseCase;
    private final FindCuotasDeudaPersonaUseCase findCuotasDeudaPersonaUseCase;
    private final MercadoPagoProperties mercadoPagoProperties;
    private final MercadoPagoCoreService mercadoPagoCoreService;

    @Override
    public DeudaPersonaDto deudaByPersona(BigDecimal personaId, Integer documentoId) {
        var deudaCuotas = 0;
        var deudaTotal = BigDecimal.ZERO;
        List<DeudaChequeraDto> deudas = new ArrayList<>();
        for (ChequeraSerie chequera : chequeraSerieService.findAllByPersonaIdAndDocumentoId(personaId, documentoId,
                null)) {
            DeudaChequera deuda = calculateDeudaUseCase.calculateDeuda(serieDeuda(chequera));
            if (deuda.getCuotas() > 0) {
                deudas.add(toDeudaChequeraDto(deuda));
                deudaCuotas += deuda.getCuotas();
                deudaTotal = deudaTotal.add(deuda.getDeuda()).setScale(2, RoundingMode.HALF_UP);
            }
        }
        return DeudaPersonaDto.builder()
                .personaId(personaId)
                .documentoId(documentoId)
                .cuotas(deudaCuotas)
                .deuda(deudaTotal)
                .deudas(deudas)
                .vencimientos(new ArrayList<>())
                .build();
    }

    @Override
    public DeudaPersonaDto deudaByPersonaExtended(BigDecimal personaId, Integer documentoId) {
        log.debug("Processing deudaByPersonaExtended");
        var deudaCuotas = 0;
        var deudaTotal = BigDecimal.ZERO;
        List<DeudaChequeraDto> deudas = new ArrayList<>();
        List<VencimientoDto> vencimientoDtos = new ArrayList<>();

        // 1. Fetch all series for the person
        List<ChequeraSerie> series = chequeraSerieService.findAllByPersonaIdAndDocumentoId(personaId, documentoId, null);

        // 2. Fetch all cuotas using business keys (Facultad, Tipo, Serie) to ensure we get them even if chequeraId is null
        List<ChequeraCuotaDeudaPersona> allCuotas = new ArrayList<>();
        Map<String, List<ChequeraSerie>> seriesByGroup = series.stream()
                .collect(Collectors.groupingBy(s -> s.getFacultadId() + "-" + s.getTipoChequeraId()));

        for (Map.Entry<String, List<ChequeraSerie>> entry : seriesByGroup.entrySet()) {
            List<ChequeraSerie> groupSeries = entry.getValue();
            if (groupSeries.isEmpty()) continue;
            
            Integer facultadId = groupSeries.getFirst().getFacultadId();
            Integer tipoChequeraId = groupSeries.getFirst().getTipoChequeraId();
            List<Long> serieIds = groupSeries.stream().map(ChequeraSerie::getChequeraSerieId).collect(Collectors.toList());

            allCuotas.addAll(findCuotasDeudaPersonaUseCase.findByFacultadIdAndTipoChequeraIdAndChequeraSerieIds(
                    facultadId, tipoChequeraId, serieIds));
        }

        // 3. Agrupar por clave de negocio (facultad-tipo-serie). No se toca chequeraId:
        //    la corrección de nulos vive en el job de backfill, no en este GET.
        Map<String, List<ChequeraCuotaDeudaPersona>> cuotasBySerie = allCuotas.stream()
                .collect(Collectors.groupingBy(c -> c.getFacultadId() + "-" + c.getTipoChequeraId()
                        + "-" + c.getChequeraSerieId()));

        // 4. Process debts
        for (ChequeraSerie chequera : series) {
            DeudaChequera deuda = calculateDeudaUseCase.calculateDeudaExtended(serieDeuda(chequera));
            if (deuda.getCuotas() > 0) {
                deudas.add(toDeudaChequeraDto(deuda));
                deudaCuotas += deuda.getCuotas();
                deudaTotal = deudaTotal.add(deuda.getDeuda()).setScale(2, RoundingMode.HALF_UP);
            }

            String serieKey = chequera.getFacultadId() + "-" + chequera.getTipoChequeraId()
                    + "-" + chequera.getChequeraSerieId();
            List<ChequeraCuotaDeudaPersona> currentCuotas = cuotasBySerie.getOrDefault(serieKey, List.of());

            List<ChequeraCuotaDeudaPersona> filteredCuotas = currentCuotas.stream()
                    .filter(c -> Objects.equals(c.getAlternativaId(), chequera.getAlternativaId()))
                    .sorted(Comparator.comparing(ChequeraCuotaDeudaPersona::getVencimiento1, Comparator.nullsLast(Comparator.naturalOrder()))
                            .thenComparing(ChequeraCuotaDeudaPersona::getProductoId, Comparator.nullsLast(Comparator.naturalOrder()))
                            .thenComparing(ChequeraCuotaDeudaPersona::getCuotaId, Comparator.nullsLast(Comparator.naturalOrder())))
                    .toList();

            for (ChequeraCuotaDeudaPersona chequeraCuota : filteredCuotas) {
                if (chequeraCuota.getPagado() == 0 && chequeraCuota.getBaja() == 0 && chequeraCuota.getCompensada() == 0
                        && chequeraCuota.getImporte1().compareTo(BigDecimal.ZERO) != 0) {

                    // Con preference-on-deuda=true se mantiene la compatibilidad: el GET crea
                    // (o reutiliza) la preferencia. Con false, la deuda es sólo lectura y el
                    // cliente pide la preferencia por POST /preference/{chequeraCuotaId}.
                    var umPreferenceMPDto = mercadoPagoProperties.isPreferenceOnDeuda()
                            ? mercadoPagoCoreService.makePreference(chequeraCuota.getChequeraCuotaId())
                            : mercadoPagoCoreService.makeContextCuota(chequeraCuota.getChequeraCuotaId());

                    if (umPreferenceMPDto != null) {
                        var context = umPreferenceMPDto.getMercadoPagoContext();

                        // Formatear la fecha de vencimiento
                        String fechaVencimientoFormatted = context.getFechaVencimiento()
                                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                        vencimientoDtos.add(VencimientoDto.builder()
                                .chequeraCuotaId(chequeraCuota.getChequeraCuotaId())
                                .mercadoPagoContextId(context.getMercadoPagoContextId())
                                .producto(Objects.requireNonNull(chequeraCuota.getProductoNombre()))
                                .periodo(chequeraCuota.getMes() + "/" + chequeraCuota.getAnho())
                                .vencimiento(fechaVencimientoFormatted)
                                .importe(context.getImporte())
                                .initPoint(context.getInitPoint())
                                .build());
                    }
                }
            }
        }

        return DeudaPersonaDto.builder()
                .personaId(personaId)
                .documentoId(documentoId)
                .cuotas(deudaCuotas)
                .deuda(deudaTotal)
                .deudas(deudas)
                .vencimientos(vencimientoDtos)
                .build();
    }

    private CalculateDeudaUseCase.SerieDeuda serieDeuda(ChequeraSerie chequera) {
        return new CalculateDeudaUseCase.SerieDeuda(
                chequera.getPersonaId(), chequera.getDocumentoId(), chequera.getFacultadId(),
                chequera.getTipoChequeraId(), chequera.getChequeraSerieId(), chequera.getLectivoId(),
                chequera.getAlternativaId(), chequera.getChequeraId());
    }

    private DeudaChequeraDto toDeudaChequeraDto(DeudaChequera deuda) {
        return new DeudaChequeraDto(
                deuda.getPersonaId(),
                deuda.getDocumentoId(),
                deuda.getFacultadId(),
                deuda.getFacultad(),
                deuda.getTipochequeraId(),
                deuda.getTipochequera(),
                deuda.getChequeraserieId(),
                deuda.getLectivoId(),
                deuda.getLectivo(),
                deuda.getAlternativaId(),
                deuda.getTotal(),
                deuda.getDeuda(),
                deuda.getCuotas(),
                deuda.getChequeraId(),
                deuda.getVencimiento1(),
                deuda.getImporte1());
    }

    private ChequeraSerie toDomain(ChequeraSerieEntity chequera) {
        if (chequera == null) {
            return null;
        }
        return ChequeraSerie.builder()
                .chequeraId(chequera.getChequeraId())
                .facultadId(chequera.getFacultadId())
                .tipoChequeraId(chequera.getTipoChequeraId())
                .chequeraSerieId(chequera.getChequeraSerieId())
                .personaId(chequera.getPersonaId())
                .documentoId(chequera.getDocumentoId())
                .alternativaId(chequera.getAlternativaId())
                .lectivoId(chequera.getLectivoId())
                .build();
    }
}
