package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.CalcularCodigoBarrasCuotaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.FindChequeraCuotasPoliticaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GetChequeraCuotaByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GetChequeraCuotaEscalarUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GetCuotaActualUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GuardarChequeraCuotasPoliticaUseCase;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaCuota;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out.PoliticaArancelariaCuotaGateway;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PoliticaArancelariaCuotaGatewayAdapter implements PoliticaArancelariaCuotaGateway {

    private final GetChequeraCuotaByUniqueUseCase getChequeraCuotaByUniqueUseCase;
    private final GetChequeraCuotaEscalarUseCase getChequeraCuotaEscalarUseCase;
    private final GetCuotaActualUseCase getCuotaActualUseCase;
    private final FindChequeraCuotasPoliticaUseCase findChequeraCuotasPoliticaUseCase;
    private final GuardarChequeraCuotasPoliticaUseCase guardarChequeraCuotasPoliticaUseCase;
    private final CalcularCodigoBarrasCuotaUseCase calcularCodigoBarrasCuotaUseCase;

    @Override
    public Optional<PoliticaArancelariaCuota> findByUnique(Integer facultadId, Integer tipoChequeraId,
                                                           Long chequeraSerieId, Integer productoId,
                                                           Integer alternativaId, Integer cuotaId) {
        return getChequeraCuotaByUniqueUseCase.getChequeraCuotaByUnique(facultadId, tipoChequeraId,
                chequeraSerieId, productoId, alternativaId, cuotaId).map(this::toLocal);
    }

    @Override
    public Optional<PoliticaArancelariaCuota> findById(Long chequeraCuotaId) {
        return getChequeraCuotaEscalarUseCase.getById(chequeraCuotaId).map(this::toLocal);
    }

    @Override
    public Optional<PoliticaArancelariaCuota> findByIdForUpdate(Long chequeraCuotaId) {
        return findChequeraCuotasPoliticaUseCase.findByChequeraCuotaIdForUpdate(chequeraCuotaId)
                .map(this::toLocal);
    }

    @Override
    public Optional<PoliticaArancelariaCuota> findCuotaActual(Integer facultadId, Integer tipoChequeraId,
                                                              Long chequeraSerieId, Integer productoId,
                                                              Integer alternativaId, OffsetDateTime fechaActual) {
        return getCuotaActualUseCase.getCuotaActual(facultadId, tipoChequeraId, chequeraSerieId,
                productoId, alternativaId, fechaActual).map(this::toLocal);
    }

    @Override
    public List<PoliticaArancelariaCuota> findAllPoliticaBySeries(Integer facultadId, Integer tipoChequeraId,
                                                                  List<Long> chequeraSerieIds,
                                                                  Integer alternativaId) {
        return findChequeraCuotasPoliticaUseCase.findAllPoliticaBySeries(facultadId, tipoChequeraId,
                chequeraSerieIds, alternativaId).stream().map(this::toLocal).toList();
    }

    @Override
    public void saveAll(List<PoliticaArancelariaCuota> cuotas) {
        if (cuotas == null || cuotas.isEmpty()) {
            return;
        }
        guardarChequeraCuotasPoliticaUseCase.saveAll(cuotas.stream()
                .map(cuota -> new GuardarChequeraCuotasPoliticaUseCase.Cuota(
                        cuota.getChequeraCuotaId(), cuota.getChequeraId(), cuota.getFacultadId(),
                        cuota.getTipoChequeraId(), cuota.getChequeraSerieId(), cuota.getProductoId(),
                        cuota.getAlternativaId(), cuota.getCuotaId(), cuota.getMes(), cuota.getAnho(),
                        cuota.getArancelTipoId(), cuota.getVencimiento1(), cuota.getImporte1(),
                        cuota.getImporte1Original(), cuota.getVencimiento2(), cuota.getImporte2(),
                        cuota.getImporte2Original(), cuota.getVencimiento3(), cuota.getImporte3(),
                        cuota.getImporte3Original(), cuota.getCodigoBarras(), cuota.getI2Of5(),
                        cuota.getPagado(), cuota.getBaja(), cuota.getManual(), cuota.getCompensada(),
                        cuota.getTramoId()))
                .toList());
    }

    @Override
    public String calcularCodigoBarras(PoliticaArancelariaCuota cuota) {
        var resultado = calcularCodigoBarrasCuotaUseCase.calcular(
                new CalcularCodigoBarrasCuotaUseCase.Solicitud(
                        cuota.getFacultadId(), cuota.getTipoChequeraId(), cuota.getChequeraSerieId(),
                        cuota.getProductoId(), cuota.getMes(), cuota.getAnho(), cuota.getCuotaId(),
                        cuota.getImporte1(), cuota.getImporte2(), cuota.getImporte3(),
                        cuota.getVencimiento1(), cuota.getVencimiento2(), cuota.getVencimiento3()));
        cuota.setVencimiento1(resultado.vencimiento1());
        cuota.setVencimiento2(resultado.vencimiento2());
        cuota.setVencimiento3(resultado.vencimiento3());
        return resultado.codigoBarras();
    }

    private PoliticaArancelariaCuota toLocal(
            um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota cuota) {
        return PoliticaArancelariaCuota.builder()
                .chequeraCuotaId(cuota.getChequeraCuotaId())
                .chequeraId(cuota.getChequeraId())
                .facultadId(cuota.getFacultadId())
                .tipoChequeraId(cuota.getTipoChequeraId())
                .chequeraSerieId(cuota.getChequeraSerieId())
                .productoId(cuota.getProductoId())
                .alternativaId(cuota.getAlternativaId())
                .cuotaId(cuota.getCuotaId())
                .mes(cuota.getMes())
                .anho(cuota.getAnho())
                .arancelTipoId(cuota.getArancelTipoId())
                .vencimiento1(cuota.getVencimiento1())
                .importe1(cuota.getImporte1())
                .importe1Original(cuota.getImporte1Original())
                .vencimiento2(cuota.getVencimiento2())
                .importe2(cuota.getImporte2())
                .importe2Original(cuota.getImporte2Original())
                .vencimiento3(cuota.getVencimiento3())
                .importe3(cuota.getImporte3())
                .importe3Original(cuota.getImporte3Original())
                .codigoBarras(cuota.getCodigoBarras())
                .i2Of5(cuota.getI2Of5())
                .pagado(cuota.getPagado())
                .baja(cuota.getBaja())
                .manual(cuota.getManual())
                .compensada(cuota.getCompensada())
                .tramoId(cuota.getTramoId())
                .build();
    }
}
