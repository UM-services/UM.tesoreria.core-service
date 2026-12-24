package um.tesoreria.core.hexagonal.cobranza.debito.domain.ports.in;

import um.tesoreria.core.hexagonal.cobranza.debito.domain.model.Debito;

import java.time.OffsetDateTime;
import java.util.List;

public interface GeneracionDebitoUseCase {

    List<Debito> findPendientes(OffsetDateTime desde, OffsetDateTime hasta, Boolean soloSantander,
                                Boolean soloOtrosBancos, Integer debitoTipoId);

    List<Debito> findNoEnviadosAltas(OffsetDateTime desde, OffsetDateTime hasta, Integer debitoTipoId);

    List<Debito> findByFechaEnvio(OffsetDateTime fechaEnvio, Boolean soloSantander, Boolean soloOtrosBancos,
                                  Integer debitoTipoId);

    List<Debito> findAllAsociados(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                  Integer productoId, Integer alternativaId, Integer cuotaId);

    boolean existsEnviadoByCuota(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                 Integer productoId, Integer alternativaId, Integer cuotaId,
                                 Integer debitoTipoId);

    void marcarFechaEnvio(Long debitoId, OffsetDateTime fechaEnvio);

    void actualizarCbu(Long debitoId, String cbu);

    void actualizarFechaVencimiento(Long debitoId, OffsetDateTime fechaVencimiento);

}
