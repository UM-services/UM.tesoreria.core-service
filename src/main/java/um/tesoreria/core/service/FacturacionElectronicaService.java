package um.tesoreria.core.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import um.tesoreria.core.audit.AuditBulkScope;
import um.tesoreria.core.audit.AuditBulkService;
import um.tesoreria.core.audit.BulkContext;
import um.tesoreria.core.exception.FacturacionElectronicaException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.ports.out.EnvioFacturacionRepository;
import um.tesoreria.core.model.FacturacionElectronica;
import um.tesoreria.core.repository.FacturacionElectronicaRepository;
import org.springframework.stereotype.Service;
import um.tesoreria.core.util.Jsonifier;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class FacturacionElectronicaService {

    /** Tope por request del alta masiva; el facturador parte sus lotes en chunks de este tamaño. */
    public static final int MAX_LOTE = 500;

    private final FacturacionElectronicaRepository repository;
    private final AuditBulkService auditBulkService;
    private final EnvioFacturacionRepository envioFacturacionRepository;

    public List<FacturacionElectronica> findAllByPeriodo(OffsetDateTime fechaDesde, OffsetDateTime fechaHasta) {
        return repository.findAllByFechaReciboBetween(fechaDesde, fechaHasta, Sort.by("fechaRecibo").ascending().and(Sort.by("facturacionElectronicaId")));
    }

    public List<FacturacionElectronica> findAllByChequeraPagoIds(List<Long> chequeraPagoIds) {
        var facturacionElectronicas = repository.findAllByChequeraPagoIdIn(chequeraPagoIds);
        log.debug("FacturacionElectronicas: {}", Jsonifier.builder(facturacionElectronicas).build());
        return facturacionElectronicas;
    }

    /**
     * Alta masiva de facturas. La emisión en AFIP sigue siendo una por comprobante; lo que
     * cambia acá es la persistencia y la auditoría: una transacción para todo el lote y un
     * único evento {@code SUMMARY/BULK} en lugar de un {@code CHANGE} por factura.
     */
    @Transactional
    public List<FacturacionElectronica> addAll(List<FacturacionElectronica> facturaciones) {
        if (facturaciones == null || facturaciones.isEmpty()) {
            return List.of();
        }
        if (facturaciones.size() > MAX_LOTE) {
            throw new IllegalArgumentException("El lote no puede superar " + MAX_LOTE + " facturas");
        }
        try (AuditBulkScope ignored = auditBulkService.begin(
                BulkContext.of("facturacion-electronica-lote", null, null, null))) {
            var guardadas = repository.saveAll(facturaciones);
            envioFacturacionRepository.crearPendientes(guardadas.stream()
                    .map(FacturacionElectronica::getFacturacionElectronicaId)
                    .filter(java.util.Objects::nonNull)
                    .toList());
            return guardadas;
        }
    }

    public boolean existsByChequeraPagoId(Long chequeraPagoId) {
        return repository.existsByChequeraPagoId(chequeraPagoId);
    }

    public FacturacionElectronica findByFacturacionElectronicaId(Long facturacionElectronicaId) {
        var facturacionElectronica = repository.findByFacturacionElectronicaId(facturacionElectronicaId).orElseThrow(() -> new FacturacionElectronicaException("facturacionElectronicaId", facturacionElectronicaId));
        log.debug("FacturacionElectronica: {}", facturacionElectronica.jsonify());
        return facturacionElectronica;
    }

    public FacturacionElectronica findByChequeraPagoId(Long chequeraPagoId) {
        return repository.findByChequeraPagoId(chequeraPagoId).orElseThrow(() -> new FacturacionElectronicaException("chequeraPagoId", chequeraPagoId));
    }

    @Transactional
    public FacturacionElectronica add(FacturacionElectronica facturacionElectronica) {
        facturacionElectronica = repository.save(facturacionElectronica);
        if (facturacionElectronica.getFacturacionElectronicaId() != null) {
            envioFacturacionRepository.crearPendientes(
                    List.of(facturacionElectronica.getFacturacionElectronicaId()));
        }
        return facturacionElectronica;
    }

    public FacturacionElectronica update(FacturacionElectronica newFacturacionElectronica, Long facturacionElectronicaId) {
        log.debug("Processing FacturacionElectronicaService.update");
        return repository.findByFacturacionElectronicaId(facturacionElectronicaId).map(facturacionElectronica -> {
            facturacionElectronica.setChequeraPagoId(newFacturacionElectronica.getChequeraPagoId());
            facturacionElectronica.setComprobanteId(newFacturacionElectronica.getComprobanteId());
            facturacionElectronica.setNumeroComprobante(newFacturacionElectronica.getNumeroComprobante());
            facturacionElectronica.setPersonaId(newFacturacionElectronica.getPersonaId());
            facturacionElectronica.setTipoDocumento(newFacturacionElectronica.getTipoDocumento());
            facturacionElectronica.setApellido(newFacturacionElectronica.getApellido());
            facturacionElectronica.setNombre(newFacturacionElectronica.getNombre());
            facturacionElectronica.setCuit(newFacturacionElectronica.getCuit());
            facturacionElectronica.setCondicionIva(newFacturacionElectronica.getCondicionIva());
            facturacionElectronica.setImporte(newFacturacionElectronica.getImporte());
            facturacionElectronica.setCae(newFacturacionElectronica.getCae());
            facturacionElectronica.setFechaRecibo(newFacturacionElectronica.getFechaRecibo());
            facturacionElectronica.setFechaVencimientoCae(newFacturacionElectronica.getFechaVencimientoCae());
            facturacionElectronica = repository.save(facturacionElectronica);
            log.debug("FacturacionElectronica -> {}", facturacionElectronica.jsonify());
            return facturacionElectronica;
        }).orElseThrow(() ->new FacturacionElectronicaException("facturacionElectronicaId", facturacionElectronicaId));
    }

}
