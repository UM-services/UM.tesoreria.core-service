package um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.model.ChequeraAlternativa;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.out.ChequeraAlternativaRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.infrastructure.persistence.mapper.ChequeraAlternativaMapper;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.infrastructure.persistence.repository.JpaChequeraAlternativaRepository;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaChequeraAlternativaRepositoryAdapter implements ChequeraAlternativaRepository {

    private final JpaChequeraAlternativaRepository jpaRepository;
    private final ChequeraAlternativaMapper mapper;

    @Override
    public List<ChequeraAlternativa> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId) {
        return jpaRepository.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaId(
                facultadId, tipoChequeraId, chequeraSerieId, alternativaId).stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<ChequeraAlternativa> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return jpaRepository.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(
                facultadId, tipoChequeraId, chequeraSerieId).stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public Optional<ChequeraAlternativa> findByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId,
            Integer alternativaId) {
        return jpaRepository.findByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaId(
                facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId).map(mapper::toDomain);
    }

    @Override
    public List<ChequeraAlternativa> saveAll(List<ChequeraAlternativa> chequeraAlternativas) {
        return jpaRepository.saveAll(chequeraAlternativas.stream().map(mapper::toEntity).collect(Collectors.toList()))
                .stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public void deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(Integer facultadId, Integer tipoChequeraId,
            Long chequeraSerieId) {
        jpaRepository.deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId, chequeraSerieId);
    }
}
