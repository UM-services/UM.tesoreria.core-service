package um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.*;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.ports.out.ChequeraReemplazoRepository;
import um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.persistence.entity.ChequeraPagoReemplazoEntity;
import um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.persistence.mapper.*;
import um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.persistence.repository.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaChequeraReemplazoRepositoryAdapter implements ChequeraReemplazoRepository {

    private final JpaChequeraSerieReemplazoRepository serieRepository;
    private final JpaChequeraCuotaReemplazoRepository cuotaRepository;
    private final JpaChequeraPagoReemplazoRepository pagoRepository;
    private final JpaChequeraTotalReemplazoRepository totalRepository;
    private final JpaChequeraAlternativaReemplazoRepository alternativaRepository;
    private final ChequeraSerieReemplazoMapper serieMapper;
    private final ChequeraCuotaReemplazoMapper cuotaMapper;
    private final ChequeraPagoReemplazoMapper pagoMapper;
    private final ChequeraTotalReemplazoMapper totalMapper;
    private final ChequeraAlternativaReemplazoMapper alternativaMapper;

    @Override
    public Optional<ChequeraSerieReemplazo> findSerieByUnique(Integer facultadId, Integer tipoChequeraId,
                                                              Long chequeraSerieId) {
        return serieRepository.findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId,
                chequeraSerieId).map(serieMapper::toDomain);
    }

    @Override
    public Optional<ChequeraSerieReemplazo> findSerieById(Long chequeraReemplazoId) {
        return serieRepository.findById(chequeraReemplazoId).map(serieMapper::toDomain);
    }

    @Override
    public List<ChequeraSerieReemplazo> findSeriesByPersonaIdAndDocumentoIdAndLectivoId(
            BigDecimal personaId, Integer documentoId, Integer lectivoId) {
        return serieRepository.findAllByPersonaIdAndDocumentoIdAndLectivoId(personaId, documentoId, lectivoId)
                .stream().map(serieMapper::toDomain).toList();
    }

    @Override
    public ChequeraSerieReemplazo saveSerie(ChequeraSerieReemplazo serie) {
        return serieMapper.toDomain(serieRepository.save(serieMapper.toEntity(serie)));
    }

    @Override
    public void deleteSerieByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        serieRepository.deleteByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId,
                chequeraSerieId);
    }

    @Override
    public Optional<ChequeraCuotaReemplazo> findCuotaByUnique(Integer facultadId, Integer tipoChequeraId,
                                                              Long chequeraSerieId, Integer productoId,
                                                              Integer alternativaId, Integer cuotaId) {
        return cuotaRepository
                .findByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndCuotaId(
                        facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId, cuotaId)
                .map(cuotaMapper::toDomain);
    }

    @Override
    public List<ChequeraCuotaReemplazo> findCuotasByChequera(Integer facultadId, Integer tipoChequeraId,
                                                             Long chequeraSerieId, Integer alternativaId) {
        return cuotaRepository
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaId(
                        facultadId, tipoChequeraId, chequeraSerieId, alternativaId)
                .stream().map(cuotaMapper::toDomain).toList();
    }

    @Override
    public List<ChequeraCuotaReemplazo> findCuotasByChequera(Integer facultadId, Integer tipoChequeraId,
                                                             Long chequeraSerieId) {
        return cuotaRepository.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(
                        facultadId, tipoChequeraId, chequeraSerieId)
                .stream().map(cuotaMapper::toDomain).toList();
    }

    @Override
    public List<ChequeraCuotaReemplazo> findCuotasByPeriodo(Integer facultadId, Integer tipoChequeraId,
                                                            Long chequeraSerieId, Integer productoId, Integer cuotaId,
                                                            int mes, int anho) {
        return cuotaRepository
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndCuotaIdAndMesAndAnho(
                        facultadId, tipoChequeraId, chequeraSerieId, productoId, cuotaId, mes, anho)
                .stream().filter(Objects::nonNull).map(cuotaMapper::toDomain).toList();
    }

    @Override
    public ChequeraCuotaReemplazo saveCuota(ChequeraCuotaReemplazo cuota) {
        return cuotaMapper.toDomain(cuotaRepository.save(cuotaMapper.toEntity(cuota)));
    }

    @Override
    public void updateCuotaPagado(Long clave, byte pagado) {
        cuotaRepository.findById(clave).ifPresent(entity -> {
            entity.setPagado(pagado);
            cuotaRepository.save(entity);
        });
    }

    @Override
    public void deleteCuotasByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        cuotaRepository.deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId,
                chequeraSerieId);
    }

    @Override
    public Optional<ChequeraPagoReemplazo> findPagoById(Long chequeraPagoReemplazoId) {
        return pagoRepository.findById(chequeraPagoReemplazoId).map(pagoMapper::toDomain);
    }

    @Override
    public Optional<ChequeraPagoReemplazo> findTopPagoByCuota(Integer facultadId, Integer tipoChequeraId,
                                                              Long chequeraSerieId, Integer productoId,
                                                              Integer alternativaId, Integer cuotaId) {
        return pagoRepository
                .findTopByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndCuotaIdOrderByOrdenDesc(
                        facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId, cuotaId)
                .map(pagoMapper::toDomain);
    }

    @Override
    public List<ChequeraPagoReemplazo> findPagosByArchivo(String archivo) {
        return pagoRepository.findAllByArchivo(archivo).stream().map(pagoMapper::toDomain).toList();
    }

    @Override
    public List<ChequeraPagoReemplazo> findPagosByCuota(Integer facultadId, Integer tipoChequeraId,
                                                        Long chequeraSerieId, Integer productoId,
                                                        Integer alternativaId, Integer cuotaId) {
        return pagoRepository
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndCuotaId(
                        facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId, cuotaId)
                .stream().map(pagoMapper::toDomain).toList();
    }

    @Override
    public List<ChequeraPagoReemplazo> findPagosByChequera(Integer facultadId, Integer tipoChequeraId,
                                                           Long chequeraSerieId) {
        return pagoRepository.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(
                        facultadId, tipoChequeraId, chequeraSerieId)
                .stream().map(pagoMapper::toDomain).toList();
    }

    @Override
    public List<ChequeraPagoReemplazo> findPagosByTipoPagoAndAcreditacion(Integer tipoPagoId, OffsetDateTime fecha) {
        return pagoRepository.findAllByTipoPagoIdAndAcreditacion(tipoPagoId, fecha).stream()
                .map(pagoMapper::toDomain).toList();
    }

    @Override
    public ChequeraPagoReemplazo savePago(ChequeraPagoReemplazo pago) {
        return pagoMapper.toDomain(pagoRepository.save(pagoMapper.toEntity(pago)));
    }

    @Override
    public void deletePagosByArchivo(String archivo) {
        pagoRepository.deleteAllByArchivo(archivo);
    }

    @Override
    public void deletePagosByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        pagoRepository.deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId,
                chequeraSerieId);
    }

    @Override
    public boolean existsPagoByCuota(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                     Integer productoId, Integer alternativaId, Integer cuotaId) {
        return !pagoRepository
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndCuotaId(
                        facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId, cuotaId)
                .isEmpty();
    }

    @Override
    public List<ChequeraTotalReemplazo> findTotalesByChequera(Integer facultadId, Integer tipoChequeraId,
                                                              Long chequeraSerieId) {
        return totalRepository.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(
                        facultadId, tipoChequeraId, chequeraSerieId)
                .stream().map(totalMapper::toDomain).toList();
    }

    @Override
    public Optional<ChequeraTotalReemplazo> findTotalByUnique(Integer facultadId, Integer tipoChequeraId,
                                                              Long chequeraSerieId, Integer productoId) {
        return totalRepository.findByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoId(
                facultadId, tipoChequeraId, chequeraSerieId, productoId).map(totalMapper::toDomain);
    }

    @Override
    public ChequeraTotalReemplazo saveTotal(ChequeraTotalReemplazo total) {
        return totalMapper.toDomain(totalRepository.save(totalMapper.toEntity(total)));
    }

    @Override
    public void deleteTotalesByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        totalRepository.deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId,
                chequeraSerieId);
    }

    @Override
    public void recalculateTotal(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                 Integer productoId, Integer alternativaId) {
        List<ChequeraCuotaReemplazo> cuotas = cuotaRepository
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaId(
                        facultadId, tipoChequeraId, chequeraSerieId, alternativaId)
                .stream().filter(Objects::nonNull).map(cuotaMapper::toDomain).toList();
        BigDecimal total = cuotas.stream().filter(c -> c.getBaja() == 0)
                .map(c -> c.getImporte1() == null ? BigDecimal.ZERO : c.getImporte1())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal pagado = cuotas.stream().filter(c -> c.getPagado() == 1)
                .map(c -> c.getImporte1() == null ? BigDecimal.ZERO : c.getImporte1())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        totalRepository.findByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoId(
                facultadId, tipoChequeraId, chequeraSerieId, productoId).ifPresent(entity -> {
            entity.setTotal(total);
            entity.setPagado(pagado);
            totalRepository.save(entity);
        });
    }

    @Override
    public List<ChequeraAlternativaReemplazo> findAlternativasByChequera(Integer facultadId, Integer tipoChequeraId,
                                                                         Long chequeraSerieId) {
        return alternativaRepository.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(
                        facultadId, tipoChequeraId, chequeraSerieId)
                .stream().map(alternativaMapper::toDomain).toList();
    }

    @Override
    public ChequeraAlternativaReemplazo saveAlternativa(ChequeraAlternativaReemplazo alternativa) {
        return alternativaMapper.toDomain(alternativaRepository.save(alternativaMapper.toEntity(alternativa)));
    }

    @Override
    public void deleteAlternativasByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        alternativaRepository.deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId,
                chequeraSerieId);
    }

    @Override
    public List<ChequeraSerieReemplazo> findSeriesByClaves(Collection<Integer> facultadIds,
                                                           Collection<Integer> tipoChequeraIds,
                                                           Collection<Long> chequeraSerieIds) {
        return serieRepository.findAllByFacultadIdInAndTipoChequeraIdInAndChequeraSerieIdIn(
                        facultadIds, tipoChequeraIds, chequeraSerieIds).stream()
                .map(serieMapper::toDomain).toList();
    }
}
