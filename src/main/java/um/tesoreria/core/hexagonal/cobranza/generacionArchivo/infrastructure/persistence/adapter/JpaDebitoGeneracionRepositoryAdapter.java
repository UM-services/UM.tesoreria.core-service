package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.cobranza.debito.domain.ports.in.GeneracionDebitoUseCase;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.DebitoPendiente;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.ports.out.DebitoGeneracionRepository;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Adaptador del slice sobre la tabla {@code debito}. Reutiliza el puerto público de débito y sólo
 * modifica los campos de la generación (CBU, fecha de envío y fecha de vencimiento).
 */
@Component
@RequiredArgsConstructor
public class JpaDebitoGeneracionRepositoryAdapter implements DebitoGeneracionRepository {

    private final GeneracionDebitoUseCase generacionDebitoUseCase;

    @Override
    public List<DebitoPendiente> findPendientes(OffsetDateTime desde, OffsetDateTime hasta,
                                                boolean soloSantander, boolean soloOtrosBancos,
                                                Integer debitoTipoId) {
        return generacionDebitoUseCase.findPendientes(desde, hasta, soloSantander, soloOtrosBancos, debitoTipoId)
                .stream().map(d -> debito(d.getDebitoId(), d.getFacultadId(), d.getTipoChequeraId(),
                        d.getChequeraSerieId(), d.getProductoId(), d.getAlternativaId(), d.getCuotaId(),
                        d.getDebitoTipoId(), d.getCbu(), d.getNumeroTarjeta(), d.getFechaVencimiento(),
                        d.getFechaEnvio(), d.getFechaBaja(), d.getRechazado())).toList();
    }

    @Override
    public List<DebitoPendiente> findNoEnviadosAltas(OffsetDateTime desde, OffsetDateTime hasta,
                                                     Integer debitoTipoId) {
        return generacionDebitoUseCase.findNoEnviadosAltas(desde, hasta, debitoTipoId)
                .stream().map(d -> debito(d.getDebitoId(), d.getFacultadId(), d.getTipoChequeraId(),
                        d.getChequeraSerieId(), d.getProductoId(), d.getAlternativaId(), d.getCuotaId(),
                        d.getDebitoTipoId(), d.getCbu(), d.getNumeroTarjeta(), d.getFechaVencimiento(),
                        d.getFechaEnvio(), d.getFechaBaja(), d.getRechazado())).toList();
    }

    @Override
    public List<DebitoPendiente> findByFechaEnvio(OffsetDateTime fechaEnvio, boolean soloSantander,
                                                  boolean soloOtrosBancos, Integer debitoTipoId) {
        return generacionDebitoUseCase.findByFechaEnvio(fechaEnvio, soloSantander, soloOtrosBancos, debitoTipoId)
                .stream().map(d -> debito(d.getDebitoId(), d.getFacultadId(), d.getTipoChequeraId(),
                        d.getChequeraSerieId(), d.getProductoId(), d.getAlternativaId(), d.getCuotaId(),
                        d.getDebitoTipoId(), d.getCbu(), d.getNumeroTarjeta(), d.getFechaVencimiento(),
                        d.getFechaEnvio(), d.getFechaBaja(), d.getRechazado())).toList();
    }

    @Override
    public List<DebitoPendiente> findAllAsociados(Integer facultadId, Integer tipoChequeraId,
                                                  Long chequeraSerieId, Integer productoId,
                                                  Integer alternativaId, Integer cuotaId) {
        return generacionDebitoUseCase.findAllAsociados(facultadId, tipoChequeraId, chequeraSerieId,
                        productoId, alternativaId, cuotaId)
                .stream().map(d -> debito(d.getDebitoId(), d.getFacultadId(), d.getTipoChequeraId(),
                        d.getChequeraSerieId(), d.getProductoId(), d.getAlternativaId(), d.getCuotaId(),
                        d.getDebitoTipoId(), d.getCbu(), d.getNumeroTarjeta(), d.getFechaVencimiento(),
                        d.getFechaEnvio(), d.getFechaBaja(), d.getRechazado())).toList();
    }

    @Override
    public boolean existsEnviadoByCuota(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                        Integer productoId, Integer alternativaId, Integer cuotaId,
                                        Integer debitoTipoId) {
        return generacionDebitoUseCase.existsEnviadoByCuota(facultadId, tipoChequeraId, chequeraSerieId,
                productoId, alternativaId, cuotaId, debitoTipoId);
    }

    @Override
    public void marcarFechaEnvio(Long debitoId, OffsetDateTime fechaEnvio) {
        generacionDebitoUseCase.marcarFechaEnvio(debitoId, fechaEnvio);
    }

    @Override
    public void actualizarCbu(Long debitoId, String cbu) {
        generacionDebitoUseCase.actualizarCbu(debitoId, cbu);
    }

    @Override
    public void actualizarFechaVencimiento(Long debitoId, OffsetDateTime fechaVencimiento) {
        generacionDebitoUseCase.actualizarFechaVencimiento(debitoId, fechaVencimiento);
    }

    private DebitoPendiente debito(Long debitoId, Integer facultadId, Integer tipoChequeraId,
                                   Long chequeraSerieId, Integer productoId, Integer alternativaId,
                                   Integer cuotaId, Integer debitoTipoId, String cbu, String numeroTarjeta,
                                   OffsetDateTime fechaVencimiento, OffsetDateTime fechaEnvio,
                                   OffsetDateTime fechaBaja, Byte rechazado) {
        return DebitoPendiente.builder()
                .debitoId(debitoId)
                .facultadId(facultadId)
                .tipoChequeraId(tipoChequeraId)
                .chequeraSerieId(chequeraSerieId)
                .productoId(productoId)
                .alternativaId(alternativaId)
                .cuotaId(cuotaId)
                .debitoTipoId(debitoTipoId)
                .cbu(cbu)
                .numeroTarjeta(numeroTarjeta)
                .fechaVencimiento(fechaVencimiento)
                .fechaEnvio(fechaEnvio)
                .fechaBaja(fechaBaja)
                .rechazado(rechazado)
                .build();
    }

}
