package um.tesoreria.core.hexagonal.chequera.impresion.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionCabecera;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.out.ChequeraImpresionCabeceraRepository;
import um.tesoreria.core.hexagonal.chequera.impresion.infrastructure.persistence.mapper.ChequeraImpresionCabeceraMapper;
import um.tesoreria.core.hexagonal.chequera.impresion.infrastructure.persistence.repository.JpaChequeraImpresionCabeceraRepository;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaChequeraImpresionCabeceraRepositoryAdapter implements ChequeraImpresionCabeceraRepository {

    private final JpaChequeraImpresionCabeceraRepository jpaRepository;
    private final ChequeraImpresionCabeceraMapper mapper;

    @Override
    public ChequeraImpresionCabecera save(ChequeraImpresionCabecera cabecera) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(cabecera)));
    }

    @Override
    public Optional<ChequeraImpresionCabecera> findFirstByFacultadIdAndTipoChequeraIdAndChequeraSerieIdOrderByChequeraImpresionCabeceraIdDesc(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return jpaRepository.findFirstByFacultadIdAndTipoChequeraIdAndChequeraSerieIdOrderByChequeraImpresionCabeceraIdDesc(facultadId, tipoChequeraId, chequeraSerieId).map(mapper::toDomain);
    }

    @Override
    public List<ChequeraImpresionCabecera> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdOrderByChequeraImpresionCabeceraIdDesc(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return jpaRepository.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdOrderByChequeraImpresionCabeceraIdDesc(facultadId, tipoChequeraId, chequeraSerieId).stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public void deleteAllByChequeraImpresionCabeceraIdIn(Collection<Long> chequeraImpresionCabeceraIds) {
        jpaRepository.deleteAllByChequeraImpresionCabeceraIdIn(chequeraImpresionCabeceraIds);
    }
}
