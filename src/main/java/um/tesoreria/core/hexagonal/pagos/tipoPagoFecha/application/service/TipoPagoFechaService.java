package um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.domain.model.TipoPagoFecha;
import um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.domain.ports.out.TipoPagoFechaRepository;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@Slf4j
@RequiredArgsConstructor
public class TipoPagoFechaService {

    private static final Integer TIPO_PAGO_MERCADO_PAGO = 18;

    private final TipoPagoFechaRepository repository;

    public List<TipoPagoFecha> findAllByFecha(OffsetDateTime fecha) {
        var acreditaciones = repository.findAcreditacionesByFecha(fecha).stream()
                .filter(acreditacion -> !Objects.equals(acreditacion.getTipoPagoId(), TIPO_PAGO_MERCADO_PAGO))
                .toList();
        var pagos = repository.findPagosByFecha(fecha).stream()
                .filter(pago -> Objects.equals(pago.getTipoPagoId(), TIPO_PAGO_MERCADO_PAGO))
                .toList();
        List<TipoPagoFecha> tipoPagos = new ArrayList<>(acreditaciones.size() + pagos.size());
        tipoPagos.addAll(acreditaciones.stream()
                .map(acreditacion -> TipoPagoFecha.builder()
                        .uniqueId(acreditacion.getUniqueId())
                        .tipoPagoId(acreditacion.getTipoPagoId())
                        .fecha(acreditacion.getFechaAcreditacion())
                        .build())
                .toList());
        tipoPagos.addAll(pagos.stream()
                .map(pago -> TipoPagoFecha.builder()
                        .uniqueId(pago.getUniqueId())
                        .tipoPagoId(pago.getTipoPagoId())
                        .fecha(pago.getFechaPago())
                        .build())
                .toList());
        log.debug("Tipos de pago para {}: {}", fecha, tipoPagos.size());
        return tipoPagos;
    }
}
