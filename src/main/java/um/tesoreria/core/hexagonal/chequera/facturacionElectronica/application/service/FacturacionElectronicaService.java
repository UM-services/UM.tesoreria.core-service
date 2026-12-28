package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception.FacturacionElectronicaException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.FacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.in.FacturacionElectronicaReportUseCase;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.FacturacionElectronicaEnvioPort;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.FacturacionElectronicaLoteAuditoriaPort;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.FacturacionElectronicaRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class FacturacionElectronicaService implements FacturacionElectronicaReportUseCase {

    /** Tope por request del alta masiva; el facturador parte sus lotes en chunks de este tamaño. */
    public static final int MAX_LOTE = 500;

    private final FacturacionElectronicaRepository repository;
    private final FacturacionElectronicaLoteAuditoriaPort auditoriaPort;
    private final FacturacionElectronicaEnvioPort envioPort;

    public List<FacturacionElectronica> findAllByPeriodo(OffsetDateTime fechaDesde, OffsetDateTime fechaHasta) {
        return repository.findAllByFechaReciboBetween(fechaDesde, fechaHasta);
    }

    public List<FacturacionElectronica> findAllByChequeraPagoIds(List<Long> chequeraPagoIds) {
        return repository.findAllByChequeraPagoIdIn(chequeraPagoIds);
    }

    @Transactional
    public List<FacturacionElectronica> addAll(List<FacturacionElectronica> facturaciones) {
        if (facturaciones == null || facturaciones.isEmpty()) {
            return List.of();
        }
        if (facturaciones.size() > MAX_LOTE) {
            throw new IllegalArgumentException("El lote no puede superar " + MAX_LOTE + " facturas");
        }
        return auditoriaPort.ejecutarEnLote("facturacion-electronica-lote", () -> {
            var guardadas = repository.saveAll(facturaciones);
            envioPort.crearPendientes(guardadas.stream()
                    .map(FacturacionElectronica::getFacturacionElectronicaId)
                    .filter(Objects::nonNull)
                    .toList());
            return guardadas;
        });
    }

    public boolean existsByChequeraPagoId(Long chequeraPagoId) {
        return repository.existsByChequeraPagoId(chequeraPagoId);
    }

    public FacturacionElectronica findByFacturacionElectronicaId(Long facturacionElectronicaId) {
        return repository.findByFacturacionElectronicaId(facturacionElectronicaId)
                .orElseThrow(() -> new FacturacionElectronicaException("facturacionElectronicaId",
                        facturacionElectronicaId));
    }

    public Optional<FacturacionElectronica> findOptionalByChequeraPagoId(Long chequeraPagoId) {
        return repository.findByChequeraPagoId(chequeraPagoId);
    }

    public FacturacionElectronica findByChequeraPagoId(Long chequeraPagoId) {
        return repository.findByChequeraPagoId(chequeraPagoId)
                .orElseThrow(() -> new FacturacionElectronicaException("chequeraPagoId", chequeraPagoId));
    }

    @Transactional
    public FacturacionElectronica add(FacturacionElectronica facturacionElectronica) {
        FacturacionElectronica guardada = repository.save(facturacionElectronica);
        if (guardada.getFacturacionElectronicaId() != null) {
            envioPort.crearPendientes(List.of(guardada.getFacturacionElectronicaId()));
        }
        return guardada;
    }

    public FacturacionElectronica update(FacturacionElectronica newFacturacionElectronica,
                                         Long facturacionElectronicaId) {
        FacturacionElectronica existing = findByFacturacionElectronicaId(facturacionElectronicaId);
        FacturacionElectronica updated = FacturacionElectronica.builder()
                .facturacionElectronicaId(facturacionElectronicaId)
                .chequeraPagoId(newFacturacionElectronica.getChequeraPagoId())
                .comprobanteId(newFacturacionElectronica.getComprobanteId())
                .numeroComprobante(newFacturacionElectronica.getNumeroComprobante())
                .personaId(newFacturacionElectronica.getPersonaId())
                .tipoDocumento(newFacturacionElectronica.getTipoDocumento())
                .apellido(newFacturacionElectronica.getApellido())
                .nombre(newFacturacionElectronica.getNombre())
                .cuit(newFacturacionElectronica.getCuit())
                .condicionIva(newFacturacionElectronica.getCondicionIva())
                .importe(newFacturacionElectronica.getImporte())
                .cae(newFacturacionElectronica.getCae())
                .fechaRecibo(newFacturacionElectronica.getFechaRecibo())
                .fechaVencimientoCae(newFacturacionElectronica.getFechaVencimientoCae())
                .created(existing.getCreated())
                .updated(existing.getUpdated())
                .build();
        return repository.save(updated);
    }

    public Optional<Long> findUltimoNumeroComprobante(Integer comprobanteId) {
        return repository
                .findTopByComprobanteIdAndNumeroComprobanteIsNotNullOrderByNumeroComprobanteDesc(comprobanteId)
                .map(FacturacionElectronica::getNumeroComprobante);
    }
}
