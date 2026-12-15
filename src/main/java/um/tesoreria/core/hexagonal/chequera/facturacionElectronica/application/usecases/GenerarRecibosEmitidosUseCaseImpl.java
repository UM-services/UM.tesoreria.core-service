package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception.FacturacionElectronicaChequeraException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.in.GenerarRecibosEmitidosUseCase;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.RecibosEmitidosReportPort;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.SedeAccessPort;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class GenerarRecibosEmitidosUseCaseImpl implements GenerarRecibosEmitidosUseCase {

    private final SedeAccessPort sedeAccessPort;
    private final RecibosEmitidosReportPort reportPort;

    @Override
    public byte[] generar(Long userId, LocalDate fechaDesde, LocalDate fechaHasta) {
        sedeAccessPort.validarAlcanceGlobal(userId);
        if (fechaDesde == null || fechaHasta == null) {
            throw new FacturacionElectronicaChequeraException("Debe indicar fechaDesde y fechaHasta");
        }
        return reportPort.generar(fechaDesde, fechaHasta);
    }
}
