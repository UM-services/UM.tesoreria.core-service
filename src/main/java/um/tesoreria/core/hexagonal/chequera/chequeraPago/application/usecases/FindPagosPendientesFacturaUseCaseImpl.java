package um.tesoreria.core.hexagonal.chequera.chequeraPago.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPago;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.FindPagosPendientesFacturaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.out.ChequeraPagoRepository;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.in.FacturacionElectronicaPublicUseCase;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class FindPagosPendientesFacturaUseCaseImpl implements FindPagosPendientesFacturaUseCase {

    private static final int TIPO_PAGO_THRESHOLD = 2;

    /**
     * Tamaño del IN contra {@code facturacion_electronica}. Con 90 días de pagos el IN
     * completo puede ser enorme; se consulta en bloques acotados.
     */
    private static final int FACTURAS_CHUNK = 1000;

    private final ChequeraPagoRepository repository;
    private final FacturacionElectronicaPublicUseCase facturacionElectronicaPublicUseCase;

    @Override
    public List<ChequeraPago> findPagosPendientesFactura(OffsetDateTime fechaPago) {
        OffsetDateTime fechaInicio = fechaPago.withHour(0).withMinute(0).withSecond(0).withNano(0);
        // Tope exclusivo para no incluir los pagos de las 00:00 del día siguiente.
        return findPagosPendientesFactura(fechaInicio, fechaInicio.plusDays(1));
    }

    @Override
    public List<ChequeraPago> findPagosPendientesFactura(OffsetDateTime fechaDesde, OffsetDateTime fechaHasta) {
        if (fechaDesde == null || fechaHasta == null || !fechaHasta.isAfter(fechaDesde)) {
            throw new IllegalArgumentException("fechaHasta debe ser posterior a fechaDesde");
        }

        List<ChequeraPago> pagos = repository.findPendientesFactura(fechaDesde, fechaHasta, TIPO_PAGO_THRESHOLD);
        if (pagos.isEmpty()) {
            return List.of();
        }

        List<Long> pagoIds = pagos.stream()
                .map(ChequeraPago::getChequeraPagoId)
                .collect(Collectors.toList());

        Set<Long> yaFacturados = new HashSet<>();
        for (int inicio = 0; inicio < pagoIds.size(); inicio += FACTURAS_CHUNK) {
            int fin = Math.min(inicio + FACTURAS_CHUNK, pagoIds.size());
            yaFacturados.addAll(facturacionElectronicaPublicUseCase
                    .findChequeraPagoIdsFacturados(pagoIds.subList(inicio, fin)));
        }

        return pagos.stream()
                .filter(pago -> !yaFacturados.contains(pago.getChequeraPagoId()))
                .collect(Collectors.toList());
    }

}
