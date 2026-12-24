package um.tesoreria.core.hexagonal.chequera.emision.infrastructure.adapter;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.ports.in.ChequeraFacadeUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.in.GetChequeraAlternativaByChequeraWithoutAlternativaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.in.SaveAllChequeraAlternativaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraTotal.domain.ports.in.CreateChequeraTotalUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraTotal.domain.ports.in.FindAllTotalByChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraTotal.domain.ports.in.UpdateChequeraTotalUseCase;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionProcesoGateway;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.domain.ports.in.GetLectivoAlternativaByFacultadLectivoTipoUseCase;
import um.tesoreria.core.hexagonal.cobranza.debito.domain.ports.in.ChequeraDebitoUseCase;
import um.tesoreria.core.hexagonal.contable.lectivoTotal.domain.ports.in.LectivoTotalUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class EmisionProcesoGatewayAdapter implements EmisionProcesoGateway {

    private final LectivoTotalUseCase lectivoTotalUseCase;
    private final FindAllTotalByChequeraUseCase findAllTotalByChequeraUseCase;
    private final CreateChequeraTotalUseCase createChequeraTotalUseCase;
    private final UpdateChequeraTotalUseCase updateChequeraTotalUseCase;
    private final GetLectivoAlternativaByFacultadLectivoTipoUseCase getLectivoAlternativaByFacultadLectivoTipoUseCase;
    private final GetChequeraAlternativaByChequeraWithoutAlternativaUseCase getChequeraAlternativaUseCase;
    private final SaveAllChequeraAlternativaUseCase saveAllChequeraAlternativaUseCase;
    private final ChequeraDebitoUseCase chequeraDebitoUseCase;
    private final ChequeraFacadeUseCase chequeraFacadeUseCase;
    private final EntityManager entityManager;

    @Override
    public List<TotalLectivo> totalesLectivo(Integer facultadId, Integer lectivoId, Integer tipoChequeraId) {
        return lectivoTotalUseCase.findAllByTipo(facultadId, lectivoId, tipoChequeraId).stream()
                .map(total -> new TotalLectivo(total.getProductoId(), total.getTotal()))
                .toList();
    }

    @Override
    public List<TotalSerie> totalesSerie(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return findAllTotalByChequeraUseCase.findAllByChequera(facultadId, tipoChequeraId, chequeraSerieId).stream()
                .map(total -> new TotalSerie(total.getProductoId(), total.getTotal(), total.getPagado()))
                .toList();
    }

    @Override
    public void guardarTotales(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                               List<TotalGuardar> totales) {
        if (totales == null || totales.isEmpty()) {
            entityManager.flush();
            return;
        }
        var existentes = findAllTotalByChequeraUseCase.findAllByChequera(facultadId, tipoChequeraId, chequeraSerieId);
        List<CreateChequeraTotalUseCase.NuevaChequeraTotal> nuevos = new ArrayList<>();
        for (TotalGuardar total : totales) {
            boolean encontrado = false;
            for (var actual : existentes) {
                if (Objects.equals(actual.getProductoId(), total.productoId())) {
                    actual.setTotal(total.total());
                    updateChequeraTotalUseCase.update(actual, actual.getChequeraTotalId());
                    encontrado = true;
                    break;
                }
            }
            if (!encontrado) {
                nuevos.add(new CreateChequeraTotalUseCase.NuevaChequeraTotal(facultadId, tipoChequeraId,
                        chequeraSerieId, total.productoId(), total.total(), BigDecimal.ZERO));
            }
        }
        if (!nuevos.isEmpty()) {
            createChequeraTotalUseCase.createAllDatos(nuevos);
        }
        entityManager.flush();
    }

    @Override
    public List<AlternativaLectivo> alternativasLectivo(Integer facultadId, Integer lectivoId,
                                                        Integer tipoChequeraId) {
        return getLectivoAlternativaByFacultadLectivoTipoUseCase
                .getLectivoAlternativaByFacultadLectivoTipo(facultadId, lectivoId, tipoChequeraId).stream()
                .map(alternativa -> new AlternativaLectivo(alternativa.getProductoId(), alternativa.getAlternativaId(),
                        alternativa.getTitulo(), alternativa.getCuotas()))
                .toList();
    }

    @Override
    public List<AlternativaSerie> alternativasSerie(Integer facultadId, Integer tipoChequeraId,
                                                    Long chequeraSerieId) {
        return getChequeraAlternativaUseCase
                .getChequeraAlternativaByChequeraWithoutAlternativa(facultadId, tipoChequeraId, chequeraSerieId)
                .stream()
                .map(alternativa -> new AlternativaSerie(alternativa.getChequeraAlternativaId(),
                        alternativa.getProductoId(), alternativa.getAlternativaId(), alternativa.getTitulo(),
                        alternativa.getCuotas()))
                .toList();
    }

    @Override
    public void guardarAlternativas(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                    List<AlternativaGuardar> alternativas) {
        if (alternativas == null || alternativas.isEmpty()) {
            entityManager.flush();
            return;
        }
        var existentes = getChequeraAlternativaUseCase
                .getChequeraAlternativaByChequeraWithoutAlternativa(facultadId, tipoChequeraId, chequeraSerieId);
        List<SaveAllChequeraAlternativaUseCase.NuevaChequeraAlternativa> nuevos = new ArrayList<>();
        boolean cambiosExistentes = false;
        for (AlternativaGuardar alternativa : alternativas) {
            String titulo = alternativa.titulo() == null ? "" : alternativa.titulo();
            int cuotas = alternativa.cuotas() == null ? 0 : alternativa.cuotas();
            boolean encontrado = false;
            for (var actual : existentes) {
                if (Objects.equals(actual.getProductoId(), alternativa.productoId())
                        && Objects.equals(actual.getAlternativaId(), alternativa.alternativaId())) {
                    actual.setTitulo(titulo);
                    actual.setCuotas(cuotas);
                    cambiosExistentes = true;
                    encontrado = true;
                    break;
                }
            }
            if (!encontrado) {
                nuevos.add(new SaveAllChequeraAlternativaUseCase.NuevaChequeraAlternativa(facultadId,
                        tipoChequeraId, chequeraSerieId, alternativa.productoId(), alternativa.alternativaId(),
                        titulo, cuotas));
            }
        }
        if (cambiosExistentes && !existentes.isEmpty()) {
            saveAllChequeraAlternativaUseCase.saveAllChequeraAlternativa(existentes);
        }
        if (!nuevos.isEmpty()) {
            saveAllChequeraAlternativaUseCase.saveAllDatos(nuevos);
        }
        entityManager.flush();
    }

    @Override
    public void actualizarVencimientosDebito(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                             List<CambioVencimiento> cambios) {
        if (cambios == null || cambios.isEmpty()) {
            return;
        }
        chequeraDebitoUseCase.actualizarVencimientos(facultadId, tipoChequeraId, chequeraSerieId,
                cambios.stream().map(cambio -> new ChequeraDebitoUseCase.CambioVencimiento(
                        cambio.productoId(), cambio.alternativaId(), cambio.cuotaId(),
                        cambio.fechaVencimiento())).toList());
    }

    @Override
    public void trackChequera(Long chequeraId) {
        chequeraFacadeUseCase.track(chequeraId);
    }

    @Override
    public void extenderDebito(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        chequeraFacadeUseCase.extendDebito(facultadId, tipoChequeraId, chequeraSerieId);
    }
}
