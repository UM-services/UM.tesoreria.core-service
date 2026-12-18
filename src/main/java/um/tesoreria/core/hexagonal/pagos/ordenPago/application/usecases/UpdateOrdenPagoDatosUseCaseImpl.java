package um.tesoreria.core.hexagonal.pagos.ordenPago.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.exception.OrdenPagoException;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.exception.OrdenPagoValidacionException;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoDatos;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoResumen;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.in.UpdateOrdenPagoDatosUseCase;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out.OrdenPagoConsultaRepository;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out.OrdenPagoSedePort;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Edición del beneficiario y el concepto de una orden de pago (botones "Editar Beneficiario" y
 * "Editar Concepto" del legacy). Sólo cambia esas dos columnas de `movprov`: ni asientos, ni
 * valores, ni importes. Como en el legacy, un usuario de sede no puede editar.
 */
@Component
@RequiredArgsConstructor
public class UpdateOrdenPagoDatosUseCaseImpl implements UpdateOrdenPagoDatosUseCase {

    static final int MAX_BENEFICIARIO = 128;
    static final int MAX_CONCEPTO = 300;

    private final OrdenPagoConsultaRepository repository;
    private final OrdenPagoSedePort sedePort;

    @Override
    @Transactional
    public OrdenPagoResumen updateDatos(Long proveedorMovimientoId, OrdenPagoDatos datos, Long userId) {
        sedePort.validarAlcanceGlobal(userId);
        OrdenPagoDatos normalizados = validar(datos);
        repository.findOrdenPago(proveedorMovimientoId)
                .orElseThrow(() -> new OrdenPagoException(proveedorMovimientoId));
        return repository.updateDatos(proveedorMovimientoId, normalizados);
    }

    private OrdenPagoDatos validar(OrdenPagoDatos datos) {
        String beneficiario = datos == null || datos.nombreBeneficiario() == null ? "" : datos.nombreBeneficiario().trim();
        String concepto = datos == null || datos.concepto() == null ? "" : datos.concepto().trim();
        List<String> errores = new ArrayList<>();
        if (beneficiario.isEmpty()) {
            errores.add("El beneficiario es obligatorio");
        } else if (beneficiario.length() > MAX_BENEFICIARIO) {
            errores.add("El beneficiario no puede superar " + MAX_BENEFICIARIO + " caracteres");
        } else if (!esLatino(beneficiario)) {
            errores.add("El beneficiario tiene caracteres no admitidos");
        }
        if (concepto.isEmpty()) {
            errores.add("El concepto es obligatorio");
        } else if (concepto.length() > MAX_CONCEPTO) {
            errores.add("El concepto no puede superar " + MAX_CONCEPTO + " caracteres");
        } else if (!esLatino(concepto)) {
            errores.add("El concepto tiene caracteres no admitidos");
        }
        if (!errores.isEmpty()) {
            throw new OrdenPagoValidacionException(errores);
        }
        return new OrdenPagoDatos(beneficiario, concepto);
    }

    /**
     * Las columnas son `varchar` latin1: un carácter fuera de ISO-8859-1 (un emoji, por ejemplo)
     * rompe el `UPDATE` en MySQL, así que se rechaza con un mensaje claro en lugar de un 500.
     */
    private static boolean esLatino(String valor) {
        return StandardCharsets.ISO_8859_1.newEncoder().canEncode(valor);
    }
}
