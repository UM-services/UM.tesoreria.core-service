package um.tesoreria.core.hexagonal.mercadoPagoContext.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GetChequeraCuotaEscalarUseCase;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.MercadoPagoChequeraCuota;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.MercadoPagoReservaVacante;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.out.MercadoPagoContextoReferenciaGateway;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.ports.in.GetReservaVacanteEscalarUseCase;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class MercadoPagoContextoReferenciaGatewayAdapter implements MercadoPagoContextoReferenciaGateway {

    private final GetChequeraCuotaEscalarUseCase getChequeraCuotaEscalarUseCase;
    private final GetReservaVacanteEscalarUseCase getReservaVacanteEscalarUseCase;

    @Override
    public Optional<MercadoPagoChequeraCuota> findChequeraCuota(Long chequeraCuotaId) {
        if (chequeraCuotaId == null) {
            return Optional.empty();
        }
        return getChequeraCuotaEscalarUseCase.getById(chequeraCuotaId)
                .map(c -> MercadoPagoChequeraCuota.builder()
                        .chequeraCuotaId(c.getChequeraCuotaId())
                        .chequeraId(c.getChequeraId())
                        .facultadId(c.getFacultadId())
                        .tipoChequeraId(c.getTipoChequeraId())
                        .chequeraSerieId(c.getChequeraSerieId())
                        .productoId(c.getProductoId())
                        .alternativaId(c.getAlternativaId())
                        .cuotaId(c.getCuotaId())
                        .mes(c.getMes())
                        .anho(c.getAnho())
                        .arancelTipoId(c.getArancelTipoId())
                        .vencimiento1(c.getVencimiento1())
                        .importe1(c.getImporte1())
                        .importe1Original(c.getImporte1Original())
                        .vencimiento2(c.getVencimiento2())
                        .importe2(c.getImporte2())
                        .importe2Original(c.getImporte2Original())
                        .vencimiento3(c.getVencimiento3())
                        .importe3(c.getImporte3())
                        .importe3Original(c.getImporte3Original())
                        .codigoBarras(c.getCodigoBarras())
                        .i2Of5(c.getI2Of5())
                        .pagado(c.getPagado())
                        .baja(c.getBaja())
                        .manual(c.getManual())
                        .compensada(c.getCompensada())
                        .tramoId(c.getTramoId())
                        .build());
    }

    @Override
    public Optional<MercadoPagoReservaVacante> findReservaVacante(UUID reservaVacanteId) {
        if (reservaVacanteId == null) {
            return Optional.empty();
        }
        return getReservaVacanteEscalarUseCase.getById(reservaVacanteId)
                .map(r -> MercadoPagoReservaVacante.builder()
                        .reservaVacanteId(r.getReservaVacanteId())
                        .personaUniqueId(r.getPersonaUniqueId())
                        .campanhaId(r.getCampanhaId())
                        .estado(r.getEstado())
                        .importe(r.getImporte())
                        .vencimiento(r.getVencimiento())
                        .notificacionPago(r.getNotificacionPago())
                        .created(r.getCreated())
                        .updated(r.getUpdated())
                        .build());
    }

}
