package um.tesoreria.core.hexagonal.chequera.baja.infrastructure.adapter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.Baja;
import um.tesoreria.core.hexagonal.chequera.baja.domain.ports.out.BajaRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieArancelTipo;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieClaseChequera;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieDomicilio;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieFacultad;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieGeografica;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieLectivoDatos;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSeriePersona;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieTipoChequera;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraClase;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequera;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.GetTipoChequeraByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.Facultad;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraGeografica;
import um.tesoreria.core.hexagonal.lectivo.domain.model.Lectivo;
import um.tesoreria.core.hexagonal.lectivo.domain.ports.in.GetLectivoByIdUseCase;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.model.Domicilio;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.Persona;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.model.ArancelTipo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BajaLegacyJsonAdapterTest {

    @Mock
    private BajaRepository bajaRepository;
    @Mock
    private GetFacultadByIdUseCase getFacultadByIdUseCase;
    @Mock
    private GetTipoChequeraByIdUseCase getTipoChequeraByIdUseCase;
    @Mock
    private GetLectivoByIdUseCase getLectivoByIdUseCase;
    @Mock
    private GetPersonaByUniqueUseCase getPersonaByUniqueUseCase;
    @Mock
    private GetChequeraSerieByIdUseCase getChequeraSerieByIdUseCase;

    private BajaLegacyJsonAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new BajaLegacyJsonAdapter(bajaRepository, getFacultadByIdUseCase, getTipoChequeraByIdUseCase,
                getLectivoByIdUseCase, getPersonaByUniqueUseCase, getChequeraSerieByIdUseCase);
    }

    @Test
    void reconstruyeElJsonLegacyConLasAsociacionesYAuditorias() {
        var baja = Baja.builder()
                .bajaId(2L).facultadId(1).tipoChequeraId(1).chequeraSerieId(236L).chequeraId(131L)
                .lectivoId(14).personaId(new BigDecimal("31432494")).documentoId(1)
                .fecha(OffsetDateTime.parse("2003-08-25T00:00:00Z"))
                .observaciones("").egresado((byte) 0)
                .created(null).updated(LocalDateTime.of(2022, 12, 11, 10, 0, 42))
                .build();
        when(bajaRepository.findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(1, 1, 236L))
                .thenReturn(Optional.of(baja));

        var geografica = new TipoChequeraGeografica(1, "Mendoza", (byte) 0);
        geografica.setAudit(LocalDateTime.of(2018, 5, 5, 6, 30, 6), LocalDateTime.of(2019, 8, 25, 22, 44, 44));
        var clase = TipoChequeraClase.builder()
                .claseChequeraId(1).nombre("PreUniversitario").preuniversitario((byte) 1).grado((byte) 0)
                .posgrado((byte) 0).curso((byte) 0).secundario((byte) 0).titulo((byte) 0).tramite((byte) 0).build();
        clase.setAudit(LocalDateTime.of(2018, 5, 5, 6, 56, 18), LocalDateTime.of(2023, 4, 16, 10, 41, 38));
        var tipoChequera = TipoChequera.builder()
                .tipoChequeraId(1).nombre("PreUniversitario").prefijo("").geograficaId(1).claseChequeraId(1)
                .imprimir((byte) 0).contado((byte) 0).multiple((byte) 0).emailCopia(null)
                .geografica(geografica).claseChequera(clase).build();
        tipoChequera.setAudit(null, LocalDateTime.of(2021, 2, 18, 22, 45, 38));
        when(getTipoChequeraByIdUseCase.getTipoChequeraById(1)).thenReturn(Optional.of(tipoChequera));

        var facultad = Facultad.builder()
                .facultadId(1).nombre("Facultad de Ingeniería").codigoempresa("79036").server("192.168.1.3")
                .dbadm("fiadm").dsn("fi").cuentacontable(new BigDecimal("101020304"))
                .apiserver("192.168.1.127").guaraniResponsableAcademica(2).apiport(8101L).build();
        facultad.setAudit(null, LocalDateTime.of(2026, 7, 11, 5, 39, 36));
        when(getFacultadByIdUseCase.getById(1)).thenReturn(Optional.of(facultad));

        var lectivo = Lectivo.builder()
                .lectivoId(14).nombre("Lectivo 2003 - 2004")
                .fechaInicio(OffsetDateTime.parse("2003-03-01T00:00:00Z"))
                .fechaFinal(OffsetDateTime.parse("2004-02-28T00:00:00Z")).build();
        lectivo.setAudit(null, LocalDateTime.of(2019, 2, 3, 21, 26, 48));
        when(getLectivoByIdUseCase.getLectivoById(14)).thenReturn(Optional.of(lectivo));

        var persona = Persona.builder()
                .uniqueId(18820L).personaId(new BigDecimal("31432494")).numeroPrefijo("").numeroPosfijo("")
                .documentoId(1).apellido("HERNANDEZ").nombre("Adriano Iván").sexo("M").primero((byte) 1)
                .cuit("").cbu("").password("1234").hpum((byte) 0).guaraniPersona(null).build();
        persona.setAudit(null, LocalDateTime.of(2018, 8, 20, 12, 45, 55));
        when(getPersonaByUniqueUseCase.findByUnique(new BigDecimal("31432494"), 1)).thenReturn(persona);

        var domicilio = Domicilio.builder()
                .domicilioId(17034L).personaId(new BigDecimal("31432494")).documentoId(1)
                .fecha(OffsetDateTime.parse("2004-08-25T11:32:50Z")).calle("Dr. Moreno").puerta("1228")
                .piso("").dpto("2").telefono("4371639").movil("").observaciones("").codigoPostal("5539")
                .facultadId(1).provinciaId(1).localidadId(4).emailPersonal("camus61@hotmail.com")
                .emailInstitucional("").laboral("").emailPagador("").build();
        domicilio.setAudit(null, LocalDateTime.of(2018, 8, 20, 12, 45, 33));

        var arancelTipo = ArancelTipo.builder()
                .arancelTipoId(1).descripcion("Ciclo Completo").medioArancel((byte) 0)
                .arancelTipoIdCompleto(null).habilitado((byte) 1)
                .created(null).updated(LocalDateTime.of(2026, 3, 2, 17, 18, 33)).build();

        var serieGeografica = ChequeraSerieGeografica.builder()
                .geograficaId(geografica.getGeograficaId()).nombre(geografica.getNombre())
                .sinChequera(geografica.getSinChequera()).build();
        serieGeografica.setAudit(geografica.createdAudit(), geografica.updatedAudit());
        var serieClase = ChequeraSerieClaseChequera.builder()
                .claseChequeraId(clase.getClaseChequeraId()).nombre(clase.getNombre())
                .preuniversitario(clase.getPreuniversitario()).grado(clase.getGrado())
                .posgrado(clase.getPosgrado()).curso(clase.getCurso()).secundario(clase.getSecundario())
                .titulo(clase.getTitulo()).tramite(clase.getTramite()).build();
        serieClase.setAudit(clase.createdAudit(), clase.updatedAudit());
        var serieTipoChequera = ChequeraSerieTipoChequera.builder()
                .tipoChequeraId(tipoChequera.getTipoChequeraId()).nombre(tipoChequera.getNombre())
                .prefijo(tipoChequera.getPrefijo()).geograficaId(tipoChequera.getGeograficaId())
                .claseChequeraId(tipoChequera.getClaseChequeraId()).imprimir(tipoChequera.getImprimir())
                .contado(tipoChequera.getContado()).multiple(tipoChequera.getMultiple())
                .emailCopia(tipoChequera.getEmailCopia()).geografica(serieGeografica).claseChequera(serieClase)
                .build();
        serieTipoChequera.setAudit(tipoChequera.createdAudit(), tipoChequera.updatedAudit());
        var serieFacultad = ChequeraSerieFacultad.builder()
                .facultadId(facultad.getFacultadId()).nombre(facultad.getNombre())
                .codigoempresa(facultad.getCodigoempresa()).server(facultad.getServer())
                .dbadm(facultad.getDbadm()).dsn(facultad.getDsn()).cuentacontable(facultad.getCuentacontable())
                .apiserver(facultad.getApiserver()).apiport(facultad.getApiport())
                .guaraniResponsableAcademica(facultad.getGuaraniResponsableAcademica())
                .fechaAuditoria(facultad.getFechaAuditoria()).usuarioAuditoria(facultad.getUsuarioAuditoria())
                .build();
        serieFacultad.setAudit(facultad.createdAudit(), facultad.updatedAudit());
        var serieLectivo = ChequeraSerieLectivoDatos.builder()
                .lectivoId(lectivo.getLectivoId()).nombre(lectivo.getNombre())
                .fechaInicio(lectivo.getFechaInicio()).fechaFinal(lectivo.getFechaFinal()).build();
        serieLectivo.setAudit(lectivo.createdAudit(), lectivo.updatedAudit());
        var seriePersona = ChequeraSeriePersona.builder()
                .uniqueId(persona.getUniqueId()).personaId(persona.getPersonaId())
                .numeroPrefijo(persona.getNumeroPrefijo()).numeroPosfijo(persona.getNumeroPosfijo())
                .documentoId(persona.getDocumentoId()).apellido(persona.getApellido())
                .nombre(persona.getNombre()).sexo(persona.getSexo()).primero(persona.getPrimero())
                .cuit(persona.getCuit()).cbu(persona.getCbu()).password(persona.getPassword())
                .hpum(persona.getHpum()).guaraniPersona(persona.getGuaraniPersona()).build();
        seriePersona.setAudit(persona.createdAudit(), persona.updatedAudit());
        var serieDomicilio = ChequeraSerieDomicilio.builder()
                .domicilioId(domicilio.getDomicilioId()).personaId(domicilio.getPersonaId())
                .documentoId(domicilio.getDocumentoId()).fecha(domicilio.getFecha())
                .calle(domicilio.getCalle()).puerta(domicilio.getPuerta()).piso(domicilio.getPiso())
                .dpto(domicilio.getDpto()).telefono(domicilio.getTelefono()).movil(domicilio.getMovil())
                .observaciones(domicilio.getObservaciones()).codigoPostal(domicilio.getCodigoPostal())
                .facultadId(domicilio.getFacultadId()).provinciaId(domicilio.getProvinciaId())
                .localidadId(domicilio.getLocalidadId()).emailPersonal(domicilio.getEmailPersonal())
                .emailInstitucional(domicilio.getEmailInstitucional()).laboral(domicilio.getLaboral())
                .emailPagador(domicilio.getEmailPagador()).build();
        serieDomicilio.setAudit(domicilio.createdAudit(), domicilio.updatedAudit());
        var serieArancelTipo = ChequeraSerieArancelTipo.builder()
                .arancelTipoId(arancelTipo.getArancelTipoId()).descripcion(arancelTipo.getDescripcion())
                .medioArancel(arancelTipo.getMedioArancel())
                .arancelTipoIdCompleto(arancelTipo.getArancelTipoIdCompleto())
                .habilitado(arancelTipo.getHabilitado()).created(arancelTipo.getCreated())
                .updated(arancelTipo.getUpdated()).build();

        var chequeraSerie = ChequeraSerie.builder()
                .chequeraId(131L).facultadId(1).tipoChequeraId(1).chequeraSerieId(236L)
                .personaId(new BigDecimal("31432494")).documentoId(1).lectivoId(14).arancelTipoId(1)
                .cursoId(0).asentado((byte) 0).geograficaId(1)
                .fecha(OffsetDateTime.parse("2012-06-12T00:00:00Z")).cuotasPagadas(0).observaciones("")
                .alternativaId(1).algoPagado((byte) 0).tipoImpresionId(1).flagPayperTic((byte) 0)
                .usuarioId(null).enviado((byte) 0).retenida((byte) 0).version(null).hpum((byte) 0)
                .becaPorcentaje(new BigDecimal("0.0")).becaResolucion(null).becaFecha(null).becaUserId(null)
                .facultad(serieFacultad).tipoChequera(serieTipoChequera).persona(seriePersona)
                .domicilio(serieDomicilio).lectivo(serieLectivo).arancelTipo(serieArancelTipo)
                .geografica(serieGeografica)
                .ultimoEnvio(OffsetDateTime.parse("2020-01-01T00:00:00Z")).cuotasDeuda(5)
                .importeDeuda(new BigDecimal("99.5")).build();
        chequeraSerie.setAudit(null, LocalDateTime.of(2018, 10, 30, 23, 4, 24));
        when(getChequeraSerieByIdUseCase.getById(131L)).thenReturn(Optional.of(chequeraSerie));

        Map<String, Object> json = adapter.findByUniqueJson(1, 1, 236L);

        assertThat(json.keySet()).containsExactly(
                "bajaId", "facultadId", "tipoChequeraId", "chequeraSerieId", "chequeraId", "lectivoId",
                "personaId", "documentoId", "fecha", "observaciones", "egresado", "facultad", "tipoChequera",
                "lectivo", "persona", "chequeraSerie", "created", "updated");
        assertThat(json.get("bajaId")).isEqualTo(2L);
        assertThat(json.get("fecha")).isEqualTo("2003-08-25T00:00:00Z");
        assertThat(json.get("created")).isNull();
        assertThat(json.get("updated")).isEqualTo("2022-12-11T10:00:42");
        Map<String, Object> facultadJson = map(json.get("facultad"));
        assertThat(facultadJson.keySet()).containsExactly(
                "facultadId", "nombre", "codigoempresa", "server", "dbadm", "dsn", "cuentacontable",
                "apiserver", "guaraniResponsableAcademica", "apiport", "created", "updated");
        assertThat(facultadJson.get("updated")).isEqualTo("2026-07-11T05:39:36");
        Map<String, Object> tipoChequeraJson = map(json.get("tipoChequera"));
        assertThat(tipoChequeraJson.keySet()).containsExactly(
                "tipoChequeraId", "nombre", "prefijo", "geograficaId", "claseChequeraId", "imprimir", "contado",
                "multiple", "emailCopia", "geografica", "claseChequera", "created", "updated");
        assertThat(map(json.get("lectivo")).get("fechaInicio")).isEqualTo("2003-03-01T00:00:00Z");
        assertThat(map(json.get("persona")).get("apellidoNombre")).isEqualTo("HERNANDEZ, Adriano Iván");
        assertThat(map(json.get("persona")).get("password")).isEqualTo("1234");

        Map<String, Object> serie = map(json.get("chequeraSerie"));
        assertThat(serie.keySet()).containsExactly(
                "chequeraId", "facultadId", "tipoChequeraId", "chequeraSerieId", "personaId", "documentoId",
                "lectivoId", "arancelTipoId", "cursoId", "asentado", "geograficaId", "fecha", "cuotasPagadas",
                "observaciones", "alternativaId", "algoPagado", "tipoImpresionId", "flagPayperTic", "usuarioId",
                "enviado", "retenida", "version", "hpum", "becaPorcentaje", "becaResolucion", "becaFecha",
                "becaUserId", "cuotasDeuda", "importeDeuda", "ultimoEnvio", "facultad", "tipoChequera",
                "persona", "domicilio", "lectivo", "arancelTipo", "geografica", "created", "facultadKey",
                "personaKey", "updated");
        assertThat(serie.get("cuotasDeuda")).isEqualTo(0);
        assertThat(serie.get("importeDeuda")).isEqualTo(BigDecimal.ZERO);
        assertThat(serie.get("ultimoEnvio")).isNull();
        assertThat(serie.get("facultadKey")).isEqualTo("1.14.1.31432494.1");
        assertThat(serie.get("personaKey")).isEqualTo("31432494.1");
        assertThat(serie.get("created")).isNull();
        assertThat(serie.get("updated")).isEqualTo("2018-10-30T23:04:24");
        assertThat(map(serie.get("domicilio")).get("fecha")).isEqualTo("2004-08-25T11:32:50Z");
        assertThat(map(serie.get("arancelTipo")).get("updated")).isEqualTo("2026-03-02T17:18:33");
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> map(Object value) {
        return (Map<String, Object>) value;
    }

    @Test
    void elJsonDeAltaYEdicionConservaLasAsociacionesNulas() {
        var baja = Baja.builder()
                .bajaId(9L).facultadId(1).tipoChequeraId(2).chequeraSerieId(30L).personaId(new BigDecimal("100"))
                .documentoId(1).egresado((byte) 1).build();

        Map<String, Object> json = adapter.toJson(baja);

        assertThat(json.keySet()).containsExactly(
                "bajaId", "facultadId", "tipoChequeraId", "chequeraSerieId", "chequeraId", "lectivoId",
                "personaId", "documentoId", "fecha", "observaciones", "egresado", "facultad", "tipoChequera",
                "lectivo", "persona", "chequeraSerie", "created", "updated");
        assertThat(json.get("facultad")).isNull();
        assertThat(json.get("tipoChequera")).isNull();
        assertThat(json.get("lectivo")).isNull();
        assertThat(json.get("persona")).isNull();
        assertThat(json.get("chequeraSerie")).isNull();
    }

}
