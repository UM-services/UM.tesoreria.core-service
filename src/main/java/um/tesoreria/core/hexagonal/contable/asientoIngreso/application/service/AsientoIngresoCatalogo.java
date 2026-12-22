package um.tesoreria.core.hexagonal.contable.asientoIngreso.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.TipoChequeraResumen;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.out.AsientoIngresoGateway;

/**
 * Resuelve los nombres que el legacy mostraba en la grilla de faltantes y en el combo de tipos de
 * pago. Es tolerante: si un catálogo no encuentra el id devuelve {@code null} y la fila se muestra
 * con el id, sin romper el asiento.
 */
@Component
@RequiredArgsConstructor
public class AsientoIngresoCatalogo {

    private final AsientoIngresoGateway gateway;

    public String facultadNombre(Integer facultadId) {
        return facultadId == null ? null : seguro(() -> gateway.facultadNombre(facultadId));
    }

    public String lectivoNombre(Integer lectivoId) {
        return lectivoId == null || lectivoId == 0 ? null : seguro(() -> gateway.lectivoNombre(lectivoId));
    }

    public TipoChequeraResumen tipoChequera(Integer tipoChequeraId) {
        if (tipoChequeraId == null) {
            return null;
        }
        return seguro(() -> gateway.tipoChequera(tipoChequeraId));
    }

    public String productoNombre(Integer productoId) {
        return productoId == null ? null : seguro(() -> gateway.productoNombre(productoId));
    }

    public String geograficaNombre(Integer geograficaId) {
        if (geograficaId == null) {
            return null;
        }
        return gateway.geograficaNombre(geograficaId);
    }

    public String tipoPagoNombre(Integer tipoPagoId) {
        if (tipoPagoId == null) {
            return null;
        }
        return gateway.findTiposPago().stream()
                .filter(tipo -> tipoPagoId.equals(tipo.tipoPagoId()))
                .map(tipo -> tipo.nombre())
                .findFirst()
                .orElse(null);
    }

    private static <T> T seguro(java.util.function.Supplier<T> supplier) {
        try {
            return supplier.get();
        } catch (RuntimeException e) {
            return null;
        }
    }

}
