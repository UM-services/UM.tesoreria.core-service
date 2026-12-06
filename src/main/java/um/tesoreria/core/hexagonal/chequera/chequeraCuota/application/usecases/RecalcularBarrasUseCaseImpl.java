package um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.exception.ChequeraCuotaException;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.RecalcularBarrasUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.UpdateBarrasUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaRepository;
import um.tesoreria.core.util.CodigoI2of5;

import java.math.BigDecimal;

/**
 * Recalcula el código de barras de una cuota desde sus importes y vencimientos actuales, sin
 * modificar fechas ni importes. Si la cuota tiene datos incoherentes (por ejemplo, 2do
 * vencimiento anterior al 1ro), se rechaza para no "corregir" silenciosamente las fechas.
 */
@Component
@RequiredArgsConstructor
public class RecalcularBarrasUseCaseImpl implements RecalcularBarrasUseCase {

    private final ChequeraCuotaRepository repository;
    private final UpdateBarrasUseCase updateBarrasUseCase;

    @Override
    public ChequeraCuota recalcularBarras(Long chequeraCuotaId) {
        ChequeraCuota cuota = repository.findByChequeraCuotaId(chequeraCuotaId)
                .orElseThrow(() -> new ChequeraCuotaException(chequeraCuotaId));
        validarDatos(cuota);
        String codigoBarras = updateBarrasUseCase.calculateCodigoBarras(cuota);
        cuota.setCodigoBarras(codigoBarras);
        cuota.setI2Of5(CodigoI2of5.codificar(codigoBarras));
        return repository.save(cuota);
    }

    private void validarDatos(ChequeraCuota cuota) {
        if (cuota.getImporte1() == null || cuota.getImporte1().compareTo(BigDecimal.ZERO) <= 0
                || cuota.getVencimiento1() == null || cuota.getVencimiento2() == null
                || cuota.getVencimiento3() == null) {
            throw new IllegalStateException(
                    "La cuota no tiene importe y vencimientos suficientes para calcular el código de barras");
        }
        if (cuota.getVencimiento2().isBefore(cuota.getVencimiento1())) {
            throw new IllegalStateException(
                    "El 2do vencimiento es anterior al 1ro: corregí los vencimientos antes de recalcular");
        }
        if (cuota.getVencimiento3().isBefore(cuota.getVencimiento2())) {
            throw new IllegalStateException(
                    "El 3er vencimiento es anterior al 2do: corregí los vencimientos antes de recalcular");
        }
        if (cuota.getImporte2() != null && cuota.getImporte2().compareTo(cuota.getImporte1()) < 0) {
            throw new IllegalStateException(
                    "El 2do importe es menor que el 1ro: corregí los importes antes de recalcular");
        }
        if (cuota.getImporte3() != null && cuota.getImporte3().compareTo(cuota.getImporte2()) < 0) {
            throw new IllegalStateException(
                    "El 3er importe es menor que el 2do: corregí los importes antes de recalcular");
        }
    }

}
