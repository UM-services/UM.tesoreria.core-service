package um.tesoreria.core.hexagonal.contable.asientoIngreso.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoAsiento;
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
        useCase.saveAll(lineas.stream().map(JpaChequeraPagoAsientoEscrituraRepositoryAdapter::asiento).toList());
    }

    @Override
    public void flush() {
        useCase.flush();
    }

    private static ChequeraPagoAsiento asiento(LineaChequeraPagoAsiento linea) {
        PagoIngreso pago = linea.pago();
        return ChequeraPagoAsiento.builder()
                .chequeraPagoId(pago.getChequeraPagoId())
                .chequeraPagoReemplazoId(pago.getChequeraPagoReemplazoId())
                .tipoPagoId(pago.getTipoPagoId())
                .fecha(pago.getFecha())
                .facultadId(pago.getFacultadId())
                .tipoChequeraId(pago.getTipoChequeraId())
                .chequeraSerieId(pago.getChequeraSerieId())
                .productoId(pago.getProductoId())
                .alternativaId(pago.getAlternativaId())
                .cuotaId(pago.getCuotaId())
                .orden(pago.getOrden())
                .item(linea.item())
                .cuenta(linea.cuenta())
                .debita(linea.debita())
                .importe(linea.importe())
                .build();
    }

}
