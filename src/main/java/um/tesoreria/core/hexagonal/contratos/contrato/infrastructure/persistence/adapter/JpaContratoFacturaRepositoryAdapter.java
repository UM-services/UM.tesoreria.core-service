package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoFactura;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.out.ContratoFacturaRepository;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.mapper.ContratoFacturaMapper;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.repository.JpaContratoFacturaRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaContratoFacturaRepositoryAdapter implements ContratoFacturaRepository {
    private final JpaContratoFacturaRepository jpa;
    private final ContratoFacturaMapper mapper;

    @Override public List<ContratoFactura> findAllByPendienteAndContratoIdIn(Byte pendiente, List<Long> ids) {
        return jpa.findAllByPendienteAndContratoIdIn(pendiente, ids).stream().map(mapper::toDomain).toList();
    }
    @Override public List<ContratoFactura> findAllByExcluidoAndContratoIdIn(Byte excluido, List<Long> ids) {
        return jpa.findAllByExcluidoAndContratoIdIn(excluido, ids).stream().map(mapper::toDomain).toList();
    }
    @Override public List<ContratoFactura> findAllByContratoIdOrderByFechaDesc(Long contratoId) {
        return jpa.findAllByContratoIdOrderByFechaDesc(contratoId).stream().map(mapper::toDomain).toList();
    }
    @Override public List<ContratoFactura> findAllByPendiente(Byte pendiente) {
        return jpa.findAllByPendiente(pendiente).stream().map(mapper::toDomain).toList();
    }
    @Override public List<ContratoFactura> findAllByAcreditacionAndEnvio(OffsetDateTime fecha, Integer envio) {
        return jpa.findAllByAcreditacionAndEnvio(fecha, envio).stream().map(mapper::toDomain).toList();
    }
    @Override public Optional<ContratoFactura> findByContratofacturaId(Long id) {
        return jpa.findByContratofacturaId(id).map(mapper::toDomain);
    }
    @Override public Optional<ContratoFactura> findFirstByContratoIdInAndCbuNotOrderByFechaDesc(List<Long> ids,
                                                                                                String cbu) {
        return jpa.findFirstByContratoIdInAndCbuNotOrderByFechaDesc(ids, cbu).map(mapper::toDomain);
    }
    @Override public ContratoFactura save(ContratoFactura factura) {
        return mapper.toDomain(jpa.save(mapper.toEntity(factura)));
    }
    @Override public List<ContratoFactura> saveAll(List<ContratoFactura> facturas) {
        return jpa.saveAll(facturas.stream().map(mapper::toEntity).toList()).stream().map(mapper::toDomain).toList();
    }
    @Override public void deleteByContratofacturaId(Long id) {
        jpa.deleteByContratofacturaId(id);
    }
}
