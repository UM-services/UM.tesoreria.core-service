package um.tesoreria.core.hexagonal.chequera.emision.application.service;

import um.tesoreria.core.hexagonal.chequera.emision.application.exception.EmisionException;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.ActualizarBorradorData;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.ArancelTipoEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.BajaEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.BorradorChequera;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.BorradorCuota;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.CrearBorradorData;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.DatosConstruccion;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.EstadoBorrador;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.PersonaEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.PlantillaArancelEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.PoliticaPreview;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.ReferenciaCuota;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.SerieEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.TipoChequeraEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.TipoReferenciaCandidato;
import um.tesoreria.core.hexagonal.chequera.emision.domain.service.ReglasEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.BorradorChequeraRepository;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionBajaGateway;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionCatalogoGateway;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionCuotaGateway;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionPersonaGateway;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionSerieGateway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BorradorEmisionServiceTest {

    @Mock
    private EmisionPersonaGateway personaGateway;
    @Mock
    private EmisionCatalogoGateway catalogoGateway;
    @Mock
    private EmisionSerieGateway serieGateway;
    @Mock
    private EmisionCuotaGateway cuotaGateway;
    @Mock
    private EmisionBajaGateway bajaGateway;
    @Mock
    private BorradorFactory borradorFactory;
    @Mock
    private PoliticaArancelariaBorradorService politicaArancelariaBorradorService;
    @Mock
    private BorradorChequeraRepository borradorRepository;

    @InjectMocks
    private BorradorEmisionService service;

    @Test
    void enriqueceElBorradorConElNombreDeFacultadYTipoDeChequera() {
        when(catalogoGateway.facultadNombre(5)).thenReturn(Optional.of("Ingeniería"));
        when(catalogoGateway.findTipoChequera(2)).thenReturn(Optional.of(TipoChequeraEmision.builder().tipoChequeraId(2).nombre("Cuota").geograficaId(1).build()));
        when(catalogoGateway.alternativas(5, 38, 2)).thenReturn(List.of());
        when(catalogoGateway.aranceles(true)).thenReturn(List.of());
        when(catalogoGateway.diseno(5, 38, 2)).thenReturn(List.of());
        when(serieGateway.seriesByPersonaLectivo(any(), any(), any())).thenReturn(List.of());
        when(catalogoGateway.lectivoNombre(38)).thenReturn(Optional.of("Lectivo 2026 - 2027"));
        when(personaGateway.findPersona(any(), any())).thenReturn(PersonaEmision.builder().apellido("González").nombre("Manuel").build());
        when(catalogoGateway.geograficaNombre(1)).thenReturn(Optional.of("Centro"));

        BorradorChequera borrador = service.enriquecer(borrador());

        assertEquals("Ingeniería", borrador.getFacultadNombre());
        assertEquals("Cuota", borrador.getTipoChequeraNombre());
        assertEquals("González", borrador.getPersonaApellido());
        assertEquals("Manuel", borrador.getPersonaNombre());
        assertEquals("Lectivo 2026 - 2027", borrador.getLectivoNombre());
        assertEquals(1, borrador.getGeograficaId());
        assertEquals("Centro", borrador.getGeograficaNombre());
    }

    @Test
    void noRompeElEnriquecidoSiElCatalogoNoResuelveLosNombres() {
        when(catalogoGateway.facultadNombre(5)).thenThrow(new RuntimeException("facultad inexistente"));
        when(catalogoGateway.findTipoChequera(2)).thenThrow(new RuntimeException("tipo inexistente"));
        when(catalogoGateway.alternativas(5, 38, 2)).thenReturn(List.of());
        when(catalogoGateway.aranceles(true)).thenReturn(List.of());
        when(catalogoGateway.diseno(5, 38, 2)).thenReturn(List.of());
        when(serieGateway.seriesByPersonaLectivo(any(), any(), any())).thenReturn(List.of());

        BorradorChequera borrador = service.enriquecer(borrador());

        assertNull(borrador.getFacultadNombre());
        assertNull(borrador.getTipoChequeraNombre());
        assertNotNull(borrador.getAvisos());
        assertTrue(borrador.getAvisos().stream().anyMatch(aviso -> aviso.isBloqueante()));
    }

    @Test
    void creaElBorradorPreservandoLaBecaYElHpumDeLaSerie() {
        SerieEmision serie = SerieEmision.builder()
                .chequeraId(1L)
                .facultadId(5)
                .tipoChequeraId(2)
                .chequeraSerieId(10L)
                .personaId(new BigDecimal("49024730"))
                .documentoId(1)
                .lectivoId(38)
                .arancelTipoId(3)
                .alternativaId(2)
                .cursoId(7)
                .hpum((byte) 5)
                .becaPorcentaje(new BigDecimal("0.30"))
                .becaResolucion("RES-2026-001")
                .becaFecha(OffsetDateTime.parse("2026-03-01T00:00:00-03:00"))
                .becaUserId(77L)
                .build();
        when(personaGateway.findPersona(any(), any())).thenReturn(PersonaEmision.builder().personaId(new BigDecimal("49024730")).documentoId(1)
                        .apellido("Pérez").nombre("Ana").hpum((byte) 9).build());
        when(catalogoGateway.findTipoChequera(2)).thenReturn(Optional.of(TipoChequeraEmision.builder().tipoChequeraId(2).nombre("Cuota").build()));
        when(serieGateway.seriesByPersonaLectivo(any(), any(), eq(38))).thenReturn(List.of(serie));
        when(personaGateway.findDomicilio(any(), any())).thenReturn(null);
        when(catalogoGateway.diseno(5, 38, 2)).thenReturn(List.of());
        when(cuotaGateway.cuotasByChequera(5, 2, 10L)).thenReturn(List.of());
        when(borradorRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(catalogoGateway.facultadNombre(5)).thenThrow(new RuntimeException("sin facultad"));
        when(catalogoGateway.aranceles(true)).thenReturn(List.of());

        BorradorChequera borrador = service.crearBorrador(CrearBorradorData.builder()
                .personaId(new BigDecimal("49024730"))
                .documentoId(1)
                .facultadId(5)
                .lectivoId(38)
                .tipoChequeraId(2)
                .chequeraSerieId(10L)
                .arancelTipoId(3)
                .build(), "tester");

        assertEquals(new BigDecimal("0.30"), borrador.getBecaPorcentaje());
        assertEquals("RES-2026-001", borrador.getBecaResolucion());
        assertEquals(OffsetDateTime.parse("2026-03-01T00:00:00-03:00"), borrador.getBecaFecha());
        assertEquals(77L, borrador.getBecaUserId());
        assertEquals((byte) 5, borrador.getHpum());
        assertEquals(2, borrador.getAlternativaId());
    }

    @Test
    void trataElCeroExplicitoComoSinBecaYNoHeredaLaSerie() {
        SerieEmision serie = serieConBeca();
        stubCreacion(serie);

        BorradorChequera borrador = service.crearBorrador(CrearBorradorData.builder()
                .personaId(new BigDecimal("49024730")).documentoId(1)
                .facultadId(5).lectivoId(38).tipoChequeraId(2)
                .chequeraSerieId(10L)
                .arancelTipoId(3)
                .becaPorcentaje(BigDecimal.ZERO)
                .build(), "tester");

        assertEquals(BigDecimal.ZERO, borrador.getBecaPorcentaje());
        assertNull(borrador.getBecaResolucion());
        assertNull(borrador.getBecaFecha());
        assertNull(borrador.getBecaUserId());
    }

    @Test
    void respetaLaBecaExplicitaDelRequest() {
        SerieEmision serie = serieConBeca();
        stubCreacion(serie);

        BorradorChequera borrador = service.crearBorrador(CrearBorradorData.builder()
                .personaId(new BigDecimal("49024730")).documentoId(1)
                .facultadId(5).lectivoId(38).tipoChequeraId(2)
                .chequeraSerieId(10L)
                .arancelTipoId(3)
                .becaPorcentaje(new BigDecimal("0.10"))
                .build(), "tester");

        assertEquals(new BigDecimal("0.10"), borrador.getBecaPorcentaje());
    }

    @Test
    void actualizarConCeroLimpiaLaBecaCompleta() {
        SerieEmision serie = serieConBeca();
        BorradorChequera abierto = BorradorChequera.builder()
                .borradorId(55L).estado(EstadoBorrador.ABIERTO)
                .personaId(new BigDecimal("49024730")).documentoId(1)
                .facultadId(5).lectivoId(38).tipoChequeraId(2)
                .chequeraSerieId(10L)
                .arancelTipoId(3)
                .becaPorcentaje(new BigDecimal("0.30"))
                .becaResolucion("RES-2026-001")
                .becaFecha(OffsetDateTime.parse("2026-03-01T00:00:00-03:00"))
                .becaUserId(77L)
                .version(1)
                .cuotas(List.of())
                .build();
        when(personaGateway.findPersona(any(), any())).thenReturn(PersonaEmision.builder().personaId(new BigDecimal("49024730")).documentoId(1)
                        .apellido("Pérez").nombre("Ana").build());
        when(catalogoGateway.findTipoChequera(2)).thenReturn(Optional.of(TipoChequeraEmision.builder().tipoChequeraId(2).nombre("Cuota").build()));
        when(serieGateway.seriesByPersonaLectivo(any(), any(), eq(38))).thenReturn(List.of(serie));
        when(borradorRepository.findById(55L)).thenReturn(Optional.of(abierto));
        when(borradorRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(catalogoGateway.facultadNombre(5)).thenThrow(new RuntimeException("sin facultad"));
        when(catalogoGateway.aranceles(true)).thenReturn(List.of());
        when(catalogoGateway.diseno(any(), any(), any())).thenReturn(List.of());
        when(catalogoGateway.alternativas(any(), any(), any())).thenReturn(List.of());
        when(borradorFactory.construirDesdeBorrador(any(), any())).thenReturn(List.of());

        BorradorChequera actualizado = service.actualizarBorrador(55L, ActualizarBorradorData.builder()
                .version(1)
                .becaPorcentaje(BigDecimal.ZERO)
                .build());

        assertEquals(BigDecimal.ZERO, actualizado.getBecaPorcentaje());
        assertNull(actualizado.getBecaResolucion());
        assertNull(actualizado.getBecaFecha());
        assertNull(actualizado.getBecaUserId());
    }

    @Test
    void pasaElPermisoDeEdicionDeImportesAlAplicarEdiciones() {
        stubActualizacion();
        when(personaGateway.claves(38L)).thenReturn(java.util.Set.of("chequeras.emision.editarImportes"));

        service.actualizarBorrador(55L, ActualizarBorradorData.builder()
                .version(1)
                .becaPorcentaje(BigDecimal.ZERO)
                .build(), 38L);

        verify(borradorFactory).aplicarEdiciones(anyList(), anyList(), eq(true));
    }

    @Test
    void sinLaClaveNoHabilitaLaEdicionDeCuotasBloqueadas() {
        stubActualizacion();
        when(personaGateway.claves(38L)).thenReturn(java.util.Set.of());

        service.actualizarBorrador(55L, ActualizarBorradorData.builder()
                .version(1)
                .becaPorcentaje(BigDecimal.ZERO)
                .build(), 38L);

        verify(borradorFactory).aplicarEdiciones(anyList(), anyList(), eq(false));
    }

    @Test
    void sinUsuarioNoHabilitaLaEdicionDeCuotasBloqueadas() {
        stubActualizacion();

        service.actualizarBorrador(55L, ActualizarBorradorData.builder()
                .version(1)
                .becaPorcentaje(BigDecimal.ZERO)
                .build());

        verify(borradorFactory).aplicarEdiciones(anyList(), anyList(), eq(false));
        verify(personaGateway, never()).claves(any());
    }

    private void stubActualizacion() {
        SerieEmision serie = serieConBeca();
        BorradorChequera abierto = BorradorChequera.builder()
                .borradorId(55L).estado(EstadoBorrador.ABIERTO)
                .personaId(new BigDecimal("49024730")).documentoId(1)
                .facultadId(5).lectivoId(38).tipoChequeraId(2)
                .chequeraSerieId(10L)
                .arancelTipoId(3)
                .becaPorcentaje(new BigDecimal("0.30"))
                .becaResolucion("RES-2026-001")
                .becaFecha(OffsetDateTime.parse("2026-03-01T00:00:00-03:00"))
                .becaUserId(77L)
                .version(1)
                .cuotas(List.of())
                .build();
        when(personaGateway.findPersona(any(), any())).thenReturn(PersonaEmision.builder().personaId(new BigDecimal("49024730")).documentoId(1)
                        .apellido("Pérez").nombre("Ana").build());
        when(catalogoGateway.findTipoChequera(2)).thenReturn(Optional.of(TipoChequeraEmision.builder().tipoChequeraId(2).nombre("Cuota").build()));
        when(serieGateway.seriesByPersonaLectivo(any(), any(), eq(38))).thenReturn(List.of(serie));
        when(borradorRepository.findById(55L)).thenReturn(Optional.of(abierto));
        when(borradorRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(catalogoGateway.facultadNombre(5)).thenThrow(new RuntimeException("sin facultad"));
        when(catalogoGateway.aranceles(true)).thenReturn(List.of());
        when(catalogoGateway.diseno(any(), any(), any())).thenReturn(List.of());
        when(catalogoGateway.alternativas(any(), any(), any())).thenReturn(List.of());
        when(borradorFactory.construirDesdeBorrador(any(), any())).thenReturn(List.of());
    }

    private SerieEmision serieConBeca() {
        return SerieEmision.builder()
                .chequeraId(1L)
                .facultadId(5)
                .tipoChequeraId(2)
                .chequeraSerieId(10L)
                .personaId(new BigDecimal("49024730"))
                .documentoId(1)
                .lectivoId(38)
                .arancelTipoId(3)
                .alternativaId(2)
                .cursoId(7)
                .hpum((byte) 5)
                .becaPorcentaje(new BigDecimal("0.30"))
                .becaResolucion("RES-2026-001")
                .becaFecha(OffsetDateTime.parse("2026-03-01T00:00:00-03:00"))
                .becaUserId(77L)
                .build();
    }

    private void stubCreacion(SerieEmision serie) {
        when(personaGateway.findPersona(any(), any())).thenReturn(PersonaEmision.builder().personaId(new BigDecimal("49024730")).documentoId(1)
                        .apellido("Pérez").nombre("Ana").hpum((byte) 9).build());
        when(catalogoGateway.findTipoChequera(2)).thenReturn(Optional.of(TipoChequeraEmision.builder().tipoChequeraId(2).nombre("Cuota").build()));
        when(serieGateway.seriesByPersonaLectivo(any(), any(), eq(38))).thenReturn(List.of(serie));
        when(personaGateway.findDomicilio(any(), any())).thenReturn(null);
        when(catalogoGateway.diseno(5, 38, 2)).thenReturn(List.of());
        when(cuotaGateway.cuotasByChequera(5, 2, 10L)).thenReturn(List.of());
        when(borradorRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(catalogoGateway.facultadNombre(5)).thenThrow(new RuntimeException("sin facultad"));
        when(catalogoGateway.aranceles(true)).thenReturn(List.of());
    }

    @Test
    void arancelTiposSoloOfreceLosHabilitadosEnLosLectivosNuevos() {
        when(catalogoGateway.aranceles(true)).thenReturn(List.of(ArancelTipoEmision.builder().arancelTipoId(9).nombre("Ciclo Completo 50% HPUM").build()));
        when(catalogoGateway.aranceles(false)).thenReturn(List.of(ArancelTipoEmision.builder().arancelTipoId(3).nombre("Ciclo Completo + 1/4 Beca").build(), ArancelTipoEmision.builder().arancelTipoId(9).nombre("Ciclo Completo 50% HPUM").build()));
        when(catalogoGateway.findArancelTipo(3)).thenReturn(Optional.of(ArancelTipoEmision.builder().arancelTipoId(3).nombre("Ciclo Completo + 1/4 Beca").build()));

        assertEquals(List.of(9), ids(service.arancelTipos(38, null)));
        assertEquals(List.of(3, 9), ids(service.arancelTipos(36, null)));
        // El arancel ya elegido por el borrador se ofrece aunque hoy esté deshabilitado.
        assertEquals(List.of(3, 9), ids(service.arancelTipos(38, 3)));
    }

    private static List<Integer> ids(List<ArancelTipoEmision> tipos) {
        return tipos.stream().map(ArancelTipoEmision::getArancelTipoId).toList();
    }

    private BorradorChequera borrador() {        return BorradorChequera.builder()
                .borradorId(1L)
                .personaId(new BigDecimal("49024730"))
                .documentoId(1)
                .facultadId(5)
                .lectivoId(38)
                .tipoChequeraId(2)
                .alternativaId(2)
                .emailPersonal("manuel.gonzalez@um.edu.ar")
                .build();
    }

    @Test
    void retomaElBorradorAbiertoDeLaSerieEnLugarDeDuplicarlo() {
        SerieEmision serie = SerieEmision.builder()
                .chequeraId(100L).facultadId(5).tipoChequeraId(2).chequeraSerieId(10L)
                .personaId(new BigDecimal("49024730")).documentoId(1).lectivoId(38)
                .arancelTipoId(3).alternativaId(2).cursoId(7)
                .build();
        BorradorChequera abierto = BorradorChequera.builder()
                .borradorId(55L).estado(EstadoBorrador.ABIERTO)
                .personaId(new BigDecimal("49024730")).documentoId(1)
                .facultadId(5).lectivoId(38).tipoChequeraId(2).chequeraSerieId(10L)
                .arancelTipoId(3)
                .build();
        when(personaGateway.findPersona(any(), any())).thenReturn(PersonaEmision.builder().apellido("Pérez").nombre("Ana").build());
        when(catalogoGateway.findTipoChequera(2)).thenReturn(Optional.of(TipoChequeraEmision.builder().tipoChequeraId(2).nombre("Cuota").build()));
        when(serieGateway.seriesByPersonaLectivo(any(), any(), any())).thenReturn(List.of(serie));
        when(borradorRepository.findAbiertoBySerie(5, 2, 10L)).thenReturn(java.util.Optional.of(abierto));
        when(borradorRepository.findById(55L)).thenReturn(java.util.Optional.of(abierto));
        when(borradorRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(catalogoGateway.alternativas(any(), any(), any())).thenReturn(List.of());
        when(catalogoGateway.aranceles(true)).thenReturn(List.of());
        when(catalogoGateway.diseno(any(), any(), any())).thenReturn(List.of());

        BorradorChequera resultado = service.crearBorrador(CrearBorradorData.builder()
                .personaId(new BigDecimal("49024730")).documentoId(1)
                .facultadId(5).lectivoId(38).tipoChequeraId(2)
                .chequeraSerieId(10L).arancelTipoId(3)
                .build(), "tester");

        assertEquals(55L, resultado.getBorradorId());
        // Retomar un borrador abierto completa sus cuotas faltantes (y persiste el resultado).
        verify(borradorRepository).save(any());
    }

    @Test
    void retomaElBorradorAbiertoDeUnaChequeraQueTodaviaNoExiste() {
        BorradorChequera abierto = BorradorChequera.builder()
                .borradorId(77L).estado(EstadoBorrador.ABIERTO)
                .personaId(new BigDecimal("49024730")).documentoId(1)
                .facultadId(5).lectivoId(38).tipoChequeraId(2)
                .build();
        when(personaGateway.findPersona(any(), any())).thenReturn(PersonaEmision.builder().apellido("Pérez").nombre("Ana").build());
        when(catalogoGateway.findTipoChequera(2)).thenReturn(Optional.of(TipoChequeraEmision.builder().tipoChequeraId(2).nombre("Cuota").build()));
        when(serieGateway.seriesByPersonaLectivo(any(), any(), any())).thenReturn(List.of());
        when(borradorRepository.findAbiertoByNueva(new BigDecimal("49024730"), 1, 38, 5, 2))
                .thenReturn(java.util.Optional.of(abierto));
        when(borradorRepository.findById(77L)).thenReturn(java.util.Optional.of(abierto));
        when(borradorRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(catalogoGateway.alternativas(any(), any(), any())).thenReturn(List.of());
        when(catalogoGateway.aranceles(true)).thenReturn(List.of());
        when(catalogoGateway.diseno(any(), any(), any())).thenReturn(List.of());

        BorradorChequera resultado = service.crearBorrador(CrearBorradorData.builder()
                .personaId(new BigDecimal("49024730")).documentoId(1)
                .facultadId(5).lectivoId(38).tipoChequeraId(2)
                .build(), "tester");

        assertEquals(77L, resultado.getBorradorId());
        verify(borradorRepository).save(any());
    }

    @Test
    void heredaElArancelDeLaSerieCuandoElRequestNoLoTre() {
        SerieEmision serie = SerieEmision.builder()
                .chequeraId(100L).facultadId(5).tipoChequeraId(2).chequeraSerieId(10L)
                .personaId(new BigDecimal("49024730")).documentoId(1).lectivoId(38)
                .arancelTipoId(9).alternativaId(2).cursoId(7)
                .build();
        when(personaGateway.findPersona(any(), any())).thenReturn(PersonaEmision.builder().apellido("Pérez").nombre("Ana").build());
        when(catalogoGateway.findTipoChequera(2)).thenReturn(Optional.of(TipoChequeraEmision.builder().tipoChequeraId(2).nombre("Cuota").build()));
        when(serieGateway.seriesByPersonaLectivo(any(), any(), any())).thenReturn(List.of(serie));
        when(bajaGateway.findDatosByUnique(5, 2, 10L)).thenReturn(Optional.empty());
        when(borradorRepository.findAbiertoBySerie(5, 2, 10L)).thenReturn(java.util.Optional.empty());
        when(personaGateway.findDomicilio(any(), any())).thenReturn(null);
        when(catalogoGateway.alternativas(any(), any(), any())).thenReturn(List.of());
        when(catalogoGateway.aranceles(true)).thenReturn(List.of());
        when(catalogoGateway.diseno(any(), any(), any())).thenReturn(List.of());
        when(catalogoGateway.facultadNombre(5)).thenThrow(new RuntimeException("sin facultad"));
        when(borradorRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        BorradorChequera borrador = service.crearBorrador(CrearBorradorData.builder()
                .personaId(new BigDecimal("49024730")).documentoId(1)
                .facultadId(5).lectivoId(38).tipoChequeraId(2)
                .chequeraSerieId(10L)
                .build(), "tester");

        assertEquals(9, borrador.getArancelTipoId());
        // El resto de la cabecera sigue heredándose de la serie.
        assertEquals(2, borrador.getAlternativaId());
        assertEquals(7, borrador.getCursoId());
    }

    @Test
    void reparaElBorradorAbiertoQueQuedoConArancelCero() {
        SerieEmision serie = SerieEmision.builder()
                .chequeraId(100L).facultadId(5).tipoChequeraId(2).chequeraSerieId(10L)
                .personaId(new BigDecimal("49024730")).documentoId(1).lectivoId(38)
                .arancelTipoId(9).alternativaId(2).cursoId(7)
                .build();
        BorradorChequera abierto = BorradorChequera.builder()
                .borradorId(55L).estado(EstadoBorrador.ABIERTO)
                .personaId(new BigDecimal("49024730")).documentoId(1)
                .facultadId(5).lectivoId(38).tipoChequeraId(2).chequeraSerieId(10L)
                .arancelTipoId(0)
                .cuotas(List.of(BorradorCuota.builder()
                        .productoId(3).alternativaId(2).cuotaId(1).mes(3).anio(2026)
                        .arancelTipoId(0)
                        .importe1Original(new BigDecimal("3000.00")).importe1Borrador(new BigDecimal("3000.00"))
                        .build()))
                .build();
        BorradorCuota reparada = BorradorCuota.builder()
                .productoId(3).alternativaId(2).cuotaId(1).mes(3).anio(2026)
                .arancelTipoId(9)
                .importe1Original(new BigDecimal("3000.00")).importe1Borrador(new BigDecimal("2700.00"))
                .build();
        when(personaGateway.findPersona(any(), any())).thenReturn(PersonaEmision.builder().apellido("Pérez").nombre("Ana").build());
        when(catalogoGateway.findTipoChequera(2)).thenReturn(Optional.of(TipoChequeraEmision.builder().tipoChequeraId(2).nombre("Cuota").build()));
        when(serieGateway.seriesByPersonaLectivo(any(), any(), any())).thenReturn(List.of(serie));
        when(bajaGateway.findDatosByUnique(5, 2, 10L)).thenReturn(Optional.empty());
        when(borradorRepository.findAbiertoBySerie(5, 2, 10L)).thenReturn(java.util.Optional.of(abierto));
        when(borradorRepository.findById(55L)).thenReturn(java.util.Optional.of(abierto));
        when(borradorFactory.construirDesdeBorrador(any(), any())).thenReturn(List.of(reparada));
        when(borradorRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(catalogoGateway.alternativas(any(), any(), any())).thenReturn(List.of());
        when(catalogoGateway.aranceles(true)).thenReturn(List.of());
        when(catalogoGateway.diseno(any(), any(), any())).thenReturn(List.of());
        when(catalogoGateway.facultadNombre(5)).thenThrow(new RuntimeException("sin facultad"));

        BorradorChequera resultado = service.crearBorrador(CrearBorradorData.builder()
                .personaId(new BigDecimal("49024730")).documentoId(1)
                .facultadId(5).lectivoId(38).tipoChequeraId(2)
                .chequeraSerieId(10L)
                .build(), "tester");

        assertEquals(9, resultado.getArancelTipoId());
        assertEquals(9, resultado.getCuotas().get(0).getArancelTipoId());
        verify(borradorRepository, atLeastOnce()).save(any());
    }

    @Test
    void retomarUnBorradorAbiertoConservaElChequeraCuotaIdDeLasCuotasReconstruidas() {
        SerieEmision serie = SerieEmision.builder()
                .chequeraId(100L).facultadId(5).tipoChequeraId(2).chequeraSerieId(10L)
                .personaId(new BigDecimal("49024730")).documentoId(1).lectivoId(38)
                .arancelTipoId(9).alternativaId(2).cursoId(7)
                .build();
        BorradorCuota original = BorradorCuota.builder()
                .chequeraCuotaId(3166330L)
                .productoId(3).alternativaId(1).cuotaId(10).mes(12).anio(2026)
                .importe1Original(new BigDecimal("445000.00"))
                .importe1Borrador(new BigDecimal("222500.00"))
                .build();
        BorradorChequera abierto = BorradorChequera.builder()
                .borradorId(55L).estado(EstadoBorrador.ABIERTO)
                .personaId(new BigDecimal("49024730")).documentoId(1)
                .facultadId(5).lectivoId(38).tipoChequeraId(2).chequeraSerieId(10L)
                .arancelTipoId(9).alternativaId(2).cursoId(7)
                .cuotas(new ArrayList<>(List.of(original)))
                .build();
        // Simula "Completar (diseño)": la cuota se reconstruye sin el vínculo a la cuota real.
        BorradorCuota reconstruida = BorradorCuota.builder()
                .productoId(3).alternativaId(1).cuotaId(10).mes(12).anio(2026)
                .importe1Original(new BigDecimal("445000.00"))
                .importe1Borrador(new BigDecimal("222500.00"))
                .build();
        when(personaGateway.findPersona(any(), any())).thenReturn(PersonaEmision.builder().apellido("Pérez").nombre("Ana").build());
        when(catalogoGateway.findTipoChequera(2)).thenReturn(Optional.of(TipoChequeraEmision.builder().tipoChequeraId(2).nombre("Cuota").build()));
        when(serieGateway.seriesByPersonaLectivo(any(), any(), any())).thenReturn(List.of(serie));
        when(bajaGateway.findDatosByUnique(5, 2, 10L)).thenReturn(Optional.empty());
        when(borradorRepository.findAbiertoBySerie(5, 2, 10L)).thenReturn(java.util.Optional.of(abierto));
        when(borradorRepository.findById(55L)).thenReturn(java.util.Optional.of(abierto));
        when(borradorFactory.construirDesdeBorrador(any(), any())).thenReturn(List.of(reconstruida));
        when(borradorRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(catalogoGateway.alternativas(any(), any(), any())).thenReturn(List.of());
        when(catalogoGateway.aranceles(true)).thenReturn(List.of());
        when(catalogoGateway.diseno(any(), any(), any())).thenReturn(List.of());
        when(catalogoGateway.facultadNombre(5)).thenThrow(new RuntimeException("sin facultad"));

        BorradorChequera resultado = service.crearBorrador(CrearBorradorData.builder()
                .personaId(new BigDecimal("49024730")).documentoId(1)
                .facultadId(5).lectivoId(38).tipoChequeraId(2)
                .chequeraSerieId(10L)
                .build(), "tester");

        assertEquals(3166330L, resultado.getCuotas().get(0).getChequeraCuotaId());
    }

    @Test
    void laCuotaDePlantillaAplicaLaBecaDeLaSerie() {
        var fila = new PlantillaArancelEmision();
        fila.setProductoId(3);
        fila.setAlternativaId(1);
        fila.setCuotaId(6);
        fila.setPorcentaje(new BigDecimal("100"));
        fila.setImporte1original(new BigDecimal("385000"));
        fila.setImporte2original(new BigDecimal("404250"));
        fila.setImporte3original(new BigDecimal("423500"));
        fila.setImporte1(new BigDecimal("385000"));
        fila.setImporte2(new BigDecimal("404250"));
        fila.setImporte3(new BigDecimal("423500"));
        var datos = DatosConstruccion.builder().becaPorcentaje(new BigDecimal("0.50")).build();

        var cuota = service.nuevaDesdePlantilla(fila, datos, null, 1);

        assertEquals(0, cuota.getImporte1Borrador().compareTo(new BigDecimal("192500")));
        assertEquals(0, cuota.getImporte2Borrador().compareTo(new BigDecimal("202125")));
        assertEquals(0, cuota.getImporte3Borrador().compareTo(new BigDecimal("211750")));
        assertEquals(0, cuota.getImporte1Original().compareTo(new BigDecimal("385000")));
    }

    @Test
    void laCuotaDePlantillaNoAplicaBecaAMatricula() {
        var fila = new PlantillaArancelEmision();
        fila.setProductoId(2);
        fila.setAlternativaId(1);
        fila.setCuotaId(1);
        fila.setPorcentaje(new BigDecimal("100"));
        fila.setImporte1original(new BigDecimal("192500"));
        fila.setImporte2original(new BigDecimal("202125"));
        fila.setImporte3original(new BigDecimal("211750"));
        fila.setImporte1(new BigDecimal("192500"));
        fila.setImporte2(new BigDecimal("202125"));
        fila.setImporte3(new BigDecimal("211750"));
        var datos = DatosConstruccion.builder().becaPorcentaje(new BigDecimal("0.50")).build();

        var cuota = service.nuevaDesdePlantilla(fila, datos, null, 1);

        assertEquals(0, cuota.getImporte1Borrador().compareTo(new BigDecimal("192500")));
    }

    @Test
    void aplicaPoliticaAUnaCuotaManual() {
        BorradorCuota cuota = cuotaPolitica((byte) 0, (byte) 0, (byte) 1, (byte) 0, (byte) 1);
        when(borradorRepository.findById(1L)).thenReturn(Optional.of(borradorConCuota(cuota)));
        when(borradorRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(politicaArancelariaBorradorService.calcular(any(), eq(cuota)))
                .thenAnswer(invocation -> {
                    cuota.setImporte3Borrador(new BigDecimal("176550.00"));
                    return new PoliticaArancelariaBorradorService.ResultadoPoliticaArancelaria(
                            new BigDecimal("176550.00"),
                            new ReferenciaCuota(null, "diseno:3.37.2.3.1.10", "ARANCEL_50", "DISENO",
                                    new BigDecimal("176000.00")),
                            new BigDecimal("176000.00"), "ARANCEL_50");
                });

        BorradorChequera resultado = service.aplicarPoliticaArancelaria(1L, 2, 1, 1);

        BorradorCuota actualizada = resultado.getCuotas().get(0);
        assertEquals(0, actualizada.getImporte3Borrador().compareTo(new BigDecimal("176550.00")));
        assertTrue(actualizada.getVencimiento3().isAfter(OffsetDateTime.parse("2026-11-27T00:00:00-03:00")));
        assertEquals((byte) 1, actualizada.getManual());
        assertEquals((byte) 1, actualizada.getModificado());
        assertEquals((byte) 1, actualizada.getBloqueado());
        verify(borradorRepository).save(any());
    }

    @Test
    void aplicaPoliticaAUnaCuotaNormal() {
        BorradorCuota cuota = cuotaPolitica((byte) 0, (byte) 0, (byte) 0, (byte) 0, (byte) 0);
        when(borradorRepository.findById(1L)).thenReturn(Optional.of(borradorConCuota(cuota)));
        when(borradorRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(politicaArancelariaBorradorService.calcular(any(), eq(cuota)))
                .thenReturn(new PoliticaArancelariaBorradorService.ResultadoPoliticaArancelaria(
                        new BigDecimal("175615.00"), ReferenciaCuota.sinReferencia(), BigDecimal.ZERO,
                        "SIN_REFERENCIA"));

        BorradorChequera resultado = service.aplicarPoliticaArancelaria(1L, 2, 1, 1);

        assertEquals((byte) 1, resultado.getCuotas().get(0).getManual());
        verify(borradorRepository).save(any());
    }

    @Test
    void aplicaPoliticaConTipoDeReferenciaElegido() {
        BorradorCuota cuota = cuotaPolitica((byte) 0, (byte) 0, (byte) 0, (byte) 0, (byte) 0);
        when(borradorRepository.findById(1L)).thenReturn(Optional.of(borradorConCuota(cuota)));
        when(borradorRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(politicaArancelariaBorradorService.calcular(any(), eq(cuota), eq(519)))
                .thenAnswer(invocation -> {
                    cuota.setImporte3Borrador(new BigDecimal("211500.00"));
                    return new PoliticaArancelariaBorradorService.ResultadoPoliticaArancelaria(
                            new BigDecimal("211500.00"),
                            new ReferenciaCuota(null, "diseno:2.37.519.3.1.10", "MISMO_PRODUCTO",
                                    "DISENO_MANUAL", new BigDecimal("211500.00")),
                            new BigDecimal("211500.00"), "MISMO_PRODUCTO");
                });

        BorradorChequera resultado = service.aplicarPoliticaArancelaria(1L, 2, 1, 1, 519, null);

        assertEquals(0, resultado.getCuotas().get(0).getImporte3Borrador()
                .compareTo(new BigDecimal("211500.00")));
        verify(politicaArancelariaBorradorService).calcular(any(), eq(cuota), eq(519));
    }

    @Test
    void previewPoliticaDevuelveCandidatosSiNoHayReferenciaYPermiso() {
        BorradorCuota cuota = cuotaPolitica((byte) 0, (byte) 0, (byte) 0, (byte) 0, (byte) 0);
        when(borradorRepository.findById(1L)).thenReturn(Optional.of(borradorConCuota(cuota)));
        when(catalogoGateway.lectivoIdByFecha(any())).thenReturn(Optional.of(37));
        when(personaGateway.claves(38L)).thenReturn(java.util.Set.of("chequeras.emision.politica.referencia_tipo"));
        PoliticaPreview preview = new PoliticaPreview(true, true, ReferenciaCuota.sinReferencia(),
                List.of(new TipoReferenciaCandidato(519, "Tipo 519", "Mendoza", 1,
                        new BigDecimal("211500"), true)));
        when(politicaArancelariaBorradorService.preview(any(), eq(cuota), eq(true), eq(37), any()))
                .thenReturn(preview);

        PoliticaPreview resultado = service.previewPoliticaArancelaria(1L, 2, 1, 1, 38L);

        assertTrue(resultado.requiereSeleccionReferencia());
        assertTrue(resultado.puedeElegirReferencia());
        assertEquals(1, resultado.tiposReferencia().size());
        assertEquals(519, resultado.tiposReferencia().get(0).tipoChequeraId());
        verify(politicaArancelariaBorradorService).preview(any(), eq(cuota), eq(true), eq(37), any());
    }

    @Test
    void rechazaPoliticaEnCuotasPagadasDeBajaOCompensadas() {
        List<BorradorCuota> cuotas = List.of(
                cuotaPolitica((byte) 1, (byte) 0, (byte) 0, (byte) 0, (byte) 1),
                cuotaPolitica((byte) 0, (byte) 1, (byte) 0, (byte) 0, (byte) 1),
                cuotaPolitica((byte) 0, (byte) 0, (byte) 0, (byte) 1, (byte) 1));

        for (BorradorCuota cuota : cuotas) {
            when(borradorRepository.findById(1L)).thenReturn(Optional.of(borradorConCuota(cuota)));

            EmisionException exception = assertThrows(EmisionException.class,
                    () -> service.aplicarPoliticaArancelaria(1L, 2, 1, 1));

            assertEquals(ReglasEmision.CUOTA_NO_APLICA_POLITICA, exception.getCodigo());
        }
        verify(borradorRepository, never()).save(any());
    }

    @Test
    void noAplicaPoliticaSiLaCuotaNoExisteEnElBorrador() {
        when(borradorRepository.findById(1L)).thenReturn(Optional.of(
                borradorConCuota(cuotaPolitica((byte) 0, (byte) 0, (byte) 0, (byte) 0, (byte) 0))));

        EmisionException exception = assertThrows(EmisionException.class,
                () -> service.aplicarPoliticaArancelaria(1L, 2, 1, 2));

        assertEquals(ReglasEmision.SIN_CUOTAS, exception.getCodigo());
        verify(borradorRepository, never()).save(any());
    }

    private BorradorChequera borradorConCuota(BorradorCuota cuota) {
        return BorradorChequera.builder()
                .borradorId(1L)
                .estado(EstadoBorrador.ABIERTO)
                .personaId(new BigDecimal("49024730"))
                .documentoId(1)
                .facultadId(5)
                .lectivoId(38)
                .tipoChequeraId(2)
                .alternativaId(2)
                .emailPersonal("manuel.gonzalez@um.edu.ar")
                .cuotas(new ArrayList<>(List.of(cuota)))
                .build();
    }

    private BorradorCuota cuotaPolitica(byte pagado, byte baja, byte manual, byte compensada, byte bloqueado) {
        return BorradorCuota.builder()
                .productoId(2)
                .alternativaId(1)
                .cuotaId(1)
                .mes(6)
                .anio(2026)
                .importe1Borrador(new BigDecimal("160500.00"))
                .importe2Borrador(new BigDecimal("168525.00"))
                .importe3Borrador(new BigDecimal("175615.00"))
                .vencimiento1(OffsetDateTime.parse("2026-06-19T00:00:00-03:00"))
                .vencimiento2(OffsetDateTime.parse("2026-06-30T00:00:00-03:00"))
                .vencimiento3(OffsetDateTime.parse("2026-11-27T00:00:00-03:00"))
                .pagado(pagado)
                .baja(baja)
                .manual(manual)
                .compensada(compensada)
                .modificado((byte) 0)
                .bloqueado(bloqueado)
                .build();
    }
}
