package um.tesoreria.core.hexagonal.contable.asientoIngreso.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.ChequeraPagoAsientoUseCase;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.LineaChequeraPagoAsiento;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.PagoIngreso;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.out.ChequeraPagoAsientoEscrituraRepository;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Escritura de {@code chequera_pago_asiento} a través del puerto público de {@code chequeraPago}.
 */
@Component
@RequiredArgsConstructor
public class JpaChequeraPagoAsientoEscrituraRepositoryAdapter implements ChequeraPagoAsientoEscrituraRepository {

    private final ChequeraPagoAsientoUseCase useCase;

    @Override
    public void deleteAllByFechaAndTipoPago(OffsetDateTime fecha, Integer tipoPagoId) {
        useCase.deleteAllByFechaAndTipoPago(fecha, tipoPagoId);
    }

    @Override
    public void createAll(List<LineaChequeraPagoAsiento> lineas) {
        if (lineas.isEmpty()) {
            return;
        }
        useCase.saveAllLineas(lineas.stream().map(JpaChequeraPagoAsientoEscrituraRepositoryAdapter::linea).toList());
    }

    @Override
    public void flush() {
        useCase.flush();
    }

    private static ChequeraPagoAsientoUseCase.Linea linea(LineaChequeraPagoAsiento linea) {
        PagoIngreso pago = linea.pago();
        return new ChequeraPagoAsientoUseCase.Linea(
                pago.getChequeraPagoId(),
                pago.getChequeraPagoReemplazoId(),
                pago.getTipoPagoId(),
                pago.getFecha(),
                pago.getFacultadId(),
                pago.getTipoChequeraId(),
                pago.getChequeraSerieId(),
                pago.getProductoId(),
                pago.getAlternativaId(),
                pago.getCuotaId(),
                pago.getOrden(),
                linea.item(),
                linea.cuenta(),
                linea.debita(),
                linea.importe());
    }

}
