package um.tesoreria.core.hexagonal.pagos.proveedorPago.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in.SincronizarFechaPagoProveedorUseCase;

@Service("pagosProveedorPagoSincronizacionService")
@RequiredArgsConstructor
public class ProveedorPagoSincronizacionService {

    private final SincronizarFechaPagoProveedorUseCase sincronizarFechaPagoProveedorUseCase;

    public int sincronizarFechaPago() {
        return sincronizarFechaPagoProveedorUseCase.sincronizarFechaPago();
    }
}
