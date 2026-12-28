package um.tesoreria.core.hexagonal.cobranza.importacionPago.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.FindAllCuotasByChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GetChequeraCuotaByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GetChequeraCuotaByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.UpdateChequeraCuotaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.CreateChequeraPagoImportacionUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.DeletePagosByArchivoUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.FindPagosByArchivoUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.FindPagosByCuotaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.GetChequeraPagoByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.GetNextOrdenUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.MarcarPagoCuotaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.UpdateChequeraPagoUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByUniqueUseCase;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.model.CuotaImportacion;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.model.PagoImportacion;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.model.SerieImportacion;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.ports.out.ImportacionChequeraGateway;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaImportacionChequeraGatewayAdapter implements ImportacionChequeraGateway {

    private final GetChequeraSerieByUniqueUseCase getChequeraSerieByUniqueUseCase;
    private final FindAllCuotasByChequeraUseCase findCuotasByChequeraUseCase;
    private final GetChequeraCuotaByUniqueUseCase getChequeraCuotaByUniqueUseCase;
    private final GetChequeraCuotaByIdUseCase getChequeraCuotaByIdUseCase;
    private final UpdateChequeraCuotaUseCase updateChequeraCuotaUseCase;
    private final FindPagosByArchivoUseCase findPagosByArchivoUseCase;
    private final DeletePagosByArchivoUseCase deletePagosByArchivoUseCase;
    private final CreateChequeraPagoImportacionUseCase createChequeraPagoImportacionUseCase;
    private final FindPagosByCuotaUseCase findPagosByCuotaUseCase;
    private final GetChequeraPagoByIdUseCase getChequeraPagoByIdUseCase;
    private final UpdateChequeraPagoUseCase updateChequeraPagoUseCase;
    private final GetNextOrdenUseCase getNextOrdenUseCase;
    private final MarcarPagoCuotaUseCase marcarPagoCuotaUseCase;

    @Override
    public Optional<SerieImportacion> findSerieByUnique(Integer facultadId, Integer tipoChequeraId,
                                                        Long chequeraSerieId) {
        return getChequeraSerieByUniqueUseCase.getByUnique(facultadId, tipoChequeraId, chequeraSerieId)
                .map(serie -> new SerieImportacion(
                        serie.getAlternativaId(),
                        serie.getFacultad() == null ? null : serie.getFacultad().getNombre(),
                        serie.getTipoChequera() == null ? null : serie.getTipoChequera().getNombre(),
                        serie.getGeografica() == null ? null : serie.getGeografica().getNombre(),
                        serie.getPersona() == null ? null : personaNombre(
                                serie.getPersona().getApellido(), serie.getPersona().getNombre())));
    }

    @Override
    public List<CuotaImportacion> findCuotasByChequera(Integer facultadId, Integer tipoChequeraId,
                                                       Long chequeraSerieId) {
        return findCuotasByChequeraUseCase.findAllByChequera(facultadId, tipoChequeraId, chequeraSerieId).stream()
                .map(cuota -> mapCuota(cuota.getChequeraCuotaId(), cuota.getFacultadId(),
                        cuota.getTipoChequeraId(), cuota.getChequeraSerieId(), cuota.getProductoId(),
                        cuota.getAlternativaId(), cuota.getCuotaId(), cuota.getMes(), cuota.getAnho(),
                        cuota.getVencimiento1(), cuota.getImporte1(), cuota.getImporte2(), cuota.getImporte3(),
                        cuota.getProducto() == null ? null : cuota.getProducto().getNombre()))
                .toList();
    }

    @Override
    public Optional<CuotaImportacion> findCuotaByUnique(Integer facultadId, Integer tipoChequeraId,
                                                        Long chequeraSerieId, Integer productoId,
                                                        Integer alternativaId, Integer cuotaId) {
        return getChequeraCuotaByUniqueUseCase.getChequeraCuotaByUnique(facultadId, tipoChequeraId,
                        chequeraSerieId, productoId, alternativaId, cuotaId)
                .map(cuota -> mapCuota(cuota.getChequeraCuotaId(), cuota.getFacultadId(),
                        cuota.getTipoChequeraId(), cuota.getChequeraSerieId(), cuota.getProductoId(),
                        cuota.getAlternativaId(), cuota.getCuotaId(), cuota.getMes(), cuota.getAnho(),
                        cuota.getVencimiento1(), cuota.getImporte1(), cuota.getImporte2(), cuota.getImporte3(),
                        cuota.getProducto() == null ? null : cuota.getProducto().getNombre()));
    }

    @Override
    public void actualizarImporte1Cuota(Long chequeraCuotaId, BigDecimal importe1) {
        var cuota = getChequeraCuotaByIdUseCase.getChequeraCuotaById(chequeraCuotaId)
                .orElseThrow(() -> new IllegalArgumentException("Cannot find ChequeraCuota " + chequeraCuotaId));
        cuota.setImporte1(importe1);
        updateChequeraCuotaUseCase.update(cuota, chequeraCuotaId);
    }

    @Override
    public List<PagoImportacion> findPagosByArchivo(String archivo) {
        return findPagosByArchivoUseCase.findPagosByArchivo(archivo).stream()
                .map(pago -> mapPago(pago.getChequeraPagoId(), pago.getFacultadId(), pago.getTipoChequeraId(),
                        pago.getChequeraSerieId(), pago.getProductoId(), pago.getAlternativaId(),
                        pago.getCuotaId(), pago.getOrden(), pago.getMes(), pago.getAnho(), pago.getFecha(),
                        pago.getAcreditacion(), pago.getImporte(), pago.getPath(), pago.getArchivo(),
                        pago.getObservaciones(), pago.getArchivoBancoId(),
                        pago.getArchivoBancoIdAcreditacion(), pago.getVerificador(), pago.getTipoPagoId()))
                .toList();
    }

    @Override
    public void deletePagosByArchivo(String archivo) {
        deletePagosByArchivoUseCase.deletePagosByArchivo(archivo);
    }

    @Override
    public void createPago(PagoImportacion pago) {
        createChequeraPagoImportacionUseCase.createChequeraPago(
                new CreateChequeraPagoImportacionUseCase.Request(
                        pago.getFacultadId(),
                        pago.getTipoChequeraId(),
                        pago.getChequeraSerieId(),
                        pago.getProductoId(),
                        pago.getAlternativaId(),
                        pago.getCuotaId(),
                        pago.getOrden(),
                        pago.getMes(),
                        pago.getAnho(),
                        pago.getFecha(),
                        pago.getAcreditacion(),
                        pago.getImporte(),
                        pago.getPath(),
                        pago.getArchivo(),
                        pago.getObservaciones(),
                        pago.getArchivoBancoId(),
                        pago.getArchivoBancoIdAcreditacion(),
                        pago.getVerificador(),
                        pago.getTipoPagoId()));
    }

    @Override
    public void updatePagoAcreditacion(PagoImportacion pago) {
        if (pago.getChequeraPagoId() == null) {
            return;
        }
        getChequeraPagoByIdUseCase.getChequeraPagoById(pago.getChequeraPagoId()).ifPresent(actual -> {
            actual.setAcreditacion(pago.getAcreditacion());
            actual.setArchivoBancoIdAcreditacion(pago.getArchivoBancoIdAcreditacion());
            updateChequeraPagoUseCase.updateChequeraPago(actual);
        });
    }

    @Override
    public List<PagoImportacion> findPagosByCuota(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                                  Integer productoId, Integer alternativaId, Integer cuotaId) {
        return findPagosByCuotaUseCase.findPagosByCuota(facultadId, tipoChequeraId, chequeraSerieId, productoId,
                        alternativaId, cuotaId).stream()
                .map(pago -> mapPago(pago.getChequeraPagoId(), pago.getFacultadId(), pago.getTipoChequeraId(),
                        pago.getChequeraSerieId(), pago.getProductoId(), pago.getAlternativaId(),
                        pago.getCuotaId(), pago.getOrden(), pago.getMes(), pago.getAnho(), pago.getFecha(),
                        pago.getAcreditacion(), pago.getImporte(), pago.getPath(), pago.getArchivo(),
                        pago.getObservaciones(), pago.getArchivoBancoId(),
                        pago.getArchivoBancoIdAcreditacion(), pago.getVerificador(), pago.getTipoPagoId()))
                .toList();
    }

    @Override
    public Integer nextOrden(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId,
                             Integer alternativaId, Integer cuotaId) {
        return getNextOrdenUseCase.getNextOrden(facultadId, tipoChequeraId, chequeraSerieId, productoId,
                alternativaId, cuotaId);
    }

    @Override
    public void marcarPago(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId,
                           Integer alternativaId, Integer cuotaId) {
        marcarPagoCuotaUseCase.marcarPago(facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId,
                cuotaId);
    }

    private CuotaImportacion mapCuota(Long chequeraCuotaId, Integer facultadId, Integer tipoChequeraId,
                                      Long chequeraSerieId, Integer productoId, Integer alternativaId,
                                      Integer cuotaId, Integer mes, Integer anho, OffsetDateTime vencimiento1,
                                      BigDecimal importe1, BigDecimal importe2, BigDecimal importe3,
                                      String productoNombre) {
        return new CuotaImportacion(chequeraCuotaId, facultadId, tipoChequeraId, chequeraSerieId, productoId,
                alternativaId, cuotaId, mes, anho, vencimiento1, importe1, importe2, importe3, productoNombre);
    }

    private PagoImportacion mapPago(Long chequeraPagoId, Integer facultadId, Integer tipoChequeraId,
                                    Long chequeraSerieId, Integer productoId, Integer alternativaId,
                                    Integer cuotaId, Integer orden, Integer mes, Integer anho,
                                    OffsetDateTime fecha, OffsetDateTime acreditacion, BigDecimal importe,
                                    String path, String archivo, String observaciones, Long archivoBancoId,
                                    Long archivoBancoIdAcreditacion, Integer verificador, Integer tipoPagoId) {
        return PagoImportacion.builder()
                .chequeraPagoId(chequeraPagoId)
                .facultadId(facultadId)
                .tipoChequeraId(tipoChequeraId)
                .chequeraSerieId(chequeraSerieId)
                .productoId(productoId)
                .alternativaId(alternativaId)
                .cuotaId(cuotaId)
                .orden(orden)
                .mes(mes)
                .anho(anho)
                .fecha(fecha)
                .acreditacion(acreditacion)
                .importe(importe)
                .path(path)
                .archivo(archivo)
                .observaciones(observaciones)
                .archivoBancoId(archivoBancoId)
                .archivoBancoIdAcreditacion(archivoBancoIdAcreditacion)
                .verificador(verificador)
                .tipoPagoId(tipoPagoId)
                .build();
    }

    private String personaNombre(String apellido, String nombre) {
        return (Objects.toString(apellido, "") + ", " + Objects.toString(nombre, "")).trim();
    }

}
