package um.tesoreria.core.hexagonal.chequera.baja.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.Baja;
import um.tesoreria.core.hexagonal.chequera.baja.domain.ports.in.BajaJsonUseCase;
import um.tesoreria.core.hexagonal.chequera.baja.domain.ports.out.BajaRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.GetTipoChequeraByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.tesoreria.core.hexagonal.lectivo.domain.ports.in.GetLectivoByIdUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByUniqueUseCase;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class BajaLegacyJsonAdapter implements BajaJsonUseCase {

    private static final DateTimeFormatter OFFSET_DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXX").withZone(ZoneOffset.UTC);

    private final BajaRepository bajaRepository;
    private final GetFacultadByIdUseCase getFacultadByIdUseCase;
    private final GetTipoChequeraByIdUseCase getTipoChequeraByIdUseCase;
    private final GetLectivoByIdUseCase getLectivoByIdUseCase;
    private final GetPersonaByUniqueUseCase getPersonaByUniqueUseCase;
    private final GetChequeraSerieByIdUseCase getChequeraSerieByIdUseCase;

    @Override
    public Map<String, Object> findByUniqueJson(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        Baja baja = bajaRepository.findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId,
                chequeraSerieId).orElse(null);
        if (baja == null) {
            return null;
        }

        Map<String, Object> facultadMap = null;
        if (baja.getFacultadId() != null) {
            var facultad = getFacultadByIdUseCase.getById(baja.getFacultadId()).orElse(null);
            if (facultad != null) {
                facultadMap = facultadMap(
                        facultad.getFacultadId(), facultad.getNombre(), facultad.getCodigoempresa(),
                        facultad.getServer(), facultad.getDbadm(), facultad.getDsn(),
                        facultad.getCuentacontable(), facultad.getApiserver(),
                        facultad.getGuaraniResponsableAcademica(), facultad.getApiport(),
                        facultad.createdAudit(), facultad.updatedAudit());
            }
        }

        Map<String, Object> tipoChequeraMap = null;
        if (baja.getTipoChequeraId() != null) {
            var tipoChequera = getTipoChequeraByIdUseCase.getTipoChequeraById(baja.getTipoChequeraId()).orElse(null);
            if (tipoChequera != null) {
                var geografica = tipoChequera.getGeografica();
                Map<String, Object> geograficaMap = geografica == null ? null : geograficaMap(
                        geografica.getGeograficaId(), geografica.getNombre(), geografica.getSinChequera(),
                        geografica.createdAudit(), geografica.updatedAudit());
                var claseChequera = tipoChequera.getClaseChequera();
                Map<String, Object> claseChequeraMap = claseChequera == null ? null : claseChequeraMap(
                        claseChequera.getClaseChequeraId(), claseChequera.getNombre(),
                        claseChequera.getPreuniversitario(), claseChequera.getGrado(), claseChequera.getPosgrado(),
                        claseChequera.getCurso(), claseChequera.getSecundario(), claseChequera.getTitulo(),
                        claseChequera.getTramite(), claseChequera.createdAudit(), claseChequera.updatedAudit());
                tipoChequeraMap = tipoChequeraMap(
                        tipoChequera.getTipoChequeraId(), tipoChequera.getNombre(), tipoChequera.getPrefijo(),
                        tipoChequera.getGeograficaId(), tipoChequera.getClaseChequeraId(),
                        tipoChequera.getImprimir(), tipoChequera.getContado(), tipoChequera.getMultiple(),
                        tipoChequera.getEmailCopia(), geograficaMap, claseChequeraMap,
                        tipoChequera.createdAudit(), tipoChequera.updatedAudit());
            }
        }

        Map<String, Object> lectivoMap = null;
        if (baja.getLectivoId() != null) {
            var lectivo = getLectivoByIdUseCase.getLectivoById(baja.getLectivoId()).orElse(null);
            if (lectivo != null) {
                lectivoMap = lectivoMap(
                        lectivo.getLectivoId(), lectivo.getNombre(), lectivo.getFechaInicio(),
                        lectivo.getFechaFinal(), lectivo.createdAudit(), lectivo.updatedAudit());
            }
        }

        Map<String, Object> personaMap = null;
        if (baja.getPersonaId() != null && baja.getDocumentoId() != null) {
            try {
                var persona = getPersonaByUniqueUseCase.findByUnique(baja.getPersonaId(), baja.getDocumentoId());
                if (persona != null) {
                    personaMap = personaMap(
                            persona.getUniqueId(), persona.getPersonaId(), persona.getNumeroPrefijo(),
                            persona.getNumeroPosfijo(), persona.getDocumentoId(), persona.getApellido(),
                            persona.getNombre(), persona.getSexo(), persona.getPrimero(), persona.getCuit(),
                            persona.getCbu(), persona.getPassword(), persona.getHpum(),
                            persona.getGuaraniPersona(), persona.createdAudit(), persona.updatedAudit());
                }
            } catch (RuntimeException exception) {
                if (!"PersonaException".equals(exception.getClass().getSimpleName())) {
                    throw exception;
                }
            }
        }

        Map<String, Object> chequeraSerieMap = null;
        if (baja.getChequeraId() != null) {
            var chequeraSerie = getChequeraSerieByIdUseCase.getById(baja.getChequeraId()).orElse(null);
            if (chequeraSerie != null) {
                var serieFacultad = chequeraSerie.getFacultad();
                Map<String, Object> serieFacultadMap = serieFacultad == null ? null : facultadMap(
                        serieFacultad.getFacultadId(), serieFacultad.getNombre(), serieFacultad.getCodigoempresa(),
                        serieFacultad.getServer(), serieFacultad.getDbadm(), serieFacultad.getDsn(),
                        serieFacultad.getCuentacontable(), serieFacultad.getApiserver(),
                        serieFacultad.getGuaraniResponsableAcademica(), serieFacultad.getApiport(),
                        serieFacultad.createdAudit(), serieFacultad.updatedAudit());

                var serieTipoChequera = chequeraSerie.getTipoChequera();
                Map<String, Object> serieTipoChequeraMap = null;
                if (serieTipoChequera != null) {
                    var serieTipoGeo = serieTipoChequera.getGeografica();
                    Map<String, Object> serieTipoGeoMap = serieTipoGeo == null ? null : geograficaMap(
                            serieTipoGeo.getGeograficaId(), serieTipoGeo.getNombre(), serieTipoGeo.getSinChequera(),
                            serieTipoGeo.createdAudit(), serieTipoGeo.updatedAudit());
                    var serieTipoClase = serieTipoChequera.getClaseChequera();
                    Map<String, Object> serieTipoClaseMap = serieTipoClase == null ? null : claseChequeraMap(
                            serieTipoClase.getClaseChequeraId(), serieTipoClase.getNombre(),
                            serieTipoClase.getPreuniversitario(), serieTipoClase.getGrado(),
                            serieTipoClase.getPosgrado(), serieTipoClase.getCurso(), serieTipoClase.getSecundario(),
                            serieTipoClase.getTitulo(), serieTipoClase.getTramite(),
                            serieTipoClase.createdAudit(), serieTipoClase.updatedAudit());
                    serieTipoChequeraMap = tipoChequeraMap(
                            serieTipoChequera.getTipoChequeraId(), serieTipoChequera.getNombre(),
                            serieTipoChequera.getPrefijo(), serieTipoChequera.getGeograficaId(),
                            serieTipoChequera.getClaseChequeraId(), serieTipoChequera.getImprimir(),
                            serieTipoChequera.getContado(), serieTipoChequera.getMultiple(),
                            serieTipoChequera.getEmailCopia(), serieTipoGeoMap, serieTipoClaseMap,
                            serieTipoChequera.createdAudit(), serieTipoChequera.updatedAudit());
                }

                var seriePersona = chequeraSerie.getPersona();
                Map<String, Object> seriePersonaMap = seriePersona == null ? null : personaMap(
                        seriePersona.getUniqueId(), seriePersona.getPersonaId(), seriePersona.getNumeroPrefijo(),
                        seriePersona.getNumeroPosfijo(), seriePersona.getDocumentoId(), seriePersona.getApellido(),
                        seriePersona.getNombre(), seriePersona.getSexo(), seriePersona.getPrimero(),
                        seriePersona.getCuit(), seriePersona.getCbu(), seriePersona.getPassword(),
                        seriePersona.getHpum(), seriePersona.getGuaraniPersona(),
                        seriePersona.createdAudit(), seriePersona.updatedAudit());

                var serieDomicilio = chequeraSerie.getDomicilio();
                Map<String, Object> serieDomicilioMap = serieDomicilio == null ? null : domicilioMap(
                        serieDomicilio.getDomicilioId(), serieDomicilio.getPersonaId(),
                        serieDomicilio.getDocumentoId(), serieDomicilio.getFecha(), serieDomicilio.getCalle(),
                        serieDomicilio.getPuerta(), serieDomicilio.getPiso(), serieDomicilio.getDpto(),
                        serieDomicilio.getTelefono(), serieDomicilio.getMovil(),
                        serieDomicilio.getObservaciones(), serieDomicilio.getCodigoPostal(),
                        serieDomicilio.getFacultadId(), serieDomicilio.getProvinciaId(),
                        serieDomicilio.getLocalidadId(), serieDomicilio.getEmailPersonal(),
                        serieDomicilio.getEmailInstitucional(), serieDomicilio.getLaboral(),
                        serieDomicilio.getEmailPagador(), serieDomicilio.createdAudit(),
                        serieDomicilio.updatedAudit());

                var serieLectivo = chequeraSerie.getLectivo();
                Map<String, Object> serieLectivoMap = serieLectivo == null ? null : lectivoMap(
                        serieLectivo.getLectivoId(), serieLectivo.getNombre(), serieLectivo.getFechaInicio(),
                        serieLectivo.getFechaFinal(), serieLectivo.createdAudit(), serieLectivo.updatedAudit());

                var serieArancelTipo = chequeraSerie.getArancelTipo();
                Map<String, Object> serieArancelTipoMap = serieArancelTipo == null ? null : arancelTipoMap(
                        serieArancelTipo.getArancelTipoId(), serieArancelTipo.getDescripcion(),
                        serieArancelTipo.getMedioArancel(), serieArancelTipo.getArancelTipoIdCompleto(),
                        serieArancelTipo.getHabilitado(), serieArancelTipo.getCreated(),
                        serieArancelTipo.getUpdated());

                var serieGeografica = chequeraSerie.getGeografica();
                Map<String, Object> serieGeograficaMap = serieGeografica == null ? null : geograficaMap(
                        serieGeografica.getGeograficaId(), serieGeografica.getNombre(),
                        serieGeografica.getSinChequera(), serieGeografica.createdAudit(),
                        serieGeografica.updatedAudit());

                chequeraSerieMap = new LinkedHashMap<>();
                chequeraSerieMap.put("chequeraId", chequeraSerie.getChequeraId());
                chequeraSerieMap.put("facultadId", chequeraSerie.getFacultadId());
                chequeraSerieMap.put("tipoChequeraId", chequeraSerie.getTipoChequeraId());
                chequeraSerieMap.put("chequeraSerieId", chequeraSerie.getChequeraSerieId());
                chequeraSerieMap.put("personaId", chequeraSerie.getPersonaId());
                chequeraSerieMap.put("documentoId", chequeraSerie.getDocumentoId());
                chequeraSerieMap.put("lectivoId", chequeraSerie.getLectivoId());
                chequeraSerieMap.put("arancelTipoId", chequeraSerie.getArancelTipoId());
                chequeraSerieMap.put("cursoId", chequeraSerie.getCursoId());
                chequeraSerieMap.put("asentado", chequeraSerie.getAsentado());
                chequeraSerieMap.put("geograficaId", chequeraSerie.getGeograficaId());
                chequeraSerieMap.put("fecha", formatOffsetDateTime(chequeraSerie.getFecha()));
                chequeraSerieMap.put("cuotasPagadas", chequeraSerie.getCuotasPagadas());
                chequeraSerieMap.put("observaciones", chequeraSerie.getObservaciones());
                chequeraSerieMap.put("alternativaId", chequeraSerie.getAlternativaId());
                chequeraSerieMap.put("algoPagado", chequeraSerie.getAlgoPagado());
                chequeraSerieMap.put("tipoImpresionId", chequeraSerie.getTipoImpresionId());
                chequeraSerieMap.put("flagPayperTic", chequeraSerie.getFlagPayperTic());
                chequeraSerieMap.put("usuarioId", chequeraSerie.getUsuarioId());
                chequeraSerieMap.put("enviado", chequeraSerie.getEnviado());
                chequeraSerieMap.put("retenida", chequeraSerie.getRetenida());
                chequeraSerieMap.put("version", chequeraSerie.getVersion());
                chequeraSerieMap.put("hpum", chequeraSerie.getHpum());
                chequeraSerieMap.put("becaPorcentaje", chequeraSerie.getBecaPorcentaje());
                chequeraSerieMap.put("becaResolucion", chequeraSerie.getBecaResolucion());
                chequeraSerieMap.put("becaFecha", formatOffsetDateTime(chequeraSerie.getBecaFecha()));
                chequeraSerieMap.put("becaUserId", chequeraSerie.getBecaUserId());
                chequeraSerieMap.put("cuotasDeuda", 0);
                chequeraSerieMap.put("importeDeuda", BigDecimal.ZERO);
                chequeraSerieMap.put("ultimoEnvio", null);
                chequeraSerieMap.put("facultad", serieFacultadMap);
                chequeraSerieMap.put("tipoChequera", serieTipoChequeraMap);
                chequeraSerieMap.put("persona", seriePersonaMap);
                chequeraSerieMap.put("domicilio", serieDomicilioMap);
                chequeraSerieMap.put("lectivo", serieLectivoMap);
                chequeraSerieMap.put("arancelTipo", serieArancelTipoMap);
                chequeraSerieMap.put("geografica", serieGeograficaMap);
                chequeraSerieMap.put("created", formatLocalDateTime(chequeraSerie.createdAudit()));
                chequeraSerieMap.put("facultadKey", chequeraSerie.getFacultadKey());
                chequeraSerieMap.put("personaKey", chequeraSerie.getPersonaKey());
                chequeraSerieMap.put("updated", formatLocalDateTime(chequeraSerie.updatedAudit()));
            }
        }

        return buildBajaMap(baja, facultadMap, tipoChequeraMap, lectivoMap, personaMap, chequeraSerieMap);
    }

    @Override
    public Map<String, Object> toJson(Baja baja) {
        if (baja == null) {
            return null;
        }
        return buildBajaMap(baja, null, null, null, null, null);
    }

    private Map<String, Object> buildBajaMap(Baja baja,
                                             Map<String, Object> facultad,
                                             Map<String, Object> tipoChequera,
                                             Map<String, Object> lectivo,
                                             Map<String, Object> persona,
                                             Map<String, Object> chequeraSerie) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("bajaId", baja.getBajaId());
        map.put("facultadId", baja.getFacultadId());
        map.put("tipoChequeraId", baja.getTipoChequeraId());
        map.put("chequeraSerieId", baja.getChequeraSerieId());
        map.put("chequeraId", baja.getChequeraId());
        map.put("lectivoId", baja.getLectivoId());
        map.put("personaId", baja.getPersonaId());
        map.put("documentoId", baja.getDocumentoId());
        map.put("fecha", formatOffsetDateTime(baja.getFecha()));
        map.put("observaciones", baja.getObservaciones());
        map.put("egresado", baja.getEgresado() == null ? (byte) 0 : baja.getEgresado());
        map.put("facultad", facultad);
        map.put("tipoChequera", tipoChequera);
        map.put("lectivo", lectivo);
        map.put("persona", persona);
        map.put("chequeraSerie", chequeraSerie);
        map.put("created", formatLocalDateTime(baja.getCreated()));
        map.put("updated", formatLocalDateTime(baja.getUpdated()));
        return map;
    }

    private Map<String, Object> facultadMap(Integer facultadId, String nombre, String codigoempresa,
                                            String server, String dbadm, String dsn, BigDecimal cuentacontable,
                                            String apiserver, Integer guaraniResponsableAcademica, Long apiport,
                                            LocalDateTime created, LocalDateTime updated) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("facultadId", facultadId);
        map.put("nombre", nombre);
        map.put("codigoempresa", codigoempresa);
        map.put("server", server);
        map.put("dbadm", dbadm);
        map.put("dsn", dsn);
        map.put("cuentacontable", cuentacontable);
        map.put("apiserver", apiserver);
        map.put("guaraniResponsableAcademica", guaraniResponsableAcademica);
        map.put("apiport", apiport);
        map.put("created", formatLocalDateTime(created));
        map.put("updated", formatLocalDateTime(updated));
        return map;
    }

    private Map<String, Object> geograficaMap(Integer geograficaId, String nombre, Byte sinChequera,
                                              LocalDateTime created, LocalDateTime updated) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("geograficaId", geograficaId);
        map.put("nombre", nombre);
        map.put("sinChequera", sinChequera);
        map.put("created", formatLocalDateTime(created));
        map.put("updated", formatLocalDateTime(updated));
        return map;
    }

    private Map<String, Object> claseChequeraMap(Integer claseChequeraId, String nombre, Byte preuniversitario,
                                                 Byte grado, Byte posgrado, Byte curso, Byte secundario, Byte titulo,
                                                 Byte tramite, LocalDateTime created, LocalDateTime updated) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("claseChequeraId", claseChequeraId);
        map.put("nombre", nombre);
        map.put("preuniversitario", preuniversitario);
        map.put("grado", grado);
        map.put("posgrado", posgrado);
        map.put("curso", curso);
        map.put("secundario", secundario);
        map.put("titulo", titulo);
        map.put("tramite", tramite);
        map.put("created", formatLocalDateTime(created));
        map.put("updated", formatLocalDateTime(updated));
        return map;
    }

    private Map<String, Object> lectivoMap(Integer lectivoId, String nombre, OffsetDateTime fechaInicio,
                                           OffsetDateTime fechaFinal, LocalDateTime created, LocalDateTime updated) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("lectivoId", lectivoId);
        map.put("nombre", nombre);
        map.put("fechaInicio", formatOffsetDateTime(fechaInicio));
        map.put("fechaFinal", formatOffsetDateTime(fechaFinal));
        map.put("created", formatLocalDateTime(created));
        map.put("updated", formatLocalDateTime(updated));
        return map;
    }

    private Map<String, Object> personaMap(Long uniqueId, BigDecimal personaId, String numeroPrefijo,
                                           String numeroPosfijo, Integer documentoId, String apellido, String nombre,
                                           String sexo, Byte primero, String cuit, String cbu, String password,
                                           Byte hpum, Long guaraniPersona, LocalDateTime created,
                                           LocalDateTime updated) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("uniqueId", uniqueId);
        map.put("personaId", personaId);
        map.put("numeroPrefijo", numeroPrefijo);
        map.put("numeroPosfijo", numeroPosfijo);
        map.put("documentoId", documentoId);
        map.put("apellido", apellido);
        map.put("nombre", nombre);
        map.put("sexo", sexo);
        map.put("primero", primero);
        map.put("cuit", cuit);
        map.put("cbu", cbu);
        map.put("password", password);
        map.put("hpum", hpum);
        map.put("guaraniPersona", guaraniPersona);
        map.put("apellidoNombre", MessageFormat.format("{0}, {1}", apellido, nombre));
        map.put("created", formatLocalDateTime(created));
        map.put("updated", formatLocalDateTime(updated));
        return map;
    }

    private Map<String, Object> domicilioMap(Long domicilioId, BigDecimal personaId, Integer documentoId,
                                             OffsetDateTime fecha, String calle, String puerta, String piso,
                                             String dpto, String telefono, String movil, String observaciones,
                                             String codigoPostal, Integer facultadId, Integer provinciaId,
                                             Integer localidadId, String emailPersonal,
                                             String emailInstitucional, String laboral, String emailPagador,
                                             LocalDateTime created, LocalDateTime updated) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("domicilioId", domicilioId);
        map.put("personaId", personaId);
        map.put("documentoId", documentoId);
        map.put("fecha", formatOffsetDateTime(fecha));
        map.put("calle", calle);
        map.put("puerta", puerta);
        map.put("piso", piso);
        map.put("dpto", dpto);
        map.put("telefono", telefono);
        map.put("movil", movil);
        map.put("observaciones", observaciones);
        map.put("codigoPostal", codigoPostal);
        map.put("facultadId", facultadId);
        map.put("provinciaId", provinciaId);
        map.put("localidadId", localidadId);
        map.put("emailPersonal", emailPersonal);
        map.put("emailInstitucional", emailInstitucional);
        map.put("laboral", laboral);
        map.put("emailPagador", emailPagador);
        map.put("created", formatLocalDateTime(created));
        map.put("updated", formatLocalDateTime(updated));
        return map;
    }

    private Map<String, Object> arancelTipoMap(Integer arancelTipoId, String descripcion, Byte medioArancel,
                                               Integer arancelTipoIdCompleto, Byte habilitado,
                                               LocalDateTime created, LocalDateTime updated) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("arancelTipoId", arancelTipoId);
        map.put("descripcion", descripcion);
        map.put("medioArancel", medioArancel);
        map.put("arancelTipoIdCompleto", arancelTipoIdCompleto);
        map.put("habilitado", habilitado);
        map.put("created", formatLocalDateTime(created));
        map.put("updated", formatLocalDateTime(updated));
        return map;
    }

    private Map<String, Object> tipoChequeraMap(Integer tipoChequeraId, String nombre, String prefijo,
                                                Integer geograficaId, Integer claseChequeraId, Byte imprimir,
                                                Byte contado, Byte multiple, String emailCopia,
                                                Map<String, Object> geografica, Map<String, Object> claseChequera,
                                                LocalDateTime created, LocalDateTime updated) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("tipoChequeraId", tipoChequeraId);
        map.put("nombre", nombre);
        map.put("prefijo", prefijo);
        map.put("geograficaId", geograficaId);
        map.put("claseChequeraId", claseChequeraId);
        map.put("imprimir", imprimir);
        map.put("contado", contado);
        map.put("multiple", multiple);
        map.put("emailCopia", emailCopia);
        map.put("geografica", geografica);
        map.put("claseChequera", claseChequera);
        map.put("created", formatLocalDateTime(created));
        map.put("updated", formatLocalDateTime(updated));
        return map;
    }

    private String formatOffsetDateTime(OffsetDateTime value) {
        return value == null ? null : OFFSET_DATE_TIME_FORMATTER.format(value);
    }

    private String formatLocalDateTime(LocalDateTime value) {
        return value == null ? null : DateTimeFormatter.ISO_LOCAL_DATE_TIME.format(value);
    }

}
