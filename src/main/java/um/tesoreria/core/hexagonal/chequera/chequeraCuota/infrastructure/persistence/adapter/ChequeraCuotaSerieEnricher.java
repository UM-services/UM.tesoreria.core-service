package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaArancelTipo;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaClaseChequera;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaDomicilio;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaFacultad;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaGeografica;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaLectivo;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaProducto;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaSeriePersona;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaTipoChequera;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.producto.domain.ports.in.GetProductoByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.GetTipoChequeraByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByIdUseCase;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ChequeraCuotaSerieEnricher {

    private final ObjectProvider<GetChequeraSerieByUniqueUseCase> getChequeraSerieByUniqueUseCaseProvider;
    private final ObjectProvider<GetFacultadByIdUseCase> getFacultadByIdUseCaseProvider;
    private final ObjectProvider<GetTipoChequeraByIdUseCase> getTipoChequeraByIdUseCaseProvider;
    private final ObjectProvider<GetProductoByIdUseCase> getProductoByIdUseCaseProvider;

    public ChequeraCuota enrich(ChequeraCuota cuota) {
        if (cuota == null) {
            return null;
        }
        enrich(List.of(cuota));
        return cuota;
    }

    public List<ChequeraCuota> enrich(List<ChequeraCuota> cuotas) {
        if (cuotas == null || cuotas.isEmpty()) {
            return cuotas;
        }
        Referencias refs = new Referencias();
        for (ChequeraCuota cuota : cuotas) {
            if (cuota == null) {
                continue;
            }
            if (cuota.getFacultadId() != null) {
                cuota.setFacultad(refs.facultades.computeIfAbsent(cuota.getFacultadId(), this::facultad).orElse(null));
            }
            if (cuota.getTipoChequeraId() != null) {
                cuota.setTipoChequera(refs.tipoChequeras.computeIfAbsent(cuota.getTipoChequeraId(), this::tipoChequera).orElse(null));
            }
            if (cuota.getProductoId() != null) {
                cuota.setProducto(refs.productos.computeIfAbsent(cuota.getProductoId(), this::producto).orElse(null));
            }
            if (cuota.getFacultadId() != null && cuota.getTipoChequeraId() != null && cuota.getChequeraSerieId() != null) {
                Clave clave = new Clave(cuota.getFacultadId(), cuota.getTipoChequeraId(), cuota.getChequeraSerieId());
                cuota.setChequeraSerie(refs.series.computeIfAbsent(clave, this::serie).orElse(null));
            }
        }
        return cuotas;
    }

    private Optional<ChequeraCuotaFacultad> facultad(Integer facultadId) {
        return getFacultadByIdUseCaseProvider.getObject().getById(facultadId).map(f -> {
            ChequeraCuotaFacultad local = ChequeraCuotaFacultad.builder()
                    .facultadId(f.getFacultadId()).nombre(f.getNombre()).codigoempresa(f.getCodigoempresa())
                    .server(f.getServer()).dbadm(f.getDbadm()).dsn(f.getDsn()).cuentacontable(f.getCuentacontable())
                    .apiserver(f.getApiserver()).apiport(f.getApiport())
                    .guaraniResponsableAcademica(f.getGuaraniResponsableAcademica())
                    .fechaAuditoria(f.getFechaAuditoria()).usuarioAuditoria(f.getUsuarioAuditoria())
                    .build();
            local.setAudit(f.createdAudit(), f.updatedAudit());
            return local;
        });
    }

    private Optional<ChequeraCuotaTipoChequera> tipoChequera(Integer tipoChequeraId) {
        return getTipoChequeraByIdUseCaseProvider.getObject().getTipoChequeraById(tipoChequeraId).map(t -> {
            var g = t.getGeografica();
            ChequeraCuotaGeografica geografica = g == null ? null : ChequeraCuotaGeografica.builder()
                    .geograficaId(g.getGeograficaId()).nombre(g.getNombre()).sinChequera(g.getSinChequera()).build();
            if (geografica != null && g != null) {
                geografica.setAudit(g.createdAudit(), g.updatedAudit());
            }
            var c = t.getClaseChequera();
            ChequeraCuotaClaseChequera clase = c == null ? null : ChequeraCuotaClaseChequera.builder()
                    .claseChequeraId(c.getClaseChequeraId()).nombre(c.getNombre())
                    .preuniversitario(c.getPreuniversitario()).grado(c.getGrado()).posgrado(c.getPosgrado())
                    .curso(c.getCurso()).secundario(c.getSecundario()).titulo(c.getTitulo())
                    .tramite(c.getTramite()).build();
            if (clase != null && c != null) {
                clase.setAudit(c.createdAudit(), c.updatedAudit());
            }
            ChequeraCuotaTipoChequera local = ChequeraCuotaTipoChequera.builder()
                    .tipoChequeraId(t.getTipoChequeraId()).nombre(t.getNombre()).prefijo(t.getPrefijo())
                    .geograficaId(t.getGeograficaId()).claseChequeraId(t.getClaseChequeraId())
                    .imprimir(t.getImprimir()).contado(t.getContado()).multiple(t.getMultiple())
                    .emailCopia(t.getEmailCopia()).geografica(geografica).claseChequera(clase)
                    .build();
            local.setAudit(t.createdAudit(), t.updatedAudit());
            return local;
        });
    }

    private Optional<ChequeraCuotaProducto> producto(Integer productoId) {
        return getProductoByIdUseCaseProvider.getObject().getProductoById(productoId)
                .map(p -> ChequeraCuotaProducto.builder().productoId(p.getProductoId()).nombre(p.getNombre()).build());
    }

    private Optional<ChequeraCuotaChequeraSerie> serie(Clave clave) {
        return getChequeraSerieByUniqueUseCaseProvider.getObject()
                .getByUnique(clave.facultadId(), clave.tipoChequeraId(), clave.chequeraSerieId())
                .map(d -> {
                    var arancel = d.getArancelTipo();
                    ChequeraCuotaArancelTipo arancelTipo = arancel == null ? null : ChequeraCuotaArancelTipo.builder()
                            .arancelTipoId(arancel.getArancelTipoId()).descripcion(arancel.getDescripcion())
                            .medioArancel(arancel.getMedioArancel())
                            .arancelTipoIdCompleto(arancel.getArancelTipoIdCompleto())
                            .habilitado(arancel.getHabilitado()).created(arancel.getCreated())
                            .updated(arancel.getUpdated()).build();

                    var dom = d.getDomicilio();
                    ChequeraCuotaDomicilio domicilio = dom == null ? null : ChequeraCuotaDomicilio.builder()
                            .domicilioId(dom.getDomicilioId()).personaId(dom.getPersonaId())
                            .documentoId(dom.getDocumentoId()).fecha(dom.getFecha()).calle(dom.getCalle())
                            .puerta(dom.getPuerta()).piso(dom.getPiso()).dpto(dom.getDpto())
                            .telefono(dom.getTelefono()).movil(dom.getMovil()).observaciones(dom.getObservaciones())
                            .codigoPostal(dom.getCodigoPostal()).facultadId(dom.getFacultadId())
                            .provinciaId(dom.getProvinciaId()).localidadId(dom.getLocalidadId())
                            .emailPersonal(dom.getEmailPersonal()).emailInstitucional(dom.getEmailInstitucional())
                            .laboral(dom.getLaboral()).emailPagador(dom.getEmailPagador()).build();
                    if (domicilio != null && dom != null) {
                        domicilio.setAudit(dom.createdAudit(), dom.updatedAudit());
                    }

                    var fac = d.getFacultad();
                    ChequeraCuotaFacultad facultad = fac == null ? null : ChequeraCuotaFacultad.builder()
                            .facultadId(fac.getFacultadId()).nombre(fac.getNombre())
                            .codigoempresa(fac.getCodigoempresa()).server(fac.getServer()).dbadm(fac.getDbadm())
                            .dsn(fac.getDsn()).cuentacontable(fac.getCuentacontable())
                            .apiserver(fac.getApiserver()).apiport(fac.getApiport())
                            .guaraniResponsableAcademica(fac.getGuaraniResponsableAcademica())
                            .fechaAuditoria(fac.getFechaAuditoria()).usuarioAuditoria(fac.getUsuarioAuditoria())
                            .build();
                    if (facultad != null && fac != null) {
                        facultad.setAudit(fac.createdAudit(), fac.updatedAudit());
                    }

                    var geo = d.getGeografica();
                    ChequeraCuotaGeografica geografica = geo == null ? null : ChequeraCuotaGeografica.builder()
                            .geograficaId(geo.getGeograficaId()).nombre(geo.getNombre())
                            .sinChequera(geo.getSinChequera()).build();
                    if (geografica != null && geo != null) {
                        geografica.setAudit(geo.createdAudit(), geo.updatedAudit());
                    }

                    var lec = d.getLectivo();
                    ChequeraCuotaLectivo lectivo = lec == null ? null : ChequeraCuotaLectivo.builder()
                            .lectivoId(lec.getLectivoId()).nombre(lec.getNombre())
                            .fechaInicio(lec.getFechaInicio()).fechaFinal(lec.getFechaFinal()).build();
                    if (lectivo != null && lec != null) {
                        lectivo.setAudit(lec.createdAudit(), lec.updatedAudit());
                    }

                    var per = d.getPersona();
                    ChequeraCuotaSeriePersona persona = per == null ? null : ChequeraCuotaSeriePersona.builder()
                            .uniqueId(per.getUniqueId()).personaId(per.getPersonaId())
                            .documentoId(per.getDocumentoId()).apellido(per.getApellido())
                            .nombre(per.getNombre()).sexo(per.getSexo()).primero(per.getPrimero())
                            .cuit(per.getCuit()).cbu(per.getCbu()).password(per.getPassword())
                            .hpum(per.getHpum()).numeroPrefijo(per.getNumeroPrefijo())
                            .numeroPosfijo(per.getNumeroPosfijo()).guaraniPersona(per.getGuaraniPersona())
                            .build();
                    if (persona != null && per != null) {
                        persona.setAudit(per.createdAudit(), per.updatedAudit());
                    }

                    var t = d.getTipoChequera();
                    ChequeraCuotaTipoChequera tipoChequera = null;
                    if (t != null) {
                        var tg = t.getGeografica();
                        ChequeraCuotaGeografica tipoGeo = tg == null ? null : ChequeraCuotaGeografica.builder()
                                .geograficaId(tg.getGeograficaId()).nombre(tg.getNombre())
                                .sinChequera(tg.getSinChequera()).build();
                        if (tipoGeo != null && tg != null) {
                            tipoGeo.setAudit(tg.createdAudit(), tg.updatedAudit());
                        }
                        var tc = t.getClaseChequera();
                        ChequeraCuotaClaseChequera tipoClase = tc == null ? null : ChequeraCuotaClaseChequera.builder()
                                .claseChequeraId(tc.getClaseChequeraId()).nombre(tc.getNombre())
                                .preuniversitario(tc.getPreuniversitario()).grado(tc.getGrado())
                                .posgrado(tc.getPosgrado()).curso(tc.getCurso()).secundario(tc.getSecundario())
                                .titulo(tc.getTitulo()).tramite(tc.getTramite()).build();
                        if (tipoClase != null && tc != null) {
                            tipoClase.setAudit(tc.createdAudit(), tc.updatedAudit());
                        }
                        tipoChequera = ChequeraCuotaTipoChequera.builder()
                                .tipoChequeraId(t.getTipoChequeraId()).nombre(t.getNombre()).prefijo(t.getPrefijo())
                                .geograficaId(t.getGeograficaId()).claseChequeraId(t.getClaseChequeraId())
                                .imprimir(t.getImprimir()).contado(t.getContado()).multiple(t.getMultiple())
                                .emailCopia(t.getEmailCopia()).geografica(tipoGeo).claseChequera(tipoClase)
                                .build();
                        tipoChequera.setAudit(t.createdAudit(), t.updatedAudit());
                    }

                    ChequeraCuotaChequeraSerie local = ChequeraCuotaChequeraSerie.builder()
                            .chequeraId(d.getChequeraId()).facultadId(d.getFacultadId())
                            .tipoChequeraId(d.getTipoChequeraId()).chequeraSerieId(d.getChequeraSerieId())
                            .personaId(d.getPersonaId()).documentoId(d.getDocumentoId())
                            .lectivoId(d.getLectivoId()).arancelTipoId(d.getArancelTipoId())
                            .cursoId(d.getCursoId()).asentado(d.getAsentado())
                            .geograficaId(d.getGeograficaId()).fecha(d.getFecha())
                            .cuotasPagadas(d.getCuotasPagadas()).observaciones(d.getObservaciones())
                            .alternativaId(d.getAlternativaId()).algoPagado(d.getAlgoPagado())
                            .tipoImpresionId(d.getTipoImpresionId()).flagPayperTic(d.getFlagPayperTic())
                            .usuarioId(d.getUsuarioId()).enviado(d.getEnviado()).retenida(d.getRetenida())
                            .version(d.getVersion()).hpum(d.getHpum()).becaPorcentaje(d.getBecaPorcentaje())
                            .becaResolucion(d.getBecaResolucion()).becaFecha(d.getBecaFecha())
                            .becaUserId(d.getBecaUserId()).arancelTipo(arancelTipo)
                            .domicilio(domicilio).facultad(facultad).geografica(geografica)
                            .lectivo(lectivo).persona(persona).tipoChequera(tipoChequera)
                            .cuotasDeuda(d.getCuotasDeuda()).importeDeuda(d.getImporteDeuda())
                            .ultimoEnvio(null)
                            .justCreated(d.getJustCreated() == null ? false : d.getJustCreated())
                            .build();
                    local.setAudit(d.createdAudit(), d.updatedAudit());
                    return local;
                });
    }

    private record Clave(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
    }

    private static final class Referencias {
        private final Map<Clave, Optional<ChequeraCuotaChequeraSerie>> series = new HashMap<>();
        private final Map<Integer, Optional<ChequeraCuotaFacultad>> facultades = new HashMap<>();
        private final Map<Integer, Optional<ChequeraCuotaTipoChequera>> tipoChequeras = new HashMap<>();
        private final Map<Integer, Optional<ChequeraCuotaProducto>> productos = new HashMap<>();
    }
}
