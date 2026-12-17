package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.EnvioFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.EstadoEnvioFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.ResumenEnvioFacturacion;

import java.time.OffsetDateTime;
import java.util.List;

public interface EnvioFacturacionRepository {

    void crearPendientes(List<Long> facturacionElectronicaIds);

    List<EnvioFacturacion> reclamar(int lote, long leaseSegundos, OffsetDateTime ahora);

    EnvioFacturacion registrarResultado(Long facturacionElectronicaId, String leaseToken,
                                        EstadoEnvioFacturacion estado, String errorCodigo,
                                        String errorMensaje, OffsetDateTime proximoIntento,
                                        OffsetDateTime ahora);

    EnvioFacturacion reenviar(Long facturacionElectronicaId, OffsetDateTime ahora);

    List<EnvioFacturacion> findByFacturacionElectronicaIds(List<Long> facturacionElectronicaIds);

    ResumenEnvioFacturacion resumen();
}
