package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.Contrato;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.out.ContratoRepository;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.entity.ContratoEntity;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.mapper.ContratoEnricher;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.mapper.ContratoMapper;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.repository.JpaContratoRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaContratoRepositoryAdapter implements ContratoRepository {

    private final JpaContratoRepository jpaContratoRepository;
    private final ContratoMapper contratoMapper;
    private final ContratoEnricher contratoEnricher;

    @Override
    public Contrato create(Contrato contrato) {
        ContratoEntity entity = contratoMapper.toEntity(contrato);
        ContratoEntity savedEntity = jpaContratoRepository.save(entity);
        return contratoMapper.toDomainModel(savedEntity);
    }

    @Override
    public Optional<Contrato> findById(Long id) {
        return jpaContratoRepository.findByContratoId(id)
                .map(contratoMapper::toDomainModel)
                .map(contratoEnricher::enrich);
    }

    @Override
    public List<Contrato> findAllByFacultad(Integer facultadId, Integer geograficaId) {
        List<Contrato> contratos = jpaContratoRepository.findAllByFacultadIdAndGeograficaId(facultadId, geograficaId)
                .stream()
                .map(contratoMapper::toDomainModel)
                .collect(Collectors.toList());
        return contratoEnricher.enrich(contratos);
    }

    @Override
    public List<Contrato> findAllAjustable(OffsetDateTime referencia) {
        List<Contrato> contratos = jpaContratoRepository
                .findAllByAjusteAndHastaGreaterThanEqual((byte) 1, referencia).stream()
                .map(contratoMapper::toDomainModel)
                .collect(Collectors.toList());
        return contratoEnricher.enrich(contratos);
    }

    @Override
    public List<Contrato> findAllVigente(OffsetDateTime referencia) {
        List<Contrato> contratos = jpaContratoRepository.findAllByHastaGreaterThanEqual(referencia).stream()
                .map(contratoMapper::toDomainModel)
                .collect(Collectors.toList());
        return contratoEnricher.enrich(contratos);
    }

    @Override
    public List<Contrato> findAllByPersona(BigDecimal personaId, Integer documentoId) {
        List<Contrato> contratos = jpaContratoRepository
                .findAllByPersonaIdAndDocumentoIdOrderByDesdeDesc(personaId, documentoId).stream()
                .map(contratoMapper::toDomainModel)
                .collect(Collectors.toList());
        return contratoEnricher.enrich(contratos);
    }

    @Override
    public Optional<Contrato> update(Long id, Contrato contrato) {
        return jpaContratoRepository.findByContratoId(id).map(existing -> {
            // Merge: un campo nulo en el request conserva el valor vigente. Evita que un PUT
            // parcial blanquee importes, letras o el flag de ajuste (ver PLANIFICACION_CONTRATADOS.md).
            Contrato merged = merge(contratoMapper.toDomainModel(existing), contrato);
            ContratoEntity entity = contratoMapper.toEntity(merged);
            entity.setContratoId(id);
            return contratoMapper.toDomainModel(jpaContratoRepository.save(entity));
        });
    }

    private static Contrato merge(Contrato actual, Contrato cambio) {
        return Contrato.builder()
                .contratoId(actual.getContratoId())
                .personaId(cambio.getPersonaId() != null ? cambio.getPersonaId() : actual.getPersonaId())
                .documentoId(cambio.getDocumentoId() != null ? cambio.getDocumentoId() : actual.getDocumentoId())
                .desde(cambio.getDesde() != null ? cambio.getDesde() : actual.getDesde())
                .facultadId(cambio.getFacultadId() != null ? cambio.getFacultadId() : actual.getFacultadId())
                .planId(cambio.getPlanId() != null ? cambio.getPlanId() : actual.getPlanId())
                .materiaId(cambio.getMateriaId() != null ? cambio.getMateriaId() : actual.getMateriaId())
                .geograficaId(cambio.getGeograficaId() != null ? cambio.getGeograficaId() : actual.getGeograficaId())
                .cargoMateriaId(cambio.getCargoMateriaId() != null ? cambio.getCargoMateriaId() : actual.getCargoMateriaId())
                .primerVencimiento(cambio.getPrimerVencimiento() != null ? cambio.getPrimerVencimiento()
                        : actual.getPrimerVencimiento())
                .cargo(cambio.getCargo() != null ? cambio.getCargo() : actual.getCargo())
                .montoFijo(cambio.getMontoFijo() != null ? cambio.getMontoFijo() : actual.getMontoFijo())
                .canonMensual(cambio.getCanonMensual() != null ? cambio.getCanonMensual() : actual.getCanonMensual())
                .canonMensualSinAjuste(cambio.getCanonMensualSinAjuste() != null ? cambio.getCanonMensualSinAjuste()
                        : actual.getCanonMensualSinAjuste())
                .hasta(cambio.getHasta() != null ? cambio.getHasta() : actual.getHasta())
                .canonMensualLetras(cambio.getCanonMensualLetras() != null ? cambio.getCanonMensualLetras()
                        : actual.getCanonMensualLetras())
                .canonTotal(cambio.getCanonTotal() != null ? cambio.getCanonTotal() : actual.getCanonTotal())
                .canonTotalLetras(cambio.getCanonTotalLetras() != null ? cambio.getCanonTotalLetras()
                        : actual.getCanonTotalLetras())
                .meses(cambio.getMeses() != null ? cambio.getMeses() : actual.getMeses())
                .mesesLetras(cambio.getMesesLetras() != null ? cambio.getMesesLetras() : actual.getMesesLetras())
                .ajuste(cambio.getAjuste() != null ? cambio.getAjuste() : actual.getAjuste())
                .build();
    }

    @Override
    public List<Contrato> saveAll(List<Contrato> contratos) {
        List<ContratoEntity> entities = contratos.stream()
                .map(contratoMapper::toEntity)
                .collect(Collectors.toList());
        List<ContratoEntity> savedEntities = jpaContratoRepository.saveAll(entities);
        return savedEntities.stream()
                .map(contratoMapper::toDomainModel)
                .collect(Collectors.toList());
    }

    @Override
    public boolean deleteById(Long id) {
        if (jpaContratoRepository.existsByContratoId(id)) {
            jpaContratoRepository.deleteByContratoId(id);
            return true;
        }
        return false;
    }
}
