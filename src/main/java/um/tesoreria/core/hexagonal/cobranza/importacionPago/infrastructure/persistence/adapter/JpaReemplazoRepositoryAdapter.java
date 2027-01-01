package um.tesoreria.core.hexagonal.cobranza.importacionPago.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.ports.in.ChequeraReemplazoPersistenceUseCase;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.model.ReemplazoCuota;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.model.ReemplazoPago;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.model.ReemplazoSerie;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.ports.out.ReemplazoRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaReemplazoRepositoryAdapter implements ReemplazoRepository {

    private final ChequeraReemplazoPersistenceUseCase useCase;

    @Override
    public Optional<ReemplazoSerie> findSerieByUnique(Integer facultadId, Integer tipoChequeraId,
                                                      Long chequeraSerieId) {
        var encontrada = useCase.findSerieByUnique(facultadId, tipoChequeraId, chequeraSerieId);
        if (encontrada == null || encontrada.isEmpty()) return Optional.empty();
        var e = encontrada.get();
        return Optional.of(ReemplazoSerie.builder()
                .chequeraReemplazoId(e.getChequeraReemplazoId())
                .facultadId(e.getFacultadId()).tipoChequeraId(e.getTipoChequeraId())
                .chequeraSerieId(e.getChequeraSerieId()).alternativaId(e.getAlternativaId())
                .personaId(e.getPersonaId()).documentoId(e.getDocumentoId())
                .lectivoId(e.getLectivoId()).geograficaId(e.getGeograficaId())
                .build());
    }

    @Override
    public Optional<ReemplazoCuota> findCuotaByUnique(Integer facultadId, Integer tipoChequeraId,
                                                      Long chequeraSerieId, Integer productoId, Integer alternativaId,
                                                      Integer cuotaId) {
        var encontrada = useCase.findCuotaByUnique(facultadId, tipoChequeraId, chequeraSerieId, productoId,
                alternativaId, cuotaId);
        if (encontrada == null || encontrada.isEmpty()) return Optional.empty();
        var e = encontrada.get();
        return Optional.of(ReemplazoCuota.builder()
                .clave(e.getChequeraCuotaReemplazoId()).facultadId(e.getFacultadId())
                .tipoChequeraId(e.getTipoChequeraId()).chequeraSerieId(e.getChequeraSerieId())
                .productoId(e.getProductoId()).alternativaId(e.getAlternativaId()).cuotaId(e.getCuotaId())
                .mes(e.getMes()).anho(e.getAnho()).vencimiento1(e.getVencimiento1()).importe1(e.getImporte1())
                .importe2(e.getImporte2()).importe3(e.getImporte3()).pagado(e.getPagado()).baja(e.getBaja())
                .build());
    }

    @Override
    public boolean existsPagoByCuota(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                     Integer productoId, Integer alternativaId, Integer cuotaId) {
        return useCase.existsPagoByCuota(facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId,
                cuotaId);
    }

    @Override
    public int nextOrden(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId,
                         Integer alternativaId, Integer cuotaId) {
        return useCase.nextOrden(facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId, cuotaId);
    }

    @Override
    public ReemplazoPago savePago(ReemplazoPago pago) {
        var saved = useCase.savePago(pago.getClave(), pago.getFacultadId(), pago.getTipoChequeraId(),
                pago.getChequeraSerieId(), pago.getProductoId(), pago.getAlternativaId(), pago.getCuotaId(),
                pago.getOrden(), pago.getMes(), pago.getAnho(), pago.getFecha(), pago.getAcreditacion(),
                pago.getImporte(), pago.getPath(), pago.getArchivo(), pago.getObservaciones(),
                pago.getArchivoBancoId(), pago.getArchivoBancoIdAcreditacion(), pago.getVerificador(),
                pago.getTipoPagoId());
        return ReemplazoPago.builder()
                .clave(saved.getChequeraPagoReemplazoId()).facultadId(saved.getFacultadId())
                .tipoChequeraId(saved.getTipoChequeraId()).chequeraSerieId(saved.getChequeraSerieId())
                .productoId(saved.getProductoId()).alternativaId(saved.getAlternativaId()).cuotaId(saved.getCuotaId())
                .orden(saved.getOrden()).mes(saved.getMes()).anho(saved.getAnho()).fecha(saved.getFecha())
                .acreditacion(saved.getAcreditacion()).importe(saved.getImporte()).path(saved.getPath())
                .archivo(saved.getArchivo()).observaciones(saved.getObservaciones())
                .archivoBancoId(saved.getArchivoBancoId())
                .archivoBancoIdAcreditacion(saved.getArchivoBancoIdAcreditacion())
                .verificador(saved.getVerificador()).tipoPagoId(saved.getTipoPagoId()).build();
    }

    @Override
    public List<ReemplazoPago> findAllPagosByArchivo(String archivo) {
        var source = useCase.findPagosByArchivo(archivo);
        List<ReemplazoPago> result = new ArrayList<>();
        for (var e : source) {
            result.add(ReemplazoPago.builder()
                    .clave(e.getChequeraPagoReemplazoId()).facultadId(e.getFacultadId())
                    .tipoChequeraId(e.getTipoChequeraId()).chequeraSerieId(e.getChequeraSerieId())
                    .productoId(e.getProductoId()).alternativaId(e.getAlternativaId()).cuotaId(e.getCuotaId())
                    .orden(e.getOrden()).mes(e.getMes()).anho(e.getAnho()).fecha(e.getFecha())
                    .acreditacion(e.getAcreditacion()).importe(e.getImporte()).path(e.getPath()).archivo(e.getArchivo())
                    .observaciones(e.getObservaciones()).archivoBancoId(e.getArchivoBancoId())
                    .archivoBancoIdAcreditacion(e.getArchivoBancoIdAcreditacion()).verificador(e.getVerificador())
                    .tipoPagoId(e.getTipoPagoId()).build());
        }
        return result;
    }

    @Override
    public List<ReemplazoPago> findAllPagosByCuota(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                                   Integer productoId, Integer alternativaId, Integer cuotaId) {
        var source = useCase.findPagosByCuota(facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId,
                cuotaId);
        List<ReemplazoPago> result = new ArrayList<>();
        for (var e : source) {
            result.add(ReemplazoPago.builder()
                    .clave(e.getChequeraPagoReemplazoId()).facultadId(e.getFacultadId())
                    .tipoChequeraId(e.getTipoChequeraId()).chequeraSerieId(e.getChequeraSerieId())
                    .productoId(e.getProductoId()).alternativaId(e.getAlternativaId()).cuotaId(e.getCuotaId())
                    .orden(e.getOrden()).mes(e.getMes()).anho(e.getAnho()).fecha(e.getFecha())
                    .acreditacion(e.getAcreditacion()).importe(e.getImporte()).path(e.getPath()).archivo(e.getArchivo())
                    .observaciones(e.getObservaciones()).archivoBancoId(e.getArchivoBancoId())
                    .archivoBancoIdAcreditacion(e.getArchivoBancoIdAcreditacion()).verificador(e.getVerificador())
                    .tipoPagoId(e.getTipoPagoId()).build());
        }
        return result;
    }

    @Override
    public List<ReemplazoCuota> findCuotasByPeriodo(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                                    Integer productoId, Integer cuotaId, Integer mes, Integer anho) {
        var source = useCase.findCuotasByPeriodo(facultadId, tipoChequeraId, chequeraSerieId, productoId, cuotaId,
                mes == null ? 0 : mes, anho == null ? 0 : anho);
        List<ReemplazoCuota> result = new ArrayList<>();
        for (var e : source) {
            if (e != null) result.add(ReemplazoCuota.builder()
                    .clave(e.getChequeraCuotaReemplazoId()).facultadId(e.getFacultadId())
                    .tipoChequeraId(e.getTipoChequeraId()).chequeraSerieId(e.getChequeraSerieId())
                    .productoId(e.getProductoId()).alternativaId(e.getAlternativaId()).cuotaId(e.getCuotaId())
                    .mes(e.getMes()).anho(e.getAnho()).vencimiento1(e.getVencimiento1()).importe1(e.getImporte1())
                    .importe2(e.getImporte2()).importe3(e.getImporte3()).pagado(e.getPagado()).baja(e.getBaja())
                    .build());
        }
        return result;
    }

    @Override
    public void deletePagosByArchivo(String archivo) {
        useCase.deletePagosByArchivo(archivo);
    }

    @Override
    public ReemplazoCuota saveCuota(ReemplazoCuota cuota) {
        useCase.updateCuotaPagado(cuota.getClave(), cuota.getPagado());
        var actualizada = useCase.findCuotaByUnique(cuota.getFacultadId(), cuota.getTipoChequeraId(),
                cuota.getChequeraSerieId(), cuota.getProductoId(), cuota.getAlternativaId(), cuota.getCuotaId());
        if (actualizada == null || actualizada.isEmpty()) return null;
        var e = actualizada.get();
        return ReemplazoCuota.builder()
                .clave(e.getChequeraCuotaReemplazoId()).facultadId(e.getFacultadId())
                .tipoChequeraId(e.getTipoChequeraId()).chequeraSerieId(e.getChequeraSerieId())
                .productoId(e.getProductoId()).alternativaId(e.getAlternativaId()).cuotaId(e.getCuotaId())
                .mes(e.getMes()).anho(e.getAnho()).vencimiento1(e.getVencimiento1()).importe1(e.getImporte1())
                .importe2(e.getImporte2()).importe3(e.getImporte3()).pagado(e.getPagado()).baja(e.getBaja())
                .build();
    }

    @Override
    public void recalculateTotal(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId,
                                 Integer alternativaId) {
        useCase.recalculateTotal(facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId);
    }
}
