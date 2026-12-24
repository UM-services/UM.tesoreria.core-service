package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.FindAllInconsistenciasUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GetChequeraCuotaByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.UpdateChequeraCuotaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.IsPagadoUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByUniqueUseCase;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.GeneracionCuota;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.GeneracionFacultad;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.GeneracionGeografica;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.GeneracionInconsistenciaCuota;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.GeneracionLectivo;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.GeneracionPersona;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.GeneracionProducto;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.GeneracionSerie;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.GeneracionTipoChequera;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.ports.out.GeneracionArchivoGateway;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GeneracionArchivoGatewayAdapter implements GeneracionArchivoGateway {

    private final GetChequeraCuotaByUniqueUseCase getChequeraCuotaByUniqueUseCase;
    private final UpdateChequeraCuotaUseCase updateChequeraCuotaUseCase;
    private final FindAllInconsistenciasUseCase findAllInconsistenciasUseCase;
    private final GetChequeraSerieByUniqueUseCase getChequeraSerieByUniqueUseCase;
    private final IsPagadoUseCase isPagadoUseCase;

    @Override
    public Optional<GeneracionCuota> findCuotaByUnique(Integer facultadId, Integer tipoChequeraId,
                                                       Long chequeraSerieId, Integer productoId,
                                                       Integer alternativaId, Integer cuotaId) {
        return getChequeraCuotaByUniqueUseCase
                .getChequeraCuotaByUnique(facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId,
                        cuotaId)
                .map(cuota -> {
                    var facultad = cuota.getFacultad();
                    var tipoChequera = cuota.getTipoChequera();
                    var producto = cuota.getProducto();
                    var serie = cuota.getChequeraSerie();
                    GeneracionFacultad facultadLocal = facultad == null ? null
                            : new GeneracionFacultad(facultad.getFacultadId(), facultad.getNombre());
                    GeneracionTipoChequera tipoLocal = tipoChequera == null ? null
                            : new GeneracionTipoChequera(tipoChequera.getTipoChequeraId(),
                            tipoChequera.getNombre(), tipoChequera.getGeograficaId(),
                            tipoChequera.getClaseChequeraId());
                    GeneracionProducto productoLocal = producto == null ? null
                            : new GeneracionProducto(producto.getProductoId(), producto.getNombre());
                    GeneracionSerie serieLocal = null;
                    if (serie != null) {
                        var sFacultad = serie.getFacultad();
                        var sTipo = serie.getTipoChequera();
                        var sGeografica = serie.getGeografica();
                        var sLectivo = serie.getLectivo();
                        var sPersona = serie.getPersona();
                        serieLocal = serie(serie.getChequeraId(), serie.getFacultadId(), serie.getTipoChequeraId(),
                                serie.getChequeraSerieId(), serie.getPersonaId(), serie.getDocumentoId(),
                                serie.getLectivoId(), serie.getArancelTipoId(), serie.getGeograficaId(),
                                sFacultad == null ? null
                                        : new GeneracionFacultad(sFacultad.getFacultadId(), sFacultad.getNombre()),
                                sTipo == null ? null
                                        : new GeneracionTipoChequera(sTipo.getTipoChequeraId(), sTipo.getNombre(),
                                        sTipo.getGeograficaId(), sTipo.getClaseChequeraId()),
                                sGeografica == null ? null
                                        : new GeneracionGeografica(sGeografica.getGeograficaId(),
                                        sGeografica.getNombre()),
                                sLectivo == null ? null
                                        : new GeneracionLectivo(sLectivo.getLectivoId(), sLectivo.getNombre()),
                                sPersona == null ? null
                                        : new GeneracionPersona(sPersona.getPersonaId(), sPersona.getDocumentoId(),
                                        sPersona.getApellido(), sPersona.getNombre(), sPersona.getCuit(),
                                        sPersona.getSexo()));
                    }
                    return cuota(cuota.getChequeraCuotaId(), cuota.getChequeraId(), cuota.getFacultadId(),
                            cuota.getTipoChequeraId(), cuota.getChequeraSerieId(), cuota.getProductoId(),
                            cuota.getAlternativaId(), cuota.getCuotaId(), cuota.getMes(), cuota.getAnho(),
                            cuota.getArancelTipoId(), cuota.getVencimiento1(), cuota.getImporte1(),
                            cuota.getImporte1Original(), cuota.getVencimiento2(), cuota.getImporte2(),
                            cuota.getImporte2Original(), cuota.getVencimiento3(), cuota.getImporte3(),
                            cuota.getImporte3Original(), cuota.getCodigoBarras(), cuota.getI2Of5(),
                            cuota.getPagado(), cuota.getBaja(), cuota.getManual(), cuota.getCompensada(),
                            cuota.getTramoId(), facultadLocal, tipoLocal, productoLocal, serieLocal);
                });
    }

    @Override
    public void actualizarVencimientosCuota(Long chequeraCuotaId, OffsetDateTime vencimiento1,
                                            OffsetDateTime vencimiento2, OffsetDateTime vencimiento3) {
        updateChequeraCuotaUseCase.updateVencimientos(chequeraCuotaId, vencimiento1, vencimiento2, vencimiento3);
    }

    @Override
    public List<GeneracionCuota> findCuotasByIds(List<Long> chequeraCuotaIds) {
        return findAllInconsistenciasUseCase.findAllById(chequeraCuotaIds).stream()
                .map(cuota -> {
                    var facultad = cuota.getFacultad();
                    var tipoChequera = cuota.getTipoChequera();
                    var producto = cuota.getProducto();
                    var serie = cuota.getChequeraSerie();
                    GeneracionFacultad facultadLocal = facultad == null ? null
                            : new GeneracionFacultad(facultad.getFacultadId(), facultad.getNombre());
                    GeneracionTipoChequera tipoLocal = tipoChequera == null ? null
                            : new GeneracionTipoChequera(tipoChequera.getTipoChequeraId(),
                            tipoChequera.getNombre(), tipoChequera.getGeograficaId(),
                            tipoChequera.getClaseChequeraId());
                    GeneracionProducto productoLocal = producto == null ? null
                            : new GeneracionProducto(producto.getProductoId(), producto.getNombre());
                    GeneracionSerie serieLocal = null;
                    if (serie != null) {
                        var sFacultad = serie.getFacultad();
                        var sTipo = serie.getTipoChequera();
                        var sGeografica = serie.getGeografica();
                        var sLectivo = serie.getLectivo();
                        var sPersona = serie.getPersona();
                        serieLocal = serie(serie.getChequeraId(), serie.getFacultadId(), serie.getTipoChequeraId(),
                                serie.getChequeraSerieId(), serie.getPersonaId(), serie.getDocumentoId(),
                                serie.getLectivoId(), serie.getArancelTipoId(), serie.getGeograficaId(),
                                sFacultad == null ? null
                                        : new GeneracionFacultad(sFacultad.getFacultadId(), sFacultad.getNombre()),
                                sTipo == null ? null
                                        : new GeneracionTipoChequera(sTipo.getTipoChequeraId(), sTipo.getNombre(),
                                        sTipo.getGeograficaId(), sTipo.getClaseChequeraId()),
                                sGeografica == null ? null
                                        : new GeneracionGeografica(sGeografica.getGeograficaId(),
                                        sGeografica.getNombre()),
                                sLectivo == null ? null
                                        : new GeneracionLectivo(sLectivo.getLectivoId(), sLectivo.getNombre()),
                                sPersona == null ? null
                                        : new GeneracionPersona(sPersona.getPersonaId(), sPersona.getDocumentoId(),
                                        sPersona.getApellido(), sPersona.getNombre(), sPersona.getCuit(),
                                        sPersona.getSexo()));
                    }
                    return cuota(cuota.getChequeraCuotaId(), cuota.getChequeraId(), cuota.getFacultadId(),
                            cuota.getTipoChequeraId(), cuota.getChequeraSerieId(), cuota.getProductoId(),
                            cuota.getAlternativaId(), cuota.getCuotaId(), cuota.getMes(), cuota.getAnho(),
                            cuota.getArancelTipoId(), cuota.getVencimiento1(), cuota.getImporte1(),
                            cuota.getImporte1Original(), cuota.getVencimiento2(), cuota.getImporte2(),
                            cuota.getImporte2Original(), cuota.getVencimiento3(), cuota.getImporte3(),
                            cuota.getImporte3Original(), cuota.getCodigoBarras(), cuota.getI2Of5(),
                            cuota.getPagado(), cuota.getBaja(), cuota.getManual(), cuota.getCompensada(),
                            cuota.getTramoId(), facultadLocal, tipoLocal, productoLocal, serieLocal);
                })
                .toList();
    }

    @Override
    public List<GeneracionInconsistenciaCuota> findInconsistenciasResumen(OffsetDateTime desde,
                                                                          OffsetDateTime hasta) {
        return findAllInconsistenciasUseCase.findAllInconsistenciasResumen(desde, hasta).stream()
                .map(cuota -> new GeneracionInconsistenciaCuota(
                        cuota.chequeraCuotaId(), cuota.chequeraId(), cuota.facultadId(), cuota.tipoChequeraId(),
                        cuota.chequeraSerieId(), cuota.productoId(), cuota.alternativaId(), cuota.cuotaId(),
                        cuota.mes(), cuota.anho(), cuota.vencimiento1(), cuota.vencimiento2(),
                        cuota.vencimiento3(), cuota.importe1(), cuota.importe2(), cuota.importe3(),
                        cuota.importe1Original(), cuota.importe2Original(), cuota.importe3Original(),
                        cuota.codigoBarras()))
                .toList();
    }

    @Override
    public Optional<GeneracionSerie> findSerieByUnique(Integer facultadId, Integer tipoChequeraId,
                                                       Long chequeraSerieId) {
        return getChequeraSerieByUniqueUseCase.getByUnique(facultadId, tipoChequeraId, chequeraSerieId)
                .map(serie -> {
                    var facultad = serie.getFacultad();
                    var tipoChequera = serie.getTipoChequera();
                    var geografica = serie.getGeografica();
                    var lectivo = serie.getLectivo();
                    var persona = serie.getPersona();
                    return serie(serie.getChequeraId(), serie.getFacultadId(), serie.getTipoChequeraId(),
                            serie.getChequeraSerieId(), serie.getPersonaId(), serie.getDocumentoId(),
                            serie.getLectivoId(), serie.getArancelTipoId(), serie.getGeograficaId(),
                            facultad == null ? null
                                    : new GeneracionFacultad(facultad.getFacultadId(), facultad.getNombre()),
                            tipoChequera == null ? null
                                    : new GeneracionTipoChequera(tipoChequera.getTipoChequeraId(),
                                    tipoChequera.getNombre(), tipoChequera.getGeograficaId(),
                                    tipoChequera.getClaseChequeraId()),
                            geografica == null ? null
                                    : new GeneracionGeografica(geografica.getGeograficaId(),
                                    geografica.getNombre()),
                            lectivo == null ? null
                                    : new GeneracionLectivo(lectivo.getLectivoId(), lectivo.getNombre()),
                            persona == null ? null
                                    : new GeneracionPersona(persona.getPersonaId(), persona.getDocumentoId(),
                                    persona.getApellido(), persona.getNombre(), persona.getCuit(),
                                    persona.getSexo()));
                });
    }

    @Override
    public boolean isPagado(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId,
                            Integer alternativaId, Integer cuotaId) {
        return isPagadoUseCase.isPagado(facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId,
                cuotaId);
    }

    private GeneracionCuota cuota(Long chequeraCuotaId, Long chequeraId, Integer facultadId,
                                  Integer tipoChequeraId, Long chequeraSerieId, Integer productoId,
                                  Integer alternativaId, Integer cuotaId, Integer mes, Integer anho,
                                  Integer arancelTipoId, OffsetDateTime vencimiento1, BigDecimal importe1,
                                  BigDecimal importe1Original, OffsetDateTime vencimiento2, BigDecimal importe2,
                                  BigDecimal importe2Original, OffsetDateTime vencimiento3, BigDecimal importe3,
                                  BigDecimal importe3Original, String codigoBarras, String i2Of5, Byte pagado,
                                  Byte baja, Byte manual, Byte compensada, Integer tramoId,
                                  GeneracionFacultad facultad, GeneracionTipoChequera tipoChequera,
                                  GeneracionProducto producto, GeneracionSerie serie) {
        return GeneracionCuota.builder()
                .chequeraCuotaId(chequeraCuotaId)
                .chequeraId(chequeraId)
                .facultadId(facultadId)
                .tipoChequeraId(tipoChequeraId)
                .chequeraSerieId(chequeraSerieId)
                .productoId(productoId)
                .alternativaId(alternativaId)
                .cuotaId(cuotaId)
                .mes(mes)
                .anho(anho)
                .arancelTipoId(arancelTipoId)
                .vencimiento1(vencimiento1)
                .importe1(importe1)
                .importe1Original(importe1Original)
                .vencimiento2(vencimiento2)
                .importe2(importe2)
                .importe2Original(importe2Original)
                .vencimiento3(vencimiento3)
                .importe3(importe3)
                .importe3Original(importe3Original)
                .codigoBarras(codigoBarras)
                .i2Of5(i2Of5)
                .pagado(pagado)
                .baja(baja)
                .manual(manual)
                .compensada(compensada)
                .tramoId(tramoId)
                .facultad(facultad)
                .tipoChequera(tipoChequera)
                .producto(producto)
                .chequeraSerie(serie)
                .build();
    }

    private GeneracionSerie serie(Long chequeraId, Integer facultadId, Integer tipoChequeraId,
                                  Long chequeraSerieId, BigDecimal personaId, Integer documentoId,
                                  Integer lectivoId, Integer arancelTipoId, Integer geograficaId,
                                  GeneracionFacultad facultad, GeneracionTipoChequera tipoChequera,
                                  GeneracionGeografica geografica, GeneracionLectivo lectivo,
                                  GeneracionPersona persona) {
        return GeneracionSerie.builder()
                .chequeraId(chequeraId)
                .facultadId(facultadId)
                .tipoChequeraId(tipoChequeraId)
                .chequeraSerieId(chequeraSerieId)
                .personaId(personaId)
                .documentoId(documentoId)
                .lectivoId(lectivoId)
                .arancelTipoId(arancelTipoId)
                .geograficaId(geograficaId)
                .facultad(facultad)
                .tipoChequera(tipoChequera)
                .geografica(geografica)
                .lectivo(lectivo)
                .persona(persona)
                .build();
    }

}
