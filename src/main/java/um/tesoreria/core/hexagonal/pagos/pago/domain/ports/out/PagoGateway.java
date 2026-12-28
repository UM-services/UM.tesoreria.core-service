package um.tesoreria.core.hexagonal.pagos.pago.domain.ports.out;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface PagoGateway {

    List<PagoData> findPagosByTipoPagoAndFechaAcreditacion(Integer tipoPagoId, OffsetDateTime fecha);

    List<PagoData> findPagosByTipoPagoAndFechaPago(Integer tipoPagoId, OffsetDateTime fecha);

    List<ReemplazoData> findReemplazosByTipoPagoAndFechaAcreditacion(Integer tipoPagoId, OffsetDateTime fecha);

    List<AsientoData> findAsientosByTipoPagoAndFecha(Integer tipoPagoId, OffsetDateTime fecha);

    MercadoPagoContextData findMercadoPagoContext(Long mercadoPagoContextId);

    void updateMercadoPagoContextChequeraPago(Long mercadoPagoContextId, Long chequeraPagoId);

    ChequeraCuotaData findChequeraCuota(Long chequeraCuotaId);

    Optional<PagoData> findPagoByIdMercadoPago(String idMercadoPago);

    Integer nextOrden(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                      Integer productoId, Integer alternativaId, Integer cuotaId);

    PagoData createPago(PagoCreateData request);

    void marcarPago(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                    Integer productoId, Integer alternativaId, Integer cuotaId);

    record PagoData(
            Long chequeraPagoId,
            Long chequeraCuotaId,
            Integer facultadId,
            Integer tipoChequeraId,
            Long chequeraSerieId,
            Integer productoId,
            Integer alternativaId,
            Integer cuotaId,
            Integer orden,
            Integer mes,
            Integer anho,
            OffsetDateTime fecha,
            OffsetDateTime acreditacion,
            BigDecimal importe,
            String path,
            String archivo,
            String observaciones,
            Long archivoBancoId,
            Long archivoBancoIdAcreditacion,
            Integer verificador,
            Integer tipoPagoId,
            String idMercadoPago) {
    }

    record ReemplazoData(
            Long chequeraPagoReemplazoId,
            Integer facultadId,
            Integer tipoChequeraId,
            Long chequeraSerieId,
            Integer productoId,
            Integer alternativaId,
            Integer cuotaId,
            Integer orden,
            OffsetDateTime acreditacion,
            BigDecimal importe,
            Integer tipoPagoId) {
    }

    record AsientoData(OffsetDateTime fecha, BigDecimal cuenta, Byte debita, BigDecimal importe) {
    }

    record MercadoPagoContextData(
            Long mercadoPagoContextId,
            Long chequeraCuotaId,
            String idMercadoPago,
            OffsetDateTime fechaPago,
            OffsetDateTime fechaAcreditacion,
            BigDecimal importePagado) {
    }

    record ChequeraCuotaData(
            Long chequeraCuotaId,
            Integer facultadId,
            Integer tipoChequeraId,
            Long chequeraSerieId,
            Integer productoId,
            Integer alternativaId,
            Integer cuotaId,
            Integer mes,
            Integer anho,
            Byte pagado) {
    }

    record PagoCreateData(
            Long chequeraCuotaId,
            Integer facultadId,
            Integer tipoChequeraId,
            Long chequeraSerieId,
            Integer productoId,
            Integer alternativaId,
            Integer cuotaId,
            Integer orden,
            Integer mes,
            Integer anho,
            OffsetDateTime fecha,
            OffsetDateTime acreditacion,
            BigDecimal importe,
            Integer tipoPagoId,
            String idMercadoPago,
            String archivo) {
    }
}
