package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.application.exception.AsientoConflictoException;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.CuentaMovimiento;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.DeleteAsientoUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.out.CuentaMovimientoRepository;

import java.text.Normalizer;
import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DeleteAsientoUseCaseImpl implements DeleteAsientoUseCase {

    private static final Integer COMPROBANTE_ASIENTO = 1;

    private final CuentaMovimientoRepository cuentaMovimientoRepository;

    @Override
    public void deleteAsiento(OffsetDateTime fechaContable, Integer ordenContable) {
        List<CuentaMovimiento> lineas = lineas(fechaContable, ordenContable);
        if (lineas.isEmpty()) {
            return;
        }
        Set<Integer> comprobantes = new HashSet<>();
        Set<Long> documentos = new HashSet<>();
        boolean conAsignacion = false;
        boolean sinAsignacion = false;
        for (CuentaMovimiento linea : lineas) {
            comprobantes.add(linea.getComprobanteId());
            documentos.add(linea.getProveedorMovimientoId());
            if (esAsignacion(linea)) {
                conAsignacion = true;
            } else {
                sinAsignacion = true;
            }
        }
        if (comprobantes.size() > 1 || documentos.size() > 1 || (conAsignacion && sinAsignacion)) {
            throw conflicto(fechaContable, ordenContable, "tiene líneas de más de un comprobante");
        }
        borrar(lineas);
    }

    @Override
    public void deleteAsiento(OffsetDateTime fechaContable, Integer ordenContable, Integer comprobanteId) {
        List<CuentaMovimiento> lineas = lineas(fechaContable, ordenContable);
        boolean hayAjenas = lineas.stream()
                .anyMatch(linea -> !Objects.equals(linea.getComprobanteId(), comprobanteId));
        if (hayAjenas) {
            throw conflicto(fechaContable, ordenContable, "tiene líneas de otro comprobante");
        }
        // En un mismo comprobante de factura/OP no pueden convivir un asiento de factura y una
        // asignación de costos: si aparecen ambos, el puntero fue pisado y no se borra nada.
        if (!Objects.equals(comprobanteId, COMPROBANTE_ASIENTO)) {
            boolean conAsignacion = lineas.stream().anyMatch(this::esAsignacion);
            boolean sinAsignacion = lineas.stream().anyMatch(linea -> !esAsignacion(linea));
            if (conAsignacion && sinAsignacion) {
                throw conflicto(fechaContable, ordenContable,
                        "mezcla líneas de factura y de asignación de costos");
            }
        }
        borrar(lineas);
    }

    @Override
    public Optional<String> deleteAsientoComprobante(OffsetDateTime fechaContable, Integer ordenContable,
                                                      Integer comprobanteId) {
        try {
            deleteAsiento(fechaContable, ordenContable, comprobanteId);
            return Optional.empty();
        } catch (AsientoConflictoException e) {
            return Optional.of(e.getMessage());
        }
    }

    private List<CuentaMovimiento> lineas(OffsetDateTime fechaContable, Integer ordenContable) {
        List<CuentaMovimiento> lineas = cuentaMovimientoRepository
                .findAllByFechaContableAndOrdenContableAndItemGreaterThanEqual(fechaContable, ordenContable, 0);
        return lineas == null ? List.of() : lineas;
    }

    private void borrar(List<CuentaMovimiento> lineas) {
        List<Long> ids = lineas.stream()
                .map(CuentaMovimiento::getCuentaMovimientoId)
                .toList();
        if (!ids.isEmpty()) {
            cuentaMovimientoRepository.deleteAllByCuentaMovimientoIdIn(ids);
        }
    }

    private AsientoConflictoException conflicto(OffsetDateTime fechaContable, Integer ordenContable,
                                                String detalle) {
        return new AsientoConflictoException(
                "El asiento " + fechaContable.toLocalDate() + "/" + ordenContable
                        + " " + detalle + "; no se borra nada");
    }

    private boolean esAsignacion(CuentaMovimiento linea) {
        String concepto = linea.getConcepto();
        if (concepto == null) {
            return false;
        }
        String normalizado = Normalizer.normalize(concepto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase();
        return normalizado.contains("asignacion de costos");
    }

}
