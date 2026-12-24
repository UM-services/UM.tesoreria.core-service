package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.ports.in.GetArancelTipoByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieArancelTipo;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieClaseChequera;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieDomicilio;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieFacultad;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieGeografica;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieLectivoDatos;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSeriePersona;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieTipoChequera;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.GetTipoChequeraByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.in.GetGeograficaByIdUseCase;
import um.tesoreria.core.hexagonal.lectivo.domain.ports.in.GetLectivoByIdUseCase;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in.GetDomicilioByUniqueUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByUniqueUseCase;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ChequeraSerieReferenciasResolver {

    private final ObjectProvider<GetFacultadByIdUseCase> getFacultadByIdUseCaseProvider;
    private final ObjectProvider<GetGeograficaByIdUseCase> getGeograficaByIdUseCaseProvider;
    private final ObjectProvider<GetTipoChequeraByIdUseCase> getTipoChequeraByIdUseCaseProvider;
    private final ObjectProvider<GetPersonaByUniqueUseCase> getPersonaByUniqueUseCaseProvider;
    private final ObjectProvider<GetDomicilioByUniqueUseCase> getDomicilioByUniqueUseCaseProvider;
    private final ObjectProvider<GetLectivoByIdUseCase> getLectivoByIdUseCaseProvider;
    private final ObjectProvider<GetArancelTipoByIdUseCase> getArancelTipoByIdUseCaseProvider;

    public static final class Referencias {
        private final Map<Integer, Optional<ChequeraSerieFacultad>> facultades = new HashMap<>();
        private final Map<Integer, Optional<ChequeraSerieGeografica>> geograficas = new HashMap<>();
        private final Map<Integer, Optional<ChequeraSerieTipoChequera>> tipoChequeras = new HashMap<>();
        private final Map<String, Optional<ChequeraSeriePersona>> personas = new HashMap<>();
        private final Map<String, Optional<ChequeraSerieDomicilio>> domicilios = new HashMap<>();
        private final Map<Integer, Optional<ChequeraSerieLectivoDatos>> lectivos = new HashMap<>();
        private final Map<Integer, Optional<ChequeraSerieArancelTipo>> arancelTipos = new HashMap<>();
    }

    public Referencias nuevas() {
        return new Referencias();
    }

    public void enrich(ChequeraSerie serie, Referencias refs) {
        if (serie == null) {
            return;
        }
        serie.setFacultad(serie.getFacultadId() == null ? null
                : refs.facultades.computeIfAbsent(serie.getFacultadId(), this::facultad).orElse(null));
        serie.setGeografica(serie.getGeograficaId() == null ? null
                : refs.geograficas.computeIfAbsent(serie.getGeograficaId(), this::geografica).orElse(null));
        serie.setTipoChequera(serie.getTipoChequeraId() == null ? null
                : refs.tipoChequeras.computeIfAbsent(serie.getTipoChequeraId(), this::tipoChequera).orElse(null));
        if (serie.getPersonaId() != null && serie.getDocumentoId() != null) {
            String key = serie.getPersonaId() + "." + serie.getDocumentoId();
            serie.setPersona(refs.personas.computeIfAbsent(key, k -> persona(serie.getPersonaId(),
                    serie.getDocumentoId())).orElse(null));
            serie.setDomicilio(refs.domicilios.computeIfAbsent(key, k -> domicilio(serie.getPersonaId(),
                    serie.getDocumentoId())).orElse(null));
        } else {
            serie.setPersona(null);
            serie.setDomicilio(null);
        }
        serie.setLectivo(serie.getLectivoId() == null ? null
                : refs.lectivos.computeIfAbsent(serie.getLectivoId(), this::lectivo).orElse(null));
        serie.setArancelTipo(serie.getArancelTipoId() == null ? null
                : refs.arancelTipos.computeIfAbsent(serie.getArancelTipoId(), this::arancelTipo).orElse(null));
    }

    public String facultadNombre(Integer id) {
        return id == null ? null : facultad(id).map(ChequeraSerieFacultad::getNombre).orElse(null);
    }

    public String geograficaNombre(Integer id) {
        return id == null ? null : geografica(id).map(ChequeraSerieGeografica::getNombre).orElse(null);
    }

    private Optional<ChequeraSerieFacultad> facultad(Integer id) {
        return getFacultadByIdUseCaseProvider.getObject().getById(id).map(f -> {
            ChequeraSerieFacultad local = ChequeraSerieFacultad.builder()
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

    private Optional<ChequeraSerieGeografica> geografica(Integer id) {
        return getGeograficaByIdUseCaseProvider.getObject().getGeograficaById(id).map(g -> {
            ChequeraSerieGeografica local = ChequeraSerieGeografica.builder()
                    .geograficaId(g.getGeograficaId()).nombre(g.getNombre()).sinChequera(g.getSinChequera())
                    .build();
            local.setAudit(g.createdAudit(), g.updatedAudit());
            return local;
        });
    }

    private Optional<ChequeraSerieTipoChequera> tipoChequera(Integer id) {
        return getTipoChequeraByIdUseCaseProvider.getObject().getTipoChequeraById(id).map(t -> {
            ChequeraSerieGeografica geografica = t.getGeografica() == null ? null
                    : ChequeraSerieGeografica.builder()
                            .geograficaId(t.getGeografica().getGeograficaId())
                            .nombre(t.getGeografica().getNombre())
                            .sinChequera(t.getGeografica().getSinChequera())
                            .build();
            if (geografica != null && t.getGeografica() != null) {
                geografica.setAudit(t.getGeografica().createdAudit(), t.getGeografica().updatedAudit());
            }
            ChequeraSerieClaseChequera clase = t.getClaseChequera() == null ? null
                    : ChequeraSerieClaseChequera.builder()
                            .claseChequeraId(t.getClaseChequera().getClaseChequeraId())
                            .nombre(t.getClaseChequera().getNombre())
                            .preuniversitario(t.getClaseChequera().getPreuniversitario())
                            .grado(t.getClaseChequera().getGrado())
                            .posgrado(t.getClaseChequera().getPosgrado())
                            .curso(t.getClaseChequera().getCurso())
                            .secundario(t.getClaseChequera().getSecundario())
                            .titulo(t.getClaseChequera().getTitulo())
                            .tramite(t.getClaseChequera().getTramite())
                            .build();
            if (clase != null && t.getClaseChequera() != null) {
                clase.setAudit(t.getClaseChequera().createdAudit(), t.getClaseChequera().updatedAudit());
            }
            ChequeraSerieTipoChequera local = ChequeraSerieTipoChequera.builder()
                    .tipoChequeraId(t.getTipoChequeraId()).nombre(t.getNombre()).prefijo(t.getPrefijo())
                    .geograficaId(t.getGeograficaId()).claseChequeraId(t.getClaseChequeraId())
                    .imprimir(t.getImprimir()).contado(t.getContado()).multiple(t.getMultiple())
                    .emailCopia(t.getEmailCopia()).geografica(geografica).claseChequera(clase)
                    .build();
            local.setAudit(t.createdAudit(), t.updatedAudit());
            return local;
        });
    }

    private Optional<ChequeraSeriePersona> persona(BigDecimal personaId, Integer documentoId) {
        return getPersonaByUniqueUseCaseProvider.getObject().findOptionalByUnique(personaId, documentoId).map(p -> {
            ChequeraSeriePersona local = ChequeraSeriePersona.builder()
                    .uniqueId(p.getUniqueId()).personaId(p.getPersonaId()).documentoId(p.getDocumentoId())
                    .apellido(p.getApellido()).nombre(p.getNombre()).sexo(p.getSexo()).primero(p.getPrimero())
                    .cuit(p.getCuit()).cbu(p.getCbu()).password(p.getPassword()).hpum(p.getHpum())
                    .numeroPrefijo(p.getNumeroPrefijo()).numeroPosfijo(p.getNumeroPosfijo())
                    .guaraniPersona(p.getGuaraniPersona())
                    .build();
            local.setAudit(p.createdAudit(), p.updatedAudit());
            return local;
        });
    }

    private Optional<ChequeraSerieDomicilio> domicilio(BigDecimal personaId, Integer documentoId) {
        return getDomicilioByUniqueUseCaseProvider.getObject().findOptionalByUnique(personaId, documentoId).map(d -> {
            ChequeraSerieDomicilio local = ChequeraSerieDomicilio.builder()
                    .domicilioId(d.getDomicilioId()).personaId(d.getPersonaId()).documentoId(d.getDocumentoId())
                    .fecha(d.getFecha()).calle(d.getCalle()).puerta(d.getPuerta()).piso(d.getPiso())
                    .dpto(d.getDpto()).telefono(d.getTelefono()).movil(d.getMovil())
                    .observaciones(d.getObservaciones()).codigoPostal(d.getCodigoPostal())
                    .facultadId(d.getFacultadId()).provinciaId(d.getProvinciaId())
                    .localidadId(d.getLocalidadId()).emailPersonal(d.getEmailPersonal())
                    .emailInstitucional(d.getEmailInstitucional()).laboral(d.getLaboral())
                    .emailPagador(d.getEmailPagador())
                    .build();
            local.setAudit(d.createdAudit(), d.updatedAudit());
            return local;
        });
    }

    private Optional<ChequeraSerieLectivoDatos> lectivo(Integer id) {
        return getLectivoByIdUseCaseProvider.getObject().getLectivoById(id).map(l -> {
            ChequeraSerieLectivoDatos local = ChequeraSerieLectivoDatos.builder()
                    .lectivoId(l.getLectivoId()).nombre(l.getNombre()).fechaInicio(l.getFechaInicio())
                    .fechaFinal(l.getFechaFinal())
                    .build();
            local.setAudit(l.createdAudit(), l.updatedAudit());
            return local;
        });
    }

    private Optional<ChequeraSerieArancelTipo> arancelTipo(Integer id) {
        return getArancelTipoByIdUseCaseProvider.getObject().getArancelTipoById(id).map(a -> ChequeraSerieArancelTipo.builder()
                .arancelTipoId(a.getArancelTipoId()).descripcion(a.getDescripcion())
                .medioArancel(a.getMedioArancel()).arancelTipoIdCompleto(a.getArancelTipoIdCompleto())
                .habilitado(a.getHabilitado()).created(a.getCreated()).updated(a.getUpdated())
                .build());
    }
}
