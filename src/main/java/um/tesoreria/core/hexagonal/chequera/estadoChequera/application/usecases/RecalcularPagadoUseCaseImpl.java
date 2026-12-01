package um.tesoreria.core.hexagonal.chequera.estadoChequera.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.application.service.ChequeraPagoService;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPago;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.ports.in.RecalcularPagadoUseCase;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Paridad con {@code clsCtlChequera.recalculatePago}: por cada pago registrado se
 * vuelve a ejecutar el marcado de la cuota, que recalcula {@code pagado} y los
 * totales del producto/alternativa.
 *
 * <p>El legacy invoca el marcado una vez por pago; acá se agrupa por cuota porque
 * el resultado es idempotente y evita repetir el recálculo de totales.</p>
 */
@Component
@RequiredArgsConstructor
public class RecalcularPagadoUseCaseImpl implements RecalcularPagadoUseCase {

    private final ChequeraPagoService chequeraPagoService;

    @Override
    @Transactional
    public int recalcular(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        List<ChequeraPago> pagos = chequeraPagoService.findAllByChequera(facultadId, tipoChequeraId,
                chequeraSerieId);
        Set<String> cuotas = new LinkedHashSet<>();
        for (ChequeraPago pago : pagos) {
            String clave = pago.getProductoId() + "/" + pago.getAlternativaId() + "/" + pago.getCuotaId();
            if (!cuotas.add(clave)) {
                continue;
            }
            chequeraPagoService.marcarPago(facultadId, tipoChequeraId, chequeraSerieId,
                    pago.getProductoId(), pago.getAlternativaId(), pago.getCuotaId());
        }
        return cuotas.size();
    }
}
