package um.tesoreria.core.hexagonal.chequera.baja.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.DebitoBaja;
import um.tesoreria.core.hexagonal.chequera.baja.domain.ports.out.DebitoBajaRepository;
import um.tesoreria.core.hexagonal.cobranza.debito.domain.ports.in.ProcesoBajaDebitoUseCase;

import java.util.List;

@Component
@RequiredArgsConstructor
public class JpaDebitoBajaRepositoryAdapter implements DebitoBajaRepository {

    private final ProcesoBajaDebitoUseCase debitoUseCase;

    @Override
    public List<DebitoBaja> findAllAsociados(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                             Integer productoId, Integer alternativaId, Integer cuotaId) {
        return debitoUseCase.findAllAsociados(facultadId, tipoChequeraId, chequeraSerieId, productoId,
                        alternativaId, cuotaId)
                .stream().map(debito -> DebitoBaja.builder()
                        .debitoId(debito.getDebitoId())
                        .facultadId(debito.getFacultadId())
                        .tipoChequeraId(debito.getTipoChequeraId())
                        .chequeraSerieId(debito.getChequeraSerieId())
                        .productoId(debito.getProductoId())
                        .alternativaId(debito.getAlternativaId())
                        .cuotaId(debito.getCuotaId())
                        .fechaBaja(debito.getFechaBaja())
                        .build()).toList();
    }

    @Override
    public void limpiarFechaBaja(Long debitoId) {
        debitoUseCase.updateFechaBaja(debitoId, null);
    }

}
