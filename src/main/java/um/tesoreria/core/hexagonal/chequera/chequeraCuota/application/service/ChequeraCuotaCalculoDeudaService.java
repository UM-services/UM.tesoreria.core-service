package um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.DeudaChequera;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.DeudaData;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.CalculateDeudaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaReferenciaGateway;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.AbstractMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChequeraCuotaCalculoDeudaService implements CalculateDeudaUseCase {

    private final ChequeraCuotaRepository repository;
    private final ChequeraCuotaReferenciaGateway referenciaGateway;

    @Override
    public DeudaChequera calculateDeuda(SerieDeuda serie) {
        if (serie == null) {
            return createDefaultDeudaChequera(null, null, null);
        }

        DeudaData deudaData = repository.findDeudaData(serie.facultadId(), serie.tipoChequeraId(),
                serie.chequeraSerieId(), serie.alternativaId());
        Optional<ChequeraCuota> cuota1 = repository.findCuota1(serie.facultadId(), serie.tipoChequeraId(),
                serie.chequeraSerieId(), serie.alternativaId());

        return calculateDeudaInternal(serie, deudaData, cuota1, false);
    }

    @Override
    public DeudaChequera calculateDeudaExtended(SerieDeuda serie) {
        if (serie == null) {
            return createDefaultDeudaChequera(null, null, null);
        }

        DeudaData deudaData = repository.findDeudaData(serie.facultadId(), serie.tipoChequeraId(),
                serie.chequeraSerieId(), serie.alternativaId());
        Optional<ChequeraCuota> cuota1 = repository.findCuota1(serie.facultadId(), serie.tipoChequeraId(),
                serie.chequeraSerieId(), serie.alternativaId());

        return calculateDeudaInternal(serie, deudaData, cuota1, true);
    }

    private DeudaChequera calculateDeudaInternal(SerieDeuda serie, DeudaData deudaData,
                                                 Optional<ChequeraCuota> cuota1, boolean extended) {
        Map<String, BigDecimal> pagosMap = deudaData.getPagos().stream()
                .collect(Collectors.toMap(
                        DeudaData.DeudaPago::getCuotaKey,
                        DeudaData.DeudaPago::getImporte,
                        (existing, replacement) -> existing));

        BigDecimal total = deudaData.getTotals().stream()
                .map(DeudaData.DeudaTotal::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        OffsetDateTime vencimiento1Cuota1 = null;
        BigDecimal importa1Cuota1 = BigDecimal.ZERO;
        if (cuota1.isPresent()) {
            vencimiento1Cuota1 = cuota1.get().getVencimiento1();
            importa1Cuota1 = cuota1.get().getImporte1();
        }

        var deudaInfo = deudaData.getCuotas().stream()
                .map(cuota -> {
                    BigDecimal pagoAplicado = pagosMap.getOrDefault(cuota.cuotaKey(), BigDecimal.ZERO);
                    BigDecimal deudaCuota = cuota.getImporte1()
                            .subtract(pagoAplicado)
                            .max(BigDecimal.ZERO)
                            .setScale(2, RoundingMode.HALF_UP);
                    return new AbstractMap.SimpleEntry<>(deudaCuota,
                            deudaCuota.compareTo(BigDecimal.ZERO) > 0 ? 1 : 0);
                })
                .reduce(
                        new AbstractMap.SimpleEntry<>(BigDecimal.ZERO, 0),
                        (acc, curr) -> new AbstractMap.SimpleEntry<>(
                                acc.getKey().add(curr.getKey()),
                                acc.getValue() + curr.getValue()));

        String facultadNombre = "";
        String tipoChequeraNombre = "";
        String lectivoNombre = "";

        if (extended) {
            facultadNombre = referenciaGateway.findFacultadNombre(serie.facultadId()).orElse("");
            tipoChequeraNombre = referenciaGateway.findTipoChequeraNombre(serie.tipoChequeraId()).orElse("");
            lectivoNombre = referenciaGateway.findLectivoNombre(serie.lectivoId()).orElse("");
        }

        return DeudaChequera.builder()
                .personaId(serie.personaId())
                .documentoId(serie.documentoId())
                .facultadId(serie.facultadId())
                .facultad(facultadNombre)
                .tipochequeraId(serie.tipoChequeraId())
                .tipochequera(tipoChequeraNombre)
                .chequeraserieId(serie.chequeraSerieId())
                .lectivoId(serie.lectivoId())
                .lectivo(lectivoNombre)
                .alternativaId(serie.alternativaId())
                .total(total)
                .deuda(deudaInfo.getKey())
                .cuotas(deudaInfo.getValue())
                .chequeraId(serie.chequeraId())
                .vencimiento1(vencimiento1Cuota1)
                .importe1(importa1Cuota1)
                .build();
    }

    private DeudaChequera createDefaultDeudaChequera(Integer facultadId, Integer tipoChequeraId,
                                                     Long chequeraSerieId) {
        return DeudaChequera.builder()
                .personaId(BigDecimal.ZERO)
                .documentoId(0)
                .facultadId(facultadId)
                .facultad("")
                .tipochequeraId(tipoChequeraId)
                .tipochequera("")
                .chequeraserieId(chequeraSerieId)
                .lectivoId(0)
                .lectivo("")
                .alternativaId(1)
                .total(BigDecimal.ZERO)
                .deuda(new BigDecimal(1000000))
                .cuotas(1000)
                .chequeraId(null)
                .vencimiento1(OffsetDateTime.now())
                .importe1(BigDecimal.ZERO)
                .build();
    }

}
