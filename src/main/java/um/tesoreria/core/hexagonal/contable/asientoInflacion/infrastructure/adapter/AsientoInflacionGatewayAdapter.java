package um.tesoreria.core.hexagonal.contable.asientoInflacion.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.AsientoHeaderUseCase;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.ReservarOrdenContableUseCase;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.application.exception.AsientoInflacionConflictoException;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.application.exception.AsientoInflacionException;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.application.exception.AsientoInflacionException.Codigo;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.CoeficienteInflacionData;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.CuentaMensualInflacion;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.CuentaMovimientoInflacion;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.EjercicioInflacionData;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.ports.out.AsientoInflacionGateway;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.ports.in.CoeficienteInflacionAsientoUseCase;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.CuentaMensualUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.CreateCuentaMovimientoLineaUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.DeleteAsientoUseCase;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in.AsientoInflacionEjercicioUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AsientoInflacionGatewayAdapter implements AsientoInflacionGateway {

    private final AsientoInflacionEjercicioUseCase ejercicioUseCase;
    private final CuentaMensualUseCase cuentaMensualUseCase;
    private final CoeficienteInflacionAsientoUseCase coeficienteUseCase;
    private final ReservarOrdenContableUseCase reservarOrdenContable;
    private final DeleteAsientoUseCase deleteAsientoUseCase;
    private final AsientoHeaderUseCase asientoHeaderUseCase;
    private final CreateCuentaMovimientoLineaUseCase createCuentaMovimientoLineaUseCase;

    @Override
    public EjercicioInflacionData findEjercicio(Integer ejercicioId) {
        try {
            var ejercicio = ejercicioUseCase.getEjercicioById(ejercicioId);
            return new EjercicioInflacionData(ejercicio.getEjercicioId(), ejercicio.getFechaInicio(),
                    ejercicio.getFechaFinal(), ejercicio.getOrdenContableResultado(),
                    ejercicio.getOrdenContableBienesUso(), ejercicio.getBloqueado());
        } catch (RuntimeException e) {
            if ("EjercicioNoEncontradoException".equals(e.getClass().getSimpleName())) {
                throw new AsientoInflacionException(Codigo.EJERCICIO_INEXISTENTE, e.getMessage());
            }
            throw e;
        }
    }

    @Override
    public void updateOrdenContableResultado(Integer ejercicioId, Integer orden) {
        ejercicioUseCase.updateOrdenContableResultado(ejercicioId, orden);
    }

    @Override
    public void updateOrdenContableBienesUso(Integer ejercicioId, Integer orden) {
        ejercicioUseCase.updateOrdenContableBienesUso(ejercicioId, orden);
    }

    @Override
    public List<CuentaMensualInflacion> findIngresosByMes(Integer anho, Integer mes) {
        return cuentaMensualUseCase.findIngresosByMes(anho, mes).stream()
                .map(cuenta -> new CuentaMensualInflacion(cuenta.getCuenta(), cuenta.getNombre(),
                        cuenta.getDebe(), cuenta.getHaber()))
                .toList();
    }

    @Override
    public List<CuentaMensualInflacion> findGastosByMes(Integer anho, Integer mes) {
        return cuentaMensualUseCase.findGastosByMes(anho, mes).stream()
                .map(cuenta -> new CuentaMensualInflacion(cuenta.getCuenta(), cuenta.getNombre(),
                        cuenta.getDebe(), cuenta.getHaber()))
                .toList();
    }

    @Override
    public List<CuentaMensualInflacion> findBienesUsoByMes(Integer anho, Integer mes) {
        return cuentaMensualUseCase.findBienesUsoByMes(anho, mes).stream()
                .map(cuenta -> new CuentaMensualInflacion(cuenta.getCuenta(), cuenta.getNombre(),
                        cuenta.getDebe(), cuenta.getHaber()))
                .toList();
    }

    @Override
    public Optional<CoeficienteInflacionData> findCoeficiente(Integer anho, Integer mes) {
        return coeficienteUseCase.findCoeficiente(anho, mes)
                .map(coeficiente -> new CoeficienteInflacionData(coeficiente.coeficienteinflacionId(),
                        coeficiente.anho(), coeficiente.mes(), coeficiente.coeficiente()));
    }

    @Override
    public void saveCoeficiente(Long coeficienteinflacionId, Integer anho, Integer mes, BigDecimal coeficiente) {
        coeficienteUseCase.saveCoeficiente(coeficienteinflacionId, anho, mes, coeficiente);
    }

    @Override
    public Integer reservarOrdenContable(OffsetDateTime fecha) {
        return reservarOrdenContable.reservar(fecha);
    }

    @Override
    public void eliminarLineasAsiento(OffsetDateTime fecha, Integer orden, Integer comprobanteId) {
        try {
            deleteAsientoUseCase.deleteAsiento(fecha, orden, comprobanteId);
        } catch (RuntimeException e) {
            if ("AsientoConflictoException".equals(e.getClass().getSimpleName())) {
                throw new AsientoInflacionConflictoException(e.getMessage());
            }
            throw e;
        }
    }

    @Override
    public void eliminarCabecera(OffsetDateTime fecha, Integer orden) {
        asientoHeaderUseCase.delete(fecha, orden);
    }

    @Override
    public void guardarCabecera(OffsetDateTime fecha, Integer orden, String vinculo) {
        asientoHeaderUseCase.ensureVinculo(fecha, orden, vinculo);
    }

    @Override
    public void crearLinea(CuentaMovimientoInflacion linea) {
        createCuentaMovimientoLineaUseCase.createLinea(new CreateCuentaMovimientoLineaUseCase.Linea(
                linea.getFechaContable(), linea.getOrdenContable(), linea.getItem(),
                linea.getNumeroCuenta(), linea.getDebita(), linea.getComprobanteId(), linea.getConcepto(),
                linea.getImporte(), null, null, null));
    }
}
