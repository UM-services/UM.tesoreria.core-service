package um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.CalculateTotalCuotasActivasUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.CalculateTotalCuotasPagadasUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GetChequeraCuotaByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GetChequeraCuotaByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GetChequeraCuotaEscalarUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.UpdateChequeraCuotaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoCuotaArancelTipo;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoCuotaChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoCuotaClaseChequera;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoCuotaDomicilio;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoCuotaFacultad;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoCuotaGeografica;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoCuotaLectivo;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoCuotaProducto;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoCuotaSeriePersona;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoCuotaTipoChequera;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoProducto;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoTipoPago;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.out.ChequeraPagoReferenciaGateway;
import um.tesoreria.core.hexagonal.chequera.chequeraTotal.domain.ports.in.FindByUniqueChequeraTotalUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraTotal.domain.ports.in.UpdateChequeraTotalUseCase;
import um.tesoreria.core.hexagonal.chequera.producto.domain.ports.in.GetAllProductosUseCase;
import um.tesoreria.core.hexagonal.pagos.tipoPago.domain.ports.in.GetAllTipoPagoUseCase;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ChequeraPagoReferenciaGatewayAdapter implements ChequeraPagoReferenciaGateway {

    private final GetAllTipoPagoUseCase getAllTipoPagoUseCase;
    private final GetAllProductosUseCase getAllProductosUseCase;
    private final GetChequeraCuotaEscalarUseCase getChequeraCuotaEscalarUseCase;
    private final GetChequeraCuotaByIdUseCase getChequeraCuotaByIdUseCase;
    private final GetChequeraCuotaByUniqueUseCase getChequeraCuotaByUniqueUseCase;
    private final UpdateChequeraCuotaUseCase updateChequeraCuotaUseCase;
    private final CalculateTotalCuotasActivasUseCase calculateTotalCuotasActivasUseCase;
    private final CalculateTotalCuotasPagadasUseCase calculateTotalCuotasPagadasUseCase;
    private final FindByUniqueChequeraTotalUseCase findByUniqueChequeraTotalUseCase;
    private final UpdateChequeraTotalUseCase updateChequeraTotalUseCase;

    @Override
    public Map<Integer, ChequeraPagoTipoPago> findAllTiposPago() {
        Map<Integer, ChequeraPagoTipoPago> result = new HashMap<>();
        for (var tipo : getAllTipoPagoUseCase.getAllTipoPago()) {
            if (tipo.getTipoPagoId() != null) {
                result.put(tipo.getTipoPagoId(), ChequeraPagoTipoPago.builder()
                        .tipoPagoId(tipo.getTipoPagoId())
                        .nombre(tipo.getNombre())
                        .build());
            }
        }
        return result;
    }

    @Override
    public Map<Integer, ChequeraPagoProducto> findAllProductos() {
        Map<Integer, ChequeraPagoProducto> result = new HashMap<>();
        for (var producto : getAllProductosUseCase.getAllProductos()) {
            if (producto.getProductoId() != null) {
                result.put(producto.getProductoId(), ChequeraPagoProducto.builder()
                        .productoId(producto.getProductoId())
                        .nombre(producto.getNombre())
                        .build());
            }
        }
        return result;
    }

    @Override
    public Optional<ChequeraPagoCuota> findCuotaEscalarById(Long chequeraCuotaId) {
        if (chequeraCuotaId == null) {
            return Optional.empty();
        }
        var cuota = getChequeraCuotaEscalarUseCase.getById(chequeraCuotaId).orElse(null);
        if (cuota == null) {
            return Optional.empty();
        }
        return Optional.of(ChequeraPagoCuota.builder()
                .chequeraCuotaId(cuota.getChequeraCuotaId())
                .chequeraId(cuota.getChequeraId())
                .facultadId(cuota.getFacultadId())
                .tipoChequeraId(cuota.getTipoChequeraId())
                .chequeraSerieId(cuota.getChequeraSerieId())
                .productoId(cuota.getProductoId())
                .alternativaId(cuota.getAlternativaId())
                .cuotaId(cuota.getCuotaId())
                .mes(cuota.getMes())
                .anho(cuota.getAnho())
                .arancelTipoId(cuota.getArancelTipoId())
                .vencimiento1(cuota.getVencimiento1())
                .importe1(cuota.getImporte1())
                .importe1Original(cuota.getImporte1Original())
                .vencimiento2(cuota.getVencimiento2())
                .importe2(cuota.getImporte2())
                .importe2Original(cuota.getImporte2Original())
                .vencimiento3(cuota.getVencimiento3())
                .importe3(cuota.getImporte3())
                .importe3Original(cuota.getImporte3Original())
                .codigoBarras(cuota.getCodigoBarras())
                .i2Of5(cuota.getI2Of5())
                .pagado(cuota.getPagado())
                .baja(cuota.getBaja())
                .manual(cuota.getManual())
                .compensada(cuota.getCompensada())
                .tramoId(cuota.getTramoId())
                .build());
    }

    @Override
    public Map<Long, ChequeraPagoCuota> findCuotasEscalaresByIds(List<Long> chequeraCuotaIds) {
        Map<Long, ChequeraPagoCuota> result = new HashMap<>();
        if (chequeraCuotaIds == null || chequeraCuotaIds.isEmpty()) {
            return result;
        }
        for (var cuota : getChequeraCuotaEscalarUseCase.getByIds(chequeraCuotaIds)) {
            if (cuota.getChequeraCuotaId() == null) {
                continue;
            }
            result.put(cuota.getChequeraCuotaId(), ChequeraPagoCuota.builder()
                    .chequeraCuotaId(cuota.getChequeraCuotaId())
                    .chequeraId(cuota.getChequeraId())
                    .facultadId(cuota.getFacultadId())
                    .tipoChequeraId(cuota.getTipoChequeraId())
                    .chequeraSerieId(cuota.getChequeraSerieId())
                    .productoId(cuota.getProductoId())
                    .alternativaId(cuota.getAlternativaId())
                    .cuotaId(cuota.getCuotaId())
                    .mes(cuota.getMes())
                    .anho(cuota.getAnho())
                    .arancelTipoId(cuota.getArancelTipoId())
                    .vencimiento1(cuota.getVencimiento1())
                    .importe1(cuota.getImporte1())
                    .importe1Original(cuota.getImporte1Original())
                    .vencimiento2(cuota.getVencimiento2())
                    .importe2(cuota.getImporte2())
                    .importe2Original(cuota.getImporte2Original())
                    .vencimiento3(cuota.getVencimiento3())
                    .importe3(cuota.getImporte3())
                    .importe3Original(cuota.getImporte3Original())
                    .codigoBarras(cuota.getCodigoBarras())
                    .i2Of5(cuota.getI2Of5())
                    .pagado(cuota.getPagado())
                    .baja(cuota.getBaja())
                    .manual(cuota.getManual())
                    .compensada(cuota.getCompensada())
                    .tramoId(cuota.getTramoId())
                    .build());
        }
        return result;
    }

    @Override
    public Optional<ChequeraPagoCuota> findCuotaEnriquecidaById(Long chequeraCuotaId) {
        if (chequeraCuotaId == null) {
            return Optional.empty();
        }
        var cuota = getChequeraCuotaByIdUseCase.getChequeraCuotaById(chequeraCuotaId).orElse(null);
        if (cuota == null) {
            return Optional.empty();
        }
        return Optional.of(mapCuotaEnriquecida(cuota));
    }

    @Override
    public Optional<ChequeraPagoCuota> findCuotaByUnique(Integer facultadId, Integer tipoChequeraId,
                                                         Long chequeraSerieId, Integer productoId,
                                                         Integer alternativaId, Integer cuotaId) {
        var cuota = getChequeraCuotaByUniqueUseCase.getChequeraCuotaByUnique(facultadId, tipoChequeraId,
                chequeraSerieId, productoId, alternativaId, cuotaId).orElse(null);
        if (cuota == null) {
            return Optional.empty();
        }
        return Optional.of(ChequeraPagoCuota.builder()
                .chequeraCuotaId(cuota.getChequeraCuotaId())
                .chequeraId(cuota.getChequeraId())
                .facultadId(cuota.getFacultadId())
                .tipoChequeraId(cuota.getTipoChequeraId())
                .chequeraSerieId(cuota.getChequeraSerieId())
                .productoId(cuota.getProductoId())
                .alternativaId(cuota.getAlternativaId())
                .cuotaId(cuota.getCuotaId())
                .mes(cuota.getMes())
                .anho(cuota.getAnho())
                .arancelTipoId(cuota.getArancelTipoId())
                .vencimiento1(cuota.getVencimiento1())
                .importe1(cuota.getImporte1())
                .importe1Original(cuota.getImporte1Original())
                .vencimiento2(cuota.getVencimiento2())
                .importe2(cuota.getImporte2())
                .importe2Original(cuota.getImporte2Original())
                .vencimiento3(cuota.getVencimiento3())
                .importe3(cuota.getImporte3())
                .importe3Original(cuota.getImporte3Original())
                .codigoBarras(cuota.getCodigoBarras())
                .i2Of5(cuota.getI2Of5())
                .pagado(cuota.getPagado())
                .baja(cuota.getBaja())
                .manual(cuota.getManual())
                .compensada(cuota.getCompensada())
                .tramoId(cuota.getTramoId())
                .build());
    }

    @Override
    public void actualizarCuotaPagada(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                      Integer productoId, Integer alternativaId, Integer cuotaId, boolean pagado) {
        var cuota = getChequeraCuotaByUniqueUseCase.getChequeraCuotaByUnique(facultadId, tipoChequeraId,
                chequeraSerieId, productoId, alternativaId, cuotaId).orElse(null);
        if (cuota == null) {
            throw new IllegalStateException("Cannot find ChequeraCuota " + facultadId + "/" + tipoChequeraId + "/"
                    + chequeraSerieId + "/" + productoId + "/" + alternativaId + "/" + cuotaId);
        }
        cuota.setPagado((byte) (pagado ? 1 : 0));
        updateChequeraCuotaUseCase.update(cuota, cuota.getChequeraCuotaId());
    }

    @Override
    public boolean actualizarTotal(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                   Integer productoId, Integer alternativaId) {
        var total = findByUniqueChequeraTotalUseCase.findByUnique(facultadId, tipoChequeraId, chequeraSerieId,
                productoId).orElse(null);
        if (total == null) {
            return false;
        }
        total.setTotal(calculateTotalCuotasActivasUseCase.calculateTotalCuotasActivas(facultadId, tipoChequeraId,
                chequeraSerieId, productoId, alternativaId));
        total.setPagado(calculateTotalCuotasPagadasUseCase.calculateTotalCuotasPagadas(facultadId, tipoChequeraId,
                chequeraSerieId, productoId, alternativaId));
        updateChequeraTotalUseCase.update(total, total.getChequeraTotalId());
        return true;
    }

    private ChequeraPagoCuota mapCuotaEnriquecida(
            um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota cuota) {
        var builder = ChequeraPagoCuota.builder()
                .chequeraCuotaId(cuota.getChequeraCuotaId())
                .chequeraId(cuota.getChequeraId())
                .facultadId(cuota.getFacultadId())
                .tipoChequeraId(cuota.getTipoChequeraId())
                .chequeraSerieId(cuota.getChequeraSerieId())
                .productoId(cuota.getProductoId())
                .alternativaId(cuota.getAlternativaId())
                .cuotaId(cuota.getCuotaId())
                .mes(cuota.getMes())
                .anho(cuota.getAnho())
                .arancelTipoId(cuota.getArancelTipoId())
                .vencimiento1(cuota.getVencimiento1())
                .importe1(cuota.getImporte1())
                .importe1Original(cuota.getImporte1Original())
                .vencimiento2(cuota.getVencimiento2())
                .importe2(cuota.getImporte2())
                .importe2Original(cuota.getImporte2Original())
                .vencimiento3(cuota.getVencimiento3())
                .importe3(cuota.getImporte3())
                .importe3Original(cuota.getImporte3Original())
                .codigoBarras(cuota.getCodigoBarras())
                .i2Of5(cuota.getI2Of5())
                .pagado(cuota.getPagado())
                .baja(cuota.getBaja())
                .manual(cuota.getManual())
                .compensada(cuota.getCompensada())
                .tramoId(cuota.getTramoId());

        var facultad = cuota.getFacultad();
        if (facultad != null) {
            builder.facultad(ChequeraPagoCuotaFacultad.builder()
                    .facultadId(facultad.getFacultadId())
                    .nombre(facultad.getNombre())
                    .codigoempresa(facultad.getCodigoempresa())
                    .server(facultad.getServer())
                    .dbadm(facultad.getDbadm())
                    .dsn(facultad.getDsn())
                    .cuentacontable(facultad.getCuentacontable())
                    .apiserver(facultad.getApiserver())
                    .apiport(facultad.getApiport())
                    .guaraniResponsableAcademica(facultad.getGuaraniResponsableAcademica())
                    .fechaAuditoria(facultad.getFechaAuditoria())
                    .usuarioAuditoria(facultad.getUsuarioAuditoria())
                    .build());
        }

        builder.tipoChequera(mapTipoChequera(cuota.getTipoChequera()));

        var producto = cuota.getProducto();
        if (producto != null) {
            builder.producto(ChequeraPagoCuotaProducto.builder()
                    .productoId(producto.getProductoId())
                    .nombre(producto.getNombre())
                    .build());
        }

        var serie = cuota.getChequeraSerie();
        if (serie != null) {
            var arancel = serie.getArancelTipo();
            ChequeraPagoCuotaArancelTipo arancelTipo = arancel == null ? null : ChequeraPagoCuotaArancelTipo.builder()
                    .arancelTipoId(arancel.getArancelTipoId())
                    .descripcion(arancel.getDescripcion())
                    .medioArancel(arancel.getMedioArancel())
                    .arancelTipoIdCompleto(arancel.getArancelTipoIdCompleto())
                    .habilitado(arancel.getHabilitado())
                    .created(arancel.getCreated())
                    .updated(arancel.getUpdated())
                    .build();

            var dom = serie.getDomicilio();
            ChequeraPagoCuotaDomicilio domicilio = dom == null ? null : ChequeraPagoCuotaDomicilio.builder()
                    .domicilioId(dom.getDomicilioId())
                    .personaId(dom.getPersonaId())
                    .documentoId(dom.getDocumentoId())
                    .fecha(dom.getFecha())
                    .calle(dom.getCalle())
                    .puerta(dom.getPuerta())
                    .piso(dom.getPiso())
                    .dpto(dom.getDpto())
                    .telefono(dom.getTelefono())
                    .movil(dom.getMovil())
                    .observaciones(dom.getObservaciones())
                    .codigoPostal(dom.getCodigoPostal())
                    .facultadId(dom.getFacultadId())
                    .provinciaId(dom.getProvinciaId())
                    .localidadId(dom.getLocalidadId())
                    .emailPersonal(dom.getEmailPersonal())
                    .emailInstitucional(dom.getEmailInstitucional())
                    .laboral(dom.getLaboral())
                    .emailPagador(dom.getEmailPagador())
                    .build();

            var fac = serie.getFacultad();
            ChequeraPagoCuotaFacultad facultadSerie = fac == null ? null : ChequeraPagoCuotaFacultad.builder()
                    .facultadId(fac.getFacultadId())
                    .nombre(fac.getNombre())
                    .codigoempresa(fac.getCodigoempresa())
                    .server(fac.getServer())
                    .dbadm(fac.getDbadm())
                    .dsn(fac.getDsn())
                    .cuentacontable(fac.getCuentacontable())
                    .apiserver(fac.getApiserver())
                    .apiport(fac.getApiport())
                    .guaraniResponsableAcademica(fac.getGuaraniResponsableAcademica())
                    .fechaAuditoria(fac.getFechaAuditoria())
                    .usuarioAuditoria(fac.getUsuarioAuditoria())
                    .build();

            var geo = serie.getGeografica();
            ChequeraPagoCuotaGeografica geografica = geo == null ? null : ChequeraPagoCuotaGeografica.builder()
                    .geograficaId(geo.getGeograficaId())
                    .nombre(geo.getNombre())
                    .sinChequera(geo.getSinChequera())
                    .build();

            var lec = serie.getLectivo();
            ChequeraPagoCuotaLectivo lectivo = lec == null ? null : ChequeraPagoCuotaLectivo.builder()
                    .lectivoId(lec.getLectivoId())
                    .nombre(lec.getNombre())
                    .fechaInicio(lec.getFechaInicio())
                    .fechaFinal(lec.getFechaFinal())
                    .build();

            var per = serie.getPersona();
            ChequeraPagoCuotaSeriePersona persona = per == null ? null : ChequeraPagoCuotaSeriePersona.builder()
                    .uniqueId(per.getUniqueId())
                    .personaId(per.getPersonaId())
                    .documentoId(per.getDocumentoId())
                    .apellido(per.getApellido())
                    .nombre(per.getNombre())
                    .sexo(per.getSexo())
                    .primero(per.getPrimero())
                    .cuit(per.getCuit())
                    .cbu(per.getCbu())
                    .password(per.getPassword())
                    .hpum(per.getHpum())
                    .numeroPrefijo(per.getNumeroPrefijo())
                    .numeroPosfijo(per.getNumeroPosfijo())
                    .guaraniPersona(per.getGuaraniPersona())
                    .build();

            ChequeraPagoCuotaTipoChequera tipoSerie = mapTipoChequera(serie.getTipoChequera());

            builder.chequeraSerie(ChequeraPagoCuotaChequeraSerie.builder()
                    .chequeraId(serie.getChequeraId())
                    .facultadId(serie.getFacultadId())
                    .tipoChequeraId(serie.getTipoChequeraId())
                    .chequeraSerieId(serie.getChequeraSerieId())
                    .personaId(serie.getPersonaId())
                    .documentoId(serie.getDocumentoId())
                    .lectivoId(serie.getLectivoId())
                    .arancelTipoId(serie.getArancelTipoId())
                    .cursoId(serie.getCursoId())
                    .asentado(serie.getAsentado())
                    .geograficaId(serie.getGeograficaId())
                    .fecha(serie.getFecha())
                    .cuotasPagadas(serie.getCuotasPagadas())
                    .observaciones(serie.getObservaciones())
                    .alternativaId(serie.getAlternativaId())
                    .algoPagado(serie.getAlgoPagado())
                    .tipoImpresionId(serie.getTipoImpresionId())
                    .flagPayperTic(serie.getFlagPayperTic())
                    .usuarioId(serie.getUsuarioId())
                    .enviado(serie.getEnviado())
                    .retenida(serie.getRetenida())
                    .version(serie.getVersion())
                    .hpum(serie.getHpum())
                    .becaPorcentaje(serie.getBecaPorcentaje())
                    .becaResolucion(serie.getBecaResolucion())
                    .becaFecha(serie.getBecaFecha())
                    .becaUserId(serie.getBecaUserId())
                    .arancelTipo(arancelTipo)
                    .domicilio(domicilio)
                    .facultad(facultadSerie)
                    .geografica(geografica)
                    .lectivo(lectivo)
                    .persona(persona)
                    .tipoChequera(tipoSerie)
                    .cuotasDeuda(serie.getCuotasDeuda())
                    .importeDeuda(serie.getImporteDeuda())
                    .ultimoEnvio(serie.getUltimoEnvio())
                    .justCreated(serie.getJustCreated() == null ? false : serie.getJustCreated())
                    .build());
        }
        return builder.build();
    }

    private ChequeraPagoCuotaTipoChequera mapTipoChequera(
            um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaTipoChequera tipo) {
        if (tipo == null) {
            return null;
        }
        var g = tipo.getGeografica();
        ChequeraPagoCuotaGeografica geografica = g == null ? null : ChequeraPagoCuotaGeografica.builder()
                .geograficaId(g.getGeograficaId())
                .nombre(g.getNombre())
                .sinChequera(g.getSinChequera())
                .build();
        var c = tipo.getClaseChequera();
        ChequeraPagoCuotaClaseChequera clase = c == null ? null : ChequeraPagoCuotaClaseChequera.builder()
                .claseChequeraId(c.getClaseChequeraId())
                .nombre(c.getNombre())
                .preuniversitario(c.getPreuniversitario())
                .grado(c.getGrado())
                .posgrado(c.getPosgrado())
                .curso(c.getCurso())
                .secundario(c.getSecundario())
                .titulo(c.getTitulo())
                .tramite(c.getTramite())
                .build();
        return ChequeraPagoCuotaTipoChequera.builder()
                .tipoChequeraId(tipo.getTipoChequeraId())
                .nombre(tipo.getNombre())
                .prefijo(tipo.getPrefijo())
                .geograficaId(tipo.getGeograficaId())
                .claseChequeraId(tipo.getClaseChequeraId())
                .imprimir(tipo.getImprimir())
                .contado(tipo.getContado())
                .multiple(tipo.getMultiple())
                .emailCopia(tipo.getEmailCopia())
                .geografica(geografica)
                .claseChequera(clase)
                .build();
    }
}
