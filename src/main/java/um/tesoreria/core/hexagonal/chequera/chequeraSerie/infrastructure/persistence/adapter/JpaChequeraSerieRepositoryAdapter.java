package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieClave;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieOrden;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSeriePage;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSeriePageRequest;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieDeudor;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieReporte;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieLectivo;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraSerieRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity.ChequeraSerieEntity;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.mapper.ChequeraSerieMapper;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.repository.JpaChequeraSerieRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.FacultadSedeChequera;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaChequeraSerieRepositoryAdapter implements ChequeraSerieRepository {

    private final JpaChequeraSerieRepository jpaRepository;
    private final ChequeraSerieMapper mapper;
    private final ChequeraSerieReferenciasResolver referenciasResolver;

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraSerie> findAllByPersonaIdAndDocumentoId(BigDecimal personaId, Integer documentoId,
                                                                 ChequeraSerieOrden orden) {
        return toDomains(jpaRepository.findAllByPersonaIdAndDocumentoId(personaId, documentoId, springSort(orden)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraSerie> findPoliticaByPersonaIdAndDocumentoId(BigDecimal personaId, Integer documentoId) {
        return jpaRepository.findPoliticaByPersonaIdAndDocumentoIdOrderByLectivoIdDesc(personaId, documentoId)
                .stream()
                .map(projection -> ChequeraSerie.builder()
                        .chequeraId(projection.getChequeraId())
                        .facultadId(projection.getFacultadId())
                        .tipoChequeraId(projection.getTipoChequeraId())
                        .chequeraSerieId(projection.getChequeraSerieId())
                        .lectivoId(projection.getLectivoId())
                        .arancelTipoId(projection.getArancelTipoId())
                        .alternativaId(projection.getAlternativaId())
                        .becaPorcentaje(projection.getBecaPorcentaje())
                        .build())
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraSerie> findAllByFacultadIdAndChequeraSerieId(Integer facultadId, Long chequeraSerieId,
                                                                     ChequeraSerieOrden orden) {
        return toDomains(jpaRepository.findAllByFacultadIdAndChequeraSerieId(facultadId, chequeraSerieId,
                springSort(orden)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraSerie> findAllByPersonaIdAndDocumentoIdAndLectivoIdAndFacultadId(BigDecimal personaId,
                                                                                               Integer documentoId, Integer lectivoId, Integer facultadId) {
        return toDomains(jpaRepository.findAllByPersonaIdAndDocumentoIdAndLectivoIdAndFacultadId(personaId, documentoId, lectivoId, facultadId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraSerie> findAllByLectivoIdAndFacultadId(Integer lectivoId, Integer facultadId) {
        return toDomains(jpaRepository.findAllByLectivoIdAndFacultadId(lectivoId, facultadId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraSerieClave> findClavesByLectivoId(Integer lectivoId) {
        return jpaRepository.findClavesByLectivoId(lectivoId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraSerieClave> findClavesByGeograficaId(Integer geograficaId) {
        return jpaRepository.findClavesByGeograficaId(geograficaId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraSerieClave> findClavesByFacultadIdAndLectivoId(Integer facultadId, Integer lectivoId) {
        return jpaRepository.findClavesByFacultadIdAndLectivoId(facultadId, lectivoId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraSerieClave> findClavesByFacultadIdAndLectivoIdAndGeograficaId(Integer facultadId,
                                                                                   Integer lectivoId,
                                                                                   Integer geograficaId) {
        return jpaRepository.findClavesByFacultadIdAndLectivoIdAndGeograficaId(facultadId, lectivoId, geograficaId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraSerieClave> findClavesByFacultadIdAndTipoChequeraIdAndLectivoIdAndGeograficaId(
            Integer facultadId, Integer tipoChequeraId, Integer lectivoId, Integer geograficaId) {
        return jpaRepository.findClavesByFacultadIdAndTipoChequeraIdAndLectivoIdAndGeograficaId(
                facultadId, tipoChequeraId, lectivoId, geograficaId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndPersonaIdIsNotNullAndDocumentoIdIsNotNull(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return jpaRepository
                .existsByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndPersonaIdIsNotNullAndDocumentoIdIsNotNull(
                        facultadId, tipoChequeraId, chequeraSerieId);
    }

    @Override
    @Transactional(readOnly = true)
    public ChequeraSeriePage findAllByLectivoIdAndFacultadIdIn(Integer lectivoId, List<Integer> facultadIds,
                                                                ChequeraSeriePageRequest request) {
        return toPage(jpaRepository.findEstadoUsuarioByLectivoIdAndFacultadIdIn(
                lectivoId, facultadIds, springPageable(request)), request);
    }

    @Override
    @Transactional(readOnly = true)
    public ChequeraSeriePage findAllByLectivoIdAndFacultadIdInAndPersonaIdAndDocumentoId(
            Integer lectivoId, List<Integer> facultadIds, BigDecimal personaId, Integer documentoId,
            ChequeraSeriePageRequest request) {
        return toPage(jpaRepository.findEstadoUsuarioByLectivoIdAndFacultadIdInAndPersonaIdAndDocumentoId(
                lectivoId, facultadIds, personaId, documentoId, springPageable(request)), request);
    }

    @Override
    @Transactional(readOnly = true)
    public ChequeraSeriePage findAllByLectivoIdAndFacultadIdInAndGeograficaIdInAndTipoChequeraIdIn(
            Integer lectivoId, List<Integer> facultadIds, List<Integer> geograficaIds,
            List<Integer> tipoChequeraIds, ChequeraSeriePageRequest request) {
        return toPage(jpaRepository
                .findEstadoUsuarioByLectivoIdAndFacultadIdInAndGeograficaIdInAndTipoChequeraIdIn(
                        lectivoId, facultadIds, geograficaIds, tipoChequeraIds, springPageable(request)), request);
    }

    @Override
    @Transactional(readOnly = true)
    public ChequeraSeriePage findAllByLectivoIdAndFacultadIdInAndGeograficaIdInAndTipoChequeraIdInAndPersonaIdAndDocumentoId(
            Integer lectivoId, List<Integer> facultadIds, List<Integer> geograficaIds,
            List<Integer> tipoChequeraIds, BigDecimal personaId, Integer documentoId,
            ChequeraSeriePageRequest request) {
        return toPage(jpaRepository
                .findEstadoUsuarioByLectivoIdAndFacultadIdInAndGeograficaIdInAndTipoChequeraIdInAndPersonaIdAndDocumentoId(
                        lectivoId, facultadIds, geograficaIds, tipoChequeraIds, personaId, documentoId,
                        springPageable(request)), request);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraSerie> findAllByFacultadIdAndLectivoIdAndGeograficaId(Integer facultadId, Integer lectivoId, Integer geograficaId) {
        return toDomains(jpaRepository.findAllByFacultadIdAndLectivoIdAndGeograficaId(facultadId, lectivoId, geograficaId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraSerie> findAllByLectivoIdAndFacultadIdAndPersonaId(Integer lectivoId, Integer facultadId, BigDecimal personaId) {
        return toDomains(jpaRepository.findAllByLectivoIdAndFacultadIdAndPersonaId(lectivoId, facultadId, personaId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraSerie> findAllByLectivoIdAndFacultadIdAndGeograficaId(Integer lectivoId, Integer facultadId, Integer geograficaId) {
        return toDomains(jpaRepository.findAllByLectivoIdAndFacultadIdAndGeograficaId(lectivoId, facultadId, geograficaId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraSerieDeudor> findDeudoresByLectivoIdAndFacultadIdAndGeograficaId(Integer lectivoId,
                                                                                        Integer facultadId,
                                                                                        Integer geograficaId) {
        return jpaRepository.findDeudoresByLectivoIdAndFacultadIdAndGeograficaId(lectivoId, facultadId, geograficaId)
                .stream()
                .map(projection -> ChequeraSerieDeudor.builder()
                        .chequeraId(projection.getChequeraId())
                        .facultadId(projection.getFacultadId())
                        .tipoChequeraId(projection.getTipoChequeraId())
                        .chequeraSerieId(projection.getChequeraSerieId())
                        .personaId(projection.getPersonaId())
                        .documentoId(projection.getDocumentoId())
                        .lectivoId(projection.getLectivoId())
                        .geograficaId(projection.getGeograficaId())
                        .alternativaId(projection.getAlternativaId())
                        .build())
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraSerieReporte> findReporteByLectivoIdAndGeograficaId(Integer lectivoId,
                                                                            Integer geograficaId) {
        return jpaRepository.findReporteByLectivoIdAndGeograficaId(lectivoId, geograficaId).stream()
                .map(this::toReporte)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraSerieReporte> findReporteByLectivoId(Integer lectivoId) {
        return jpaRepository.findReporteByLectivoId(lectivoId).stream()
                .map(this::toReporte)
                .toList();
    }

    private ChequeraSerieReporte toReporte(
            um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.repository.ChequeraSerieReporteProjection projection) {
        return ChequeraSerieReporte.builder()
                .chequeraId(projection.getChequeraId())
                .facultadId(projection.getFacultadId())
                .tipoChequeraId(projection.getTipoChequeraId())
                .chequeraSerieId(projection.getChequeraSerieId())
                .personaId(projection.getPersonaId())
                .documentoId(projection.getDocumentoId())
                .lectivoId(projection.getLectivoId())
                .cursoId(projection.getCursoId())
                .geograficaId(projection.getGeograficaId())
                .alternativaId(projection.getAlternativaId())
                .cuotasPagadas(projection.getCuotasPagadas())
                .algoPagado(projection.getAlgoPagado())
                .asentado(projection.getAsentado())
                .fecha(projection.getFecha())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraSerie> findAllByGeograficaIdAndFacultadIdInAndLectivoIdIn(Integer geograficaId, List<Integer> facultadIds, List<Integer> lectivoIds) {
        return toDomains(jpaRepository.findAllByGeograficaIdAndFacultadIdInAndLectivoIdIn(geograficaId, facultadIds, lectivoIds));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraSerie> findAllByFacultadIdAndLectivoIdAndTipoChequeraId(Integer facultadId, Integer lectivoId, Integer tipoChequeraId) {
        return toDomains(jpaRepository.findAllByFacultadIdAndLectivoIdAndTipoChequeraId(facultadId, lectivoId, tipoChequeraId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraSerie> findAllByPersonaIdAndDocumentoIdAndFacultadId(BigDecimal personaId, Integer documentoId, Integer facultadId) {
        return toDomains(jpaRepository.findAllByPersonaIdAndDocumentoIdAndFacultadId(personaId, documentoId, facultadId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraSerie> findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoId(BigDecimal personaId, Integer documentoId, Integer facultadId, Integer lectivoId) {
        return toDomains(jpaRepository.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoId(personaId, documentoId, facultadId, lectivoId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraSerie> findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdLessThanEqual(BigDecimal personaId, Integer documentoId, Integer facultadId, Integer lectivoId) {
        return toDomains(jpaRepository.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdLessThanEqualOrderByLectivoIdDesc(personaId, documentoId, facultadId, lectivoId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraSerie> findAllByFacultadIdAndLectivoIdAndGeograficaIdAndPersonaIdIn(Integer facultadId, Integer lectivoId, Integer geograficaId, List<BigDecimal> personaIds) {
        return toDomains(jpaRepository.findAllByFacultadIdAndLectivoIdAndGeograficaIdAndPersonaIdIn(facultadId, lectivoId, geograficaId, personaIds));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraSerie> findAllByPersonaIdAndDocumentoIdAndLectivoId(BigDecimal personaId, Integer documentoId, Integer lectivoId) {
        return toDomains(jpaRepository.findAllByPersonaIdAndDocumentoIdAndLectivoId(personaId, documentoId, lectivoId));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ChequeraSerie> findFirstByFacultadIdAndPersonaIdAndDocumentoIdAndLectivoId(Integer facultadId, BigDecimal personaId, Integer documentoId, Integer lectivoId) {
        return toDomain(jpaRepository.findFirstByFacultadIdAndPersonaIdAndDocumentoIdAndLectivoId(facultadId, personaId, documentoId, lectivoId));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ChequeraSerie> findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return toDomain(jpaRepository.findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId, chequeraSerieId));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ChequeraSerie> findByChequeraId(Long chequeraId) {
        return toDomain(jpaRepository.findByChequeraId(chequeraId));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ChequeraSerie> findFirstByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(BigDecimal personaId, Integer documentoId, Integer facultadId, Integer lectivoId, Integer geograficaId) {
        return toDomain(jpaRepository.findFirstByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(personaId, documentoId, facultadId, lectivoId, geograficaId));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ChequeraSerie> findFirstByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaIdAndTipoChequeraId(BigDecimal personaId, Integer documentoId, Integer facultadId, Integer lectivoId, Integer geograficaId, Integer tipoChequeraId) {
        return toDomain(jpaRepository.findFirstByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaIdAndTipoChequeraId(personaId, documentoId, facultadId, lectivoId, geograficaId, tipoChequeraId));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ChequeraSerie> findFirstByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaIdAndTipoChequeraIdIn(BigDecimal personaId, Integer documentoId, Integer facultadId, Integer lectivoId, Integer geograficaId, List<Integer> tipoChequeraIds) {
        return toDomain(jpaRepository.findFirstByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaIdAndTipoChequeraIdIn(personaId, documentoId, facultadId, lectivoId, geograficaId, tipoChequeraIds));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ChequeraSerie> findFirstByPersonaIdAndDocumentoIdAndFacultadIdAndTipoChequeraIdIn(BigDecimal personaId, Integer documentoId, Integer facultadId, List<Integer> tipoChequeraIds, ChequeraSerieOrden orden) {
        return toDomain(jpaRepository.findFirstByPersonaIdAndDocumentoIdAndFacultadIdAndTipoChequeraIdIn(personaId, documentoId, facultadId, tipoChequeraIds, springSort(orden)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraSerie> findAllByPersonaIdAndDocumentoIdAndFacultadIdAndTipoChequeraIdIn(BigDecimal personaId, Integer documentoId, Integer facultadId, List<Integer> tipoChequeraIds, ChequeraSerieOrden orden) {
        return toDomains(jpaRepository.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndTipoChequeraIdIn(personaId, documentoId, facultadId, tipoChequeraIds, springSort(orden)));
    }

    @Override
    public void deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        jpaRepository.deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId, chequeraSerieId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FacultadSedeChequera> findAllFacultadSedeByLectivo(Integer lectivoId) {
        return jpaRepository.findAllFacultadSedeByLectivo(lectivoId).stream()
                .map(fila -> {
                    String facultad = referenciasResolver.facultadNombre(fila.getFacultadId());
                    String geografica = referenciasResolver.geograficaNombre(fila.getGeograficaId());
                    return fila.getFacultadId() == null || fila.getGeograficaId() == null
                            || facultad == null || geografica == null ? null
                            : new FacultadSedeChequera(fila.getFacultadId(), facultad, fila.getGeograficaId(),
                            geografica, fila.getCantidad());
                })
                .filter(java.util.Objects::nonNull)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> findPersonaKeysByFacultadIdIn(List<Integer> facultadIds) {
        return jpaRepository.findPersonaKeysByFacultadIdIn(facultadIds);
    }

    @Override
    public ChequeraSerie save(ChequeraSerie chequeraSerie) {
        ChequeraSerieEntity entity = mapper.toEntity(chequeraSerie);
        ChequeraSerieEntity saved = jpaRepository.save(entity);
        return mapper.toDomainModel(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraSerieLectivo> findLectivosByClaves(Collection<Integer> facultadIds,
                                                           Collection<Integer> tipoChequeraIds,
                                                           Collection<Long> chequeraSerieIds) {
        return jpaRepository.findAllByFacultadIdInAndTipoChequeraIdInAndChequeraSerieIdIn(
                        facultadIds, tipoChequeraIds, chequeraSerieIds).stream()
                .map(row -> new ChequeraSerieLectivo(row.getFacultadId(), row.getTipoChequeraId(),
                        row.getChequeraSerieId(), row.getLectivoId()))
                .toList();
    }

    private List<ChequeraSerie> toDomains(List<ChequeraSerieEntity> entities) {
        ChequeraSerieReferenciasResolver.Referencias refs = referenciasResolver.nuevas();
        return entities.stream().map(entity -> toDomain(entity, refs)).collect(Collectors.toList());
    }

    private ChequeraSerie toDomain(ChequeraSerieEntity entity, ChequeraSerieReferenciasResolver.Referencias refs) {
        ChequeraSerie domain = mapper.toDomainModel(entity);
        referenciasResolver.enrich(domain, refs);
        return domain;
    }

    private Optional<ChequeraSerie> toDomain(Optional<ChequeraSerieEntity> entity) {
        return entity.map(value -> toDomain(value, referenciasResolver.nuevas()));
    }

    private ChequeraSeriePage toPage(Page<um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieEstadoUsuario> page,
                                     ChequeraSeriePageRequest request) {
        ChequeraSerieReferenciasResolver.Referencias refs = referenciasResolver.nuevas();
        var content = page.getContent().stream()
                .map(row -> {
                    ChequeraSerie domain = mapper.toDomainFromEstadoUsuario(row);
                    referenciasResolver.enrich(domain, refs);
                    return domain;
                })
                .toList();
        return new ChequeraSeriePage(content, page.getTotalElements(), page.getNumber(),
                page.getSize(), request.orden());
    }

    private static Pageable springPageable(ChequeraSeriePageRequest request) {
        return PageRequest.of(request.page(), request.size(), Sort.by(Sort.Direction.DESC, "chequeraId"));
    }

    private static Sort springSort(ChequeraSerieOrden orden) {
        if (orden == null) {
            return null;
        }
        return switch (orden) {
            case LECTIVO_DESC -> Sort.by(Sort.Direction.DESC, "lectivoId");
            case LECTIVO_Y_CHEQUERA_SERIE_DESC -> Sort.by(Sort.Direction.DESC, "lectivoId")
                    .and(Sort.by(Sort.Direction.DESC, "chequeraSerieId"));
        };
    }
}
