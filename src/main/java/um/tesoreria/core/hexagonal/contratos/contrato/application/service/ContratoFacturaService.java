package um.tesoreria.core.hexagonal.contratos.contrato.application.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.contratos.contrato.application.exception.ContratoFacturaException;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoEnvioResumen;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoFactura;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.in.ContratoFacturaUseCase;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.out.ContratoEnvioRepository;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.out.ContratoFacturaRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ContratoFacturaService implements ContratoFacturaUseCase {

    private final ContratoFacturaRepository repository;
    private final ContratoEnvioRepository envioRepository;
    private final ContratoService contratoService;

    @Override
    public List<ContratoFactura> findAllPendienteByFacultad(Integer facultadId, Integer geograficaId) {
        List<Long> ids = contratoService.getContratosByFacultad(facultadId, geograficaId).stream()
                .map(contrato -> contrato.getContratoId()).collect(Collectors.toList());
        return repository.findAllByPendienteAndContratoIdIn((byte) 1, ids);
    }

    @Override
    public List<ContratoFactura> findAllPendienteByPersona(BigDecimal personaId, Integer documentoId) {
        List<Long> ids = contratoService.getContratosByPersona(personaId, documentoId).stream()
                .map(contrato -> contrato.getContratoId()).collect(Collectors.toList());
        return repository.findAllByPendienteAndContratoIdIn((byte) 1, ids);
    }

    @Override
    public List<ContratoFactura> findAllExcluidoByPersona(BigDecimal personaId, Integer documentoId) {
        List<Long> ids = contratoService.getContratosByPersona(personaId, documentoId).stream()
                .map(contrato -> contrato.getContratoId()).collect(Collectors.toList());
        return repository.findAllByExcluidoAndContratoIdIn((byte) 1, ids);
    }

    @Override
    public List<ContratoFactura> findAllByContrato(Long contratoId) {
        return repository.findAllByContratoIdOrderByFechaDesc(contratoId);
    }

    @Override
    public List<ContratoFactura> findAllPendiente() {
        return repository.findAllByPendiente((byte) 1);
    }

    @Override
    public List<ContratoEnvioResumen> findAllEnvios(OffsetDateTime desde, OffsetDateTime hasta) {
        return envioRepository.findResumen(desde, hasta);
    }

    @Override
    public List<ContratoFactura> findAllByEnvio(OffsetDateTime fecha, Integer envio) {
        return repository.findAllByAcreditacionAndEnvio(fecha, envio);
    }

    @Override
    public ContratoFactura findByContratofacturaId(Long contratofacturaId) {
        return repository.findByContratofacturaId(contratofacturaId)
                .orElseThrow(() -> new ContratoFacturaException(contratofacturaId));
    }

    @Override
    public ContratoFactura findLastByPersona(BigDecimal personaId, Integer documentoId) {
        List<Long> contratoIds = contratoService.getContratosByPersona(personaId, documentoId).stream()
                .map(contrato -> contrato.getContratoId()).collect(Collectors.toList());
        return repository.findFirstByContratoIdInAndCbuNotOrderByFechaDesc(contratoIds, "")
                .orElseThrow(() -> new ContratoFacturaException(personaId, documentoId));
    }

    @Override
    public ContratoFactura add(ContratoFactura contratofactura) {
        return repository.save(contratofactura);
    }

    @Override
    public ContratoFactura update(ContratoFactura newcontratofactura, Long contratofacturaId) {
        return repository.findByContratofacturaId(contratofacturaId).map(contratofactura -> {
            ContratoFactura actualizada = ContratoFactura.builder()
                    .contratofacturaId(contratofacturaId)
                    .contratoId(newcontratofactura.getContratoId())
                    .comprobanteId(newcontratofactura.getComprobanteId())
                    .prefijo(newcontratofactura.getPrefijo())
                    .numerocomprobante(newcontratofactura.getNumerocomprobante())
                    .fecha(newcontratofactura.getFecha())
                    .importe(newcontratofactura.getImporte())
                    .pendiente(newcontratofactura.getPendiente())
                    .excluido(newcontratofactura.getExcluido())
                    .acreditacion(newcontratofactura.getAcreditacion())
                    .envio(newcontratofactura.getEnvio())
                    .cbu(newcontratofactura.getCbu())
                    .created(contratofactura.getCreated()).updated(contratofactura.getUpdated())
                    .build();
            return repository.save(actualizada);
        }).orElseThrow(() -> new ContratoFacturaException(contratofacturaId));
    }

    @Override
    public List<ContratoFactura> saveAll(List<ContratoFactura> facturas) {
        return repository.saveAll(facturas);
    }

    @Override
    @Transactional
    public void deleteByContratofacturaId(Long contratofacturaId) {
        repository.deleteByContratofacturaId(contratofacturaId);
    }

    @Override
    public ContratoFactura addFactura(Long contratoId, Integer comprobanteId, Integer prefijo, Long numerocomprobante,
                                      OffsetDateTime fecha, BigDecimal importe, Byte pendiente, Byte excluido,
                                      OffsetDateTime acreditacion, Integer envio, String cbu) {
        return repository.save(ContratoFactura.builder()
                .contratoId(contratoId).comprobanteId(comprobanteId)
                .prefijo(prefijo == null ? 0 : prefijo).numerocomprobante(numerocomprobante)
                .fecha(fecha).importe(importe == null ? BigDecimal.ZERO : importe)
                .pendiente(pendiente == null ? (byte) 0 : pendiente)
                .excluido(excluido == null ? (byte) 0 : excluido)
                .acreditacion(acreditacion).envio(envio == null ? 0 : envio)
                .cbu(cbu == null ? "" : cbu).build());
    }

    @Override
    @Transactional
    public void anularEnvio(OffsetDateTime fecha, Integer envio) {
        List<ContratoFactura> facturas = repository.findAllByAcreditacionAndEnvio(fecha, envio);
        for (ContratoFactura factura : facturas) {
            factura.setPendiente((byte) 1);
            factura.setAcreditacion(null);
            factura.setEnvio(0);
        }
        repository.saveAll(facturas);
    }

    @Override
    @Transactional
    public void acreditarFacturas(List<Long> contratofacturaIds, OffsetDateTime fecha, Integer envio, String cbu) {
        List<ContratoFactura> facturas = contratofacturaIds.stream()
                .map(this::findByContratofacturaId).toList();
        for (ContratoFactura factura : facturas) {
            factura.setPendiente((byte) 0);
            factura.setAcreditacion(fecha);
            factura.setEnvio(envio);
            factura.setCbu(cbu);
        }
        repository.saveAll(facturas);
    }
}
