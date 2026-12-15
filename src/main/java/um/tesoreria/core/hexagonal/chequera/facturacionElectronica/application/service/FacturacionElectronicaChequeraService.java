package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DelegacionFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DelegacionFacturacionElectronicaSolicitud;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DetalleFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.in.DeleteDelegacionFacturacionElectronicaUseCase;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.in.EnviarReciboFacturacionElectronicaUseCase;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.in.GenerarRecibosEmitidosUseCase;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.in.GetDetalleFacturacionElectronicaUseCase;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.in.SaveDelegacionFacturacionElectronicaUseCase;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class FacturacionElectronicaChequeraService {

    private final GetDetalleFacturacionElectronicaUseCase getDetalleFacturacionElectronicaUseCase;
    private final SaveDelegacionFacturacionElectronicaUseCase saveDelegacionFacturacionElectronicaUseCase;
    private final DeleteDelegacionFacturacionElectronicaUseCase deleteDelegacionFacturacionElectronicaUseCase;
    private final EnviarReciboFacturacionElectronicaUseCase enviarReciboFacturacionElectronicaUseCase;
    private final GenerarRecibosEmitidosUseCase generarRecibosEmitidosUseCase;

    public DetalleFacturacionElectronica getDetalle(Long userId, Integer facultadId, Integer tipoChequeraId,
                                                     Long chequeraSerieId) {
        return getDetalleFacturacionElectronicaUseCase.get(userId, facultadId, tipoChequeraId, chequeraSerieId);
    }

    public DelegacionFacturacionElectronica saveDelegacion(Long userId, Integer facultadId,
                                                            Integer tipoChequeraId, Long chequeraSerieId,
                                                            DelegacionFacturacionElectronicaSolicitud solicitud) {
        return saveDelegacionFacturacionElectronicaUseCase.save(userId, facultadId, tipoChequeraId,
                chequeraSerieId, solicitud);
    }

    public void deleteDelegacion(Long userId, Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        deleteDelegacionFacturacionElectronicaUseCase.delete(userId, facultadId, tipoChequeraId, chequeraSerieId);
    }

    public String enviarRecibo(Long userId, Long facturacionElectronicaId) {
        return enviarReciboFacturacionElectronicaUseCase.enviar(userId, facturacionElectronicaId);
    }

    public byte[] generarRecibosEmitidos(Long userId, LocalDate fechaDesde, LocalDate fechaHasta) {
        return generarRecibosEmitidosUseCase.generar(userId, fechaDesde, fechaHasta);
    }
}
