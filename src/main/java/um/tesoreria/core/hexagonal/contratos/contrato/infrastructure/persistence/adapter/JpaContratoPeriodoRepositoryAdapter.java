package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoPeriodo;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.out.ContratoPeriodoRepository;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.mapper.ContratoPeriodoMapper;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.repository.JpaContratoPeriodoRepository;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaContratoPeriodoRepositoryAdapter implements ContratoPeriodoRepository {
    private final JpaContratoPeriodoRepository jpa;
    private final ContratoPeriodoMapper mapper;

    @Override public List<ContratoPeriodo> findAllByContratoId(Long contratoId) {
        return jpa.findAllByContratoId(contratoId).stream().map(mapper::toDomain).toList();
    }
    @Override public List<ContratoPeriodo> findAllByContratoFacturaId(Long id) {
        return jpa.findAllByContratoFacturaId(id).stream().map(mapper::toDomain).toList();
    }
    @Override public List<ContratoPeriodo> findAllByContratoIdAndContratoFacturaIdIsNullAndContratoChequeIdIsNull(
            Long contratoId) {
        return jpa.findAllByContratoIdAndContratoFacturaIdIsNullAndContratoChequeIdIsNull(contratoId).stream()
                .map(mapper::toDomain).toList();
    }
    @Override public List<ContratoPeriodo> findAllByContratoIdAndMarcaTemporal(Long contratoId, Byte marca) {
        return jpa.findAllByContratoIdAndMarcaTemporal(contratoId, marca).stream().map(mapper::toDomain).toList();
    }
    @Override public List<ContratoPeriodo> findAllByAnhoAndMes(Integer anho, Integer mes) {
        return jpa.findAllByAnhoAndMes(anho, mes).stream().map(mapper::toDomain).toList();
    }
    @Override public Optional<ContratoPeriodo> findByContratoIdAndAnhoAndMes(Long id, Integer anho, Integer mes) {
        return jpa.findByContratoIdAndAnhoAndMes(id, anho, mes).map(mapper::toDomain);
    }
    @Override public Optional<ContratoPeriodo> findByContratoPeriodoId(Long id) {
        return jpa.findByContratoPeriodoId(id).map(mapper::toDomain);
    }
    @Override public ContratoPeriodo save(ContratoPeriodo periodo) {
        return mapper.toDomain(jpa.save(mapper.toEntity(periodo)));
    }
    @Override public List<ContratoPeriodo> saveAll(List<ContratoPeriodo> periodos) {
        return jpa.saveAll(periodos.stream().map(mapper::toEntity).toList()).stream().map(mapper::toDomain).toList();
    }
    @Override public void deleteByContratoPeriodoId(Long id) {
        jpa.deleteByContratoPeriodoId(id);
    }
}
