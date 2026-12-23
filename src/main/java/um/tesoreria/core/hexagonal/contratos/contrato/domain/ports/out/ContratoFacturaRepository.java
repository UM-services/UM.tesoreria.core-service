package um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.out;

import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoFactura;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface ContratoFacturaRepository {
    List<ContratoFactura> findAllByPendienteAndContratoIdIn(Byte pendiente, List<Long> contratoIds);
    List<ContratoFactura> findAllByExcluidoAndContratoIdIn(Byte excluido, List<Long> contratoIds);
    List<ContratoFactura> findAllByContratoIdOrderByFechaDesc(Long contratoId);
    List<ContratoFactura> findAllByPendiente(Byte pendiente);
    List<ContratoFactura> findAllByAcreditacionAndEnvio(OffsetDateTime fecha, Integer envio);
    Optional<ContratoFactura> findByContratofacturaId(Long contratofacturaId);
    Optional<ContratoFactura> findFirstByContratoIdInAndCbuNotOrderByFechaDesc(List<Long> contratoIds, String cbu);
    ContratoFactura save(ContratoFactura factura);
    List<ContratoFactura> saveAll(List<ContratoFactura> facturas);
    void deleteByContratofacturaId(Long contratofacturaId);
}
