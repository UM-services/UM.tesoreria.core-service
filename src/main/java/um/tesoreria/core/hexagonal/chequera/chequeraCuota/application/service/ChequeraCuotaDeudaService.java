package um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaDeuda;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaDeudaRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaReferenciaGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import um.tesoreria.core.util.Tool;

@Service
@RequiredArgsConstructor
public class ChequeraCuotaDeudaService {

    private final ChequeraCuotaDeudaRepository repository;
    private final ChequeraCuotaReferenciaGateway referenciaGateway;

    public List<ChequeraCuotaDeuda> findAllByRango(OffsetDateTime desde, OffsetDateTime hasta, Boolean reduced, Pageable pageable, ChequeraCuotaService chequeraCuotaService) {
        return repository.findAllByVencimiento1Between(Tool.firstTime(desde), Tool.lastTime(hasta), page(pageable), size(pageable)).stream().peek(cuotaDeuda -> {
            completarChequeraId(cuotaDeuda, chequeraCuotaService);
            if (reduced) {
                cuotaDeuda.setChequeraSerie(null);
                cuotaDeuda.setProducto(null);
            }
        }).toList();
    }

    public List<ChequeraCuotaDeuda> findQuinterosByRango(OffsetDateTime desde, OffsetDateTime hasta, Boolean reduced, Pageable pageable, ChequeraCuotaService chequeraCuotaService) {
        List<Long> chequeraIds = new ArrayList<>();
        chequeraIds.addAll(referenciaGateway.findChequeraIdsByPersona(new BigDecimal(45719365), 1));
        chequeraIds.addAll(referenciaGateway.findChequeraIdsByPersona(new BigDecimal(50478688), 1));
        return repository.findAllByVencimiento1BetweenAndChequeraIdIn(Tool.firstTime(desde), Tool.lastTime(hasta), page(pageable), size(pageable), chequeraIds).stream().peek(cuotaDeuda -> {
            completarChequeraId(cuotaDeuda, chequeraCuotaService);
            if (reduced) {
                cuotaDeuda.setChequeraSerie(null);
                cuotaDeuda.setProducto(null);
            }
        }).toList();
    }

    public List<ChequeraCuotaDeuda> findAllByGrupoRango(Integer grupo, OffsetDateTime desde, OffsetDateTime hasta, Boolean reduced, Pageable pageable, ChequeraCuotaService chequeraCuotaService) {
        List<Integer> facultadIds = referenciaGateway.findFacultadIdsByGrupo(grupo);
        return repository.findAllByVencimiento1BetweenAndFacultadIdIn(Tool.firstTime(desde), Tool.lastTime(hasta), facultadIds, page(pageable), size(pageable)).stream().peek(cuotaDeuda -> {
            completarChequeraId(cuotaDeuda, chequeraCuotaService);
            if (reduced) {
                cuotaDeuda.setChequeraSerie(null);
                cuotaDeuda.setProducto(null);
            }
        }).toList();
    }

    public List<ChequeraCuotaDeuda> findAllPosgradoByRango(OffsetDateTime desde, OffsetDateTime hasta, ChequeraCuotaService chequeraCuotaService) {
        List<Integer> claseChequeraIds = referenciaGateway.findClaseChequeraIdsByPosgrado();
        return findAllByFilter(claseChequeraIds, desde, hasta, chequeraCuotaService);
    }

    public List<ChequeraCuotaDeuda> findAllMacroByRango(OffsetDateTime desde, OffsetDateTime hasta, ChequeraCuotaService chequeraCuotaService) {
        List<Integer> claseChequeraIds = new ArrayList<>(referenciaGateway.findClaseChequeraIdsByPosgrado());
        claseChequeraIds.addAll(referenciaGateway.findClaseChequeraIdsByCurso());
        claseChequeraIds.addAll(referenciaGateway.findClaseChequeraIdsByTitulo());
        return findAllByFilter(claseChequeraIds, desde, hasta, chequeraCuotaService);
    }

    private List<ChequeraCuotaDeuda> findAllByFilter(List<Integer> claseChequeraIds, OffsetDateTime desde, OffsetDateTime hasta, ChequeraCuotaService chequeraCuotaService) {
        List<Integer> tipoChequeraIds = referenciaGateway.findTipoChequeraIdsByClaseChequeraIds(claseChequeraIds);
        return repository.findAllByTipoChequeraIdInAndVencimiento1Between(tipoChequeraIds, Tool.firstTime(desde), Tool.lastTime(hasta)).stream().peek(cuotaDeuda -> completarChequeraId(cuotaDeuda, chequeraCuotaService)).toList();
    }

    public List<ChequeraCuotaDeuda> findDeudoresPeriodo(Integer anho, Integer mes, Integer geograficaId) {
        return repository.findAllByChequeraSerieGeograficaIdAndMesAndAnhoAndBajaAndPagadoAndImporte1GreaterThan(
                geograficaId, mes, anho, (byte) 0, (byte) 0, BigDecimal.ZERO);
    }

    public List<ChequeraCuotaDeuda> findMorosidadMensual(Integer facultadId, Integer lectivoId, Integer mes, Integer anho,
                                                         OffsetDateTime fechaLimite) {
        return repository
                .findAllByFacultadIdAndChequeraSerieLectivoIdAndMesAndAnhoAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
                        facultadId, lectivoId, mes, anho, (byte) 0, (byte) 0, fechaLimite, BigDecimal.ZERO);
    }

    public List<ChequeraCuotaDeuda> findMorosidadGlobal(Integer facultadId, Integer lectivoId, OffsetDateTime fechaLimite) {
        return repository
                .findAllByFacultadIdAndChequeraSerieLectivoIdAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
                        facultadId, lectivoId, (byte) 0, (byte) 0, fechaLimite, BigDecimal.ZERO);
    }

    private void completarChequeraId(ChequeraCuotaDeuda cuotaDeuda, ChequeraCuotaService chequeraCuotaService) {
        if (cuotaDeuda.getChequeraId() == null) {
            ChequeraCuota chequeraCuota = chequeraCuotaService.findByChequeraCuotaId(cuotaDeuda.getChequeraCuotaId());
            cuotaDeuda.setChequeraId(chequeraCuota.getChequeraId());
        }
    }

    private Integer page(Pageable pageable) {
        return pageable == null ? null : pageable.getPageNumber();
    }

    private Integer size(Pageable pageable) {
        return pageable == null ? null : pageable.getPageSize();
    }

}
