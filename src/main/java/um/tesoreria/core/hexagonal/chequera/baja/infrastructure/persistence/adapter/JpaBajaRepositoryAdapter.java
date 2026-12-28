package um.tesoreria.core.hexagonal.chequera.baja.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.Baja;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.BajaReporte;
import um.tesoreria.core.hexagonal.chequera.baja.domain.ports.out.BajaRepository;
import um.tesoreria.core.hexagonal.chequera.baja.infrastructure.persistence.mapper.BajaMapper;
import um.tesoreria.core.hexagonal.chequera.baja.infrastructure.persistence.repository.JpaBajaRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByIdUseCase;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaBajaRepositoryAdapter implements BajaRepository {

    private final JpaBajaRepository repository;
    private final BajaMapper mapper;
    private final GetChequeraSerieByIdUseCase getChequeraSerieByIdUseCase;

    @Override
    public List<Baja> findAllByChequeraIdIn(List<Long> chequeraIds) {
        return repository.findAllByChequeraIdIn(chequeraIds).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Baja> findAllByLectivoIdAndChequeraSerieGeograficaId(Integer lectivoId, Integer geograficaId) {
        return repository.findAllByLectivoId(lectivoId).stream()
                .map(mapper::toDomain)
                .filter(baja -> matchesGeografica(baja, geograficaId))
                .toList();
    }

    @Override
    public List<BajaReporte> findReporteByLectivoIdAndChequeraSerieGeograficaId(Integer lectivoId,
                                                                               Integer geograficaId) {
        return repository.findAllByLectivoId(lectivoId).stream()
                .map(mapper::toDomain)
                .filter(baja -> matchesGeografica(baja, geograficaId))
                .map(baja -> new BajaReporte(baja.getChequeraId(), baja.getFecha(),
                        baja.getObservaciones(), baja.getEgresado()))
                .toList();
    }

    private boolean matchesGeografica(Baja baja, Integer geograficaId) {
        if (baja.getChequeraId() == null) {
            return false;
        }
        return getChequeraSerieByIdUseCase.getById(baja.getChequeraId())
                .map(serie -> Objects.equals(serie.getGeograficaId(), geograficaId))
                .orElse(false);
    }

    @Override
    public Optional<Baja> findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(Integer facultadId,
                                                                              Integer tipoChequeraId,
                                                                              Long chequeraSerieId) {
        return repository.findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId,
                chequeraSerieId).map(mapper::toDomain);
    }

    @Override
    public Optional<Baja> findById(Long bajaId) {
        return repository.findByBajaId(bajaId).map(mapper::toDomain);
    }

    @Override
    public Baja save(Baja baja) {
        return mapper.toDomain(repository.save(mapper.toEntity(baja)));
    }

    @Override
    public void deleteByFacultadIdAndTipoChequeraIdAndChequeraSerieId(Integer facultadId, Integer tipoChequeraId,
                                                                       Long chequeraSerieId) {
        repository.deleteByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId, chequeraSerieId);
    }

}
