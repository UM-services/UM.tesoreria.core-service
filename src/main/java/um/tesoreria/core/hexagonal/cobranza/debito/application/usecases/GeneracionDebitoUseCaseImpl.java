package um.tesoreria.core.hexagonal.cobranza.debito.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.cobranza.debito.application.service.DebitoService;
import um.tesoreria.core.hexagonal.cobranza.debito.domain.model.Debito;
import um.tesoreria.core.hexagonal.cobranza.debito.domain.ports.in.GeneracionDebitoUseCase;

import java.time.OffsetDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GeneracionDebitoUseCaseImpl implements GeneracionDebitoUseCase {

    private final DebitoService debitoService;

    @Override
    public List<Debito> findPendientes(OffsetDateTime desde, OffsetDateTime hasta, Boolean soloSantander,
                                       Boolean soloOtrosBancos, Integer debitoTipoId) {
        return debitoService.findAllPendientes(desde, hasta, soloSantander, soloOtrosBancos, debitoTipoId);
    }

    @Override
    public List<Debito> findNoEnviadosAltas(OffsetDateTime desde, OffsetDateTime hasta, Integer debitoTipoId) {
        return debitoService.findAllNoEnviadosAltas(desde, hasta, debitoTipoId);
    }

    @Override
    public List<Debito> findByFechaEnvio(OffsetDateTime fechaEnvio, Boolean soloSantander, Boolean soloOtrosBancos,
                                         Integer debitoTipoId) {
        return debitoService.findAllByFechaEnvio(fechaEnvio, soloSantander, soloOtrosBancos, debitoTipoId);
    }

    @Override
    public List<Debito> findAllAsociados(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                         Integer productoId, Integer alternativaId, Integer cuotaId) {
        return debitoService.findAllAsociados(facultadId, tipoChequeraId, chequeraSerieId, productoId,
                alternativaId, cuotaId);
    }

    @Override
    public boolean existsEnviadoByCuota(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                        Integer productoId, Integer alternativaId, Integer cuotaId,
                                        Integer debitoTipoId) {
        return !debitoService.findAllByEnviados(facultadId, tipoChequeraId, chequeraSerieId, productoId,
                alternativaId, debitoTipoId).isEmpty();
    }

    @Override
    public void marcarFechaEnvio(Long debitoId, OffsetDateTime fechaEnvio) {
        Debito debito = debitoService.findByDebitoId(debitoId);
        debito.setFechaEnvio(fechaEnvio);
        debitoService.update(debito, debitoId);
    }

    @Override
    public void actualizarCbu(Long debitoId, String cbu) {
        Debito debito = debitoService.findByDebitoId(debitoId);
        debito.setCbu(cbu);
        debitoService.update(debito, debitoId);
    }

    @Override
    public void actualizarFechaVencimiento(Long debitoId, OffsetDateTime fechaVencimiento) {
        Debito debito = debitoService.findByDebitoId(debitoId);
        debito.setFechaVencimiento(fechaVencimiento);
        debitoService.update(debito, debitoId);
    }

}
