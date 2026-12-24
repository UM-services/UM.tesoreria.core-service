package um.tesoreria.core.hexagonal.cobranza.debito.domain.ports.in;

import um.tesoreria.core.hexagonal.cobranza.debito.domain.model.Debito;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Operaciones de débito que necesitan otros slices (por ejemplo el alta/extensión de chequeras)
 * sin acoplarse al servicio de aplicación del slice de débito.
 */
public interface ChequeraDebitoUseCase {

    List<Debito> findAllByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    Optional<Debito> findOptionalLastByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                                 Integer alternativaId);

    List<Debito> findAllByAlternativa(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                      Integer alternativaId, Integer debitoTipoId);

    Debito addDebito(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Long chequeraId,
                     Integer productoId, Integer alternativaId, Integer cuotaId, OffsetDateTime fechaVencimiento,
                     Integer debitoTipoId, String cbu, String numeroTarjeta, String observaciones);

    List<Debito> findAllByCbu(String cbu, Integer debitoTipoId);

    List<Debito> findAllByVisa(String numeroTarjeta, Integer debitoTipoId);

    void actualizarVencimientos(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                List<CambioVencimiento> cambios);

    Optional<Debito> findOptionalByDebitoId(Long debitoId);

    Optional<Debito> findOptionalByCuota(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                         Integer productoId, Integer alternativaId, Integer cuotaId,
                                         Integer debitoTipoId);

    void marcarArchivoBanco(Long debitoId, Long archivoBancoId);

    void marcarRechazado(Long debitoId, String motivoRechazo, Long archivoBancoId);

    List<Debito> findAllByArchivoBancoIds(Collection<Long> archivoBancoIds);

    record CambioVencimiento(Integer productoId, Integer alternativaId, Integer cuotaId,
                             OffsetDateTime fechaVencimiento) {
    }

}
