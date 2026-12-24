package um.tesoreria.core.hexagonal.cobranza.importacionPago.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.cobranza.debito.domain.ports.in.ChequeraDebitoUseCase;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.model.DebitoCobranza;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.ports.out.DebitoCobranzaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Adaptador del slice sobre la tabla {@code debito}.
 *
 * <p>Usa el puerto público de cobranza/debito. Las actualizaciones cambian sólo los campos de la
 * importación (rechazo, motivo y fila de archivo), sin reconstruir el resto del débito.</p>
 */
@Component
@RequiredArgsConstructor
public class JpaDebitoCobranzaRepositoryAdapter implements DebitoCobranzaRepository {

    private final ChequeraDebitoUseCase chequeraDebitoUseCase;

    @Override
    public Optional<DebitoCobranza> findById(Long debitoId) {
        return chequeraDebitoUseCase.findOptionalByDebitoId(debitoId).map(debito -> DebitoCobranza.builder()
                .debitoId(debito.getDebitoId())
                .facultadId(debito.getFacultadId())
                .tipoChequeraId(debito.getTipoChequeraId())
                .chequeraSerieId(debito.getChequeraSerieId())
                .productoId(debito.getProductoId())
                .alternativaId(debito.getAlternativaId())
                .cuotaId(debito.getCuotaId())
                .debitoTipoId(debito.getDebitoTipoId())
                .rechazado(debito.getRechazado())
                .motivoRechazo(debito.getMotivoRechazo())
                .archivoBancoId(debito.getArchivoBancoId())
                .fechaVencimiento(debito.getFechaVencimiento())
                .fechaEnvio(debito.getFechaEnvio())
                .build());
    }

    @Override
    public Optional<DebitoCobranza> findByCuota(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                                Integer productoId, Integer alternativaId, Integer cuotaId,
                                                Integer debitoTipoId) {
        return chequeraDebitoUseCase.findOptionalByCuota(facultadId, tipoChequeraId, chequeraSerieId, productoId,
                alternativaId, cuotaId, debitoTipoId).map(debito -> DebitoCobranza.builder()
                .debitoId(debito.getDebitoId())
                .facultadId(debito.getFacultadId())
                .tipoChequeraId(debito.getTipoChequeraId())
                .chequeraSerieId(debito.getChequeraSerieId())
                .productoId(debito.getProductoId())
                .alternativaId(debito.getAlternativaId())
                .cuotaId(debito.getCuotaId())
                .debitoTipoId(debito.getDebitoTipoId())
                .rechazado(debito.getRechazado())
                .motivoRechazo(debito.getMotivoRechazo())
                .archivoBancoId(debito.getArchivoBancoId())
                .fechaVencimiento(debito.getFechaVencimiento())
                .fechaEnvio(debito.getFechaEnvio())
                .build());
    }

    @Override
    public void marcarArchivoBanco(Long debitoId, Long archivoBancoId) {
        chequeraDebitoUseCase.marcarArchivoBanco(debitoId, archivoBancoId);
    }

    @Override
    public void marcarRechazado(Long debitoId, String motivoRechazo, Long archivoBancoId) {
        chequeraDebitoUseCase.marcarRechazado(debitoId, motivoRechazo, archivoBancoId);
    }

    @Override
    public List<DebitoCobranza> findAllByArchivoBancoIds(Collection<Long> archivoBancoIds) {
        if (archivoBancoIds == null || archivoBancoIds.isEmpty()) {
            return List.of();
        }
        return chequeraDebitoUseCase.findAllByArchivoBancoIds(archivoBancoIds).stream()
                .map(debito -> DebitoCobranza.builder()
                        .debitoId(debito.getDebitoId())
                        .facultadId(debito.getFacultadId())
                        .tipoChequeraId(debito.getTipoChequeraId())
                        .chequeraSerieId(debito.getChequeraSerieId())
                        .productoId(debito.getProductoId())
                        .alternativaId(debito.getAlternativaId())
                        .cuotaId(debito.getCuotaId())
                        .debitoTipoId(debito.getDebitoTipoId())
                        .rechazado(debito.getRechazado())
                        .motivoRechazo(debito.getMotivoRechazo())
                        .archivoBancoId(debito.getArchivoBancoId())
                        .fechaVencimiento(debito.getFechaVencimiento())
                        .fechaEnvio(debito.getFechaEnvio())
                        .build())
                .toList();
    }

}
