package um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.in;

import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoEnvioResumen;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoFactura;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public interface ContratoFacturaUseCase {
    List<ContratoFactura> findAllPendienteByFacultad(Integer facultadId, Integer geograficaId);
    List<ContratoFactura> findAllPendienteByPersona(BigDecimal personaId, Integer documentoId);
    List<ContratoFactura> findAllExcluidoByPersona(BigDecimal personaId, Integer documentoId);
    List<ContratoFactura> findAllByContrato(Long contratoId);
    List<ContratoFactura> findAllPendiente();
    List<ContratoEnvioResumen> findAllEnvios(OffsetDateTime desde, OffsetDateTime hasta);
    List<ContratoFactura> findAllByEnvio(OffsetDateTime fecha, Integer envio);
    ContratoFactura findByContratofacturaId(Long contratofacturaId);
    ContratoFactura findLastByPersona(BigDecimal personaId, Integer documentoId);
    ContratoFactura add(ContratoFactura contratofactura);
    ContratoFactura update(ContratoFactura newcontratofactura, Long contratofacturaId);
    List<ContratoFactura> saveAll(List<ContratoFactura> facturas);
    void deleteByContratofacturaId(Long contratofacturaId);

    ContratoFactura addFactura(Long contratoId, Integer comprobanteId, Integer prefijo, Long numerocomprobante,
                               OffsetDateTime fecha, BigDecimal importe, Byte pendiente, Byte excluido,
                               OffsetDateTime acreditacion, Integer envio, String cbu);
    void anularEnvio(OffsetDateTime fecha, Integer envio);
    void acreditarFacturas(List<Long> contratofacturaIds, OffsetDateTime fecha, Integer envio, String cbu);
}
