package um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service.ChequeraCuotaDeudaService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service.ChequeraCuotaService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaDeuda;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.ChequeraCuotaDeudaQueryUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaDeudaRepository;

import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ChequeraCuotaDeudaQueryUseCaseImpl implements ChequeraCuotaDeudaQueryUseCase {

    private final ChequeraCuotaDeudaService deudaService;
    private final ChequeraCuotaService chequeraCuotaService;
    private final ChequeraCuotaDeudaRepository repository;

    @Override
    public List<ChequeraCuotaDeuda> findAllByRango(OffsetDateTime desde, OffsetDateTime hasta) {
        return deudaService.findAllByRango(desde, hasta, false, null, chequeraCuotaService);
    }

    @Override
    public List<ChequeraCuotaDeuda> findAllByRango(OffsetDateTime desde, OffsetDateTime hasta, Boolean reduced,
                                                   Integer page, Integer size) {
        return deudaService.findAllByRango(desde, hasta, reduced,
                page == null || size == null ? null : PageRequest.of(page, size), chequeraCuotaService);
    }

    @Override
    public List<ChequeraCuotaDeuda> findAllByGrupoRango(Integer grupo, OffsetDateTime desde, OffsetDateTime hasta) {
        return deudaService.findAllByGrupoRango(grupo, desde, hasta, false, null, chequeraCuotaService);
    }

    @Override
    public List<ChequeraCuotaDeuda> findAllMacroByRango(OffsetDateTime desde, OffsetDateTime hasta) {
        return deudaService.findAllMacroByRango(desde, hasta, chequeraCuotaService);
    }

    @Override
    public List<ChequeraCuotaDeuda> findAllByChequeraSerieGeograficaIdAndMesAndAnhoAndBajaAndPagadoAndImporte1GreaterThan(
            Integer geograficaId, Integer mes, Integer anho, Byte baja, Byte pagado, BigDecimal importe) {
        return repository
                .findAllByChequeraSerieGeograficaIdAndMesAndAnhoAndBajaAndPagadoAndImporte1GreaterThan(
                        geograficaId, mes, anho, baja, pagado, importe);
    }

    @Override
    public List<ChequeraCuotaDeuda> findAllByFacultadIdAndChequeraSerieLectivoIdAndMesAndAnhoAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
            Integer facultadId, Integer lectivoId, Integer mes, Integer anho, Byte baja, Byte pagado,
            OffsetDateTime vencimiento, BigDecimal importe) {
        return repository
                .findAllByFacultadIdAndChequeraSerieLectivoIdAndMesAndAnhoAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
                        facultadId, lectivoId, mes, anho, baja, pagado, vencimiento, importe);
    }

    @Override
    public List<ChequeraCuotaDeuda> findAllByFacultadIdAndChequeraSerieLectivoIdAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
            Integer facultadId, Integer lectivoId, Byte baja, Byte pagado, OffsetDateTime vencimiento,
            BigDecimal importe) {
        return repository
                .findAllByFacultadIdAndChequeraSerieLectivoIdAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
                        facultadId, lectivoId, baja, pagado, vencimiento, importe);
    }

}
