package um.tesoreria.core.hexagonal.chequera.envio.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioPublicacion;

import java.math.BigDecimal;

/**
 * Puerta de salida hacia el resto del sistema (chequeras, personas y correo).
 *
 * <p>Anticorrupción del slice: la capa de aplicación no conoce servicios de otros slices ni legacy;
 * el adaptador de infraestructura compone los puertos públicos de chequeras, domicilios y correo.</p>
 */
public interface EnvioChequeraGateway {

    /** Captura/actualiza los correos del domicilio desde la fuente externa de la facultad. */
    Integer capturarCorreos(BigDecimal personaId, Integer documentoId);

    /** Extiende los débitos hasta la última cuota (respeta bajas y vencimientos futuros). */
    void extenderDebito(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    /** Publica el envío de la chequera (bulk + refresco de códigos de barras). */
    EnvioPublicacion enviarChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                    Integer alternativaId, boolean codigoBarras, Long jobId);

    /**
     * Publica el envío individual de la chequera (sin bulk), con copia de informes opcional.
     * Es el camino del reenvío manual: el core ya reactivó la solicitud antes de llamar.
     */
    String enviarChequeraIndividual(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                    Integer alternativaId, boolean copiaInformes, boolean codigoBarras);

    EnvioChequeraSerie findSerieByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    EnvioChequeraSerie findSerieByChequeraId(Long chequeraId);

    void markSerieSent(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    void actualizarBarras(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
}
