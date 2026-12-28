package um.tesoreria.core.hexagonal.chequera.emision.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.BorradorChequera;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.BorradorSede;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.EstadoBorrador;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.FacultadEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.GeograficaEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.LectivoEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.PaginaBorradores;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.PersonaEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.ResumenBorradoresSede;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.TipoChequeraEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.BorradorChequeraRepository;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionCatalogoGateway;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionPersonaGateway;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BorradorConsultaServiceTest {

    @Mock
    private BorradorChequeraRepository borradorRepository;
    @Mock
    private BorradorEmisionService borradorEmisionService;
    @Mock
    private EmisionCatalogoGateway catalogoGateway;
    @Mock
    private EmisionPersonaGateway personaGateway;
    @InjectMocks
    private BorradorConsultaService service;

    private void catalogos() {
        when(catalogoGateway.tiposChequera()).thenReturn(List.of(
                TipoChequeraEmision.builder().tipoChequeraId(1).geograficaId(1).build(),
                TipoChequeraEmision.builder().tipoChequeraId(2).geograficaId(2).build(),
                TipoChequeraEmision.builder().tipoChequeraId(3).geograficaId(null).build()));
        when(catalogoGateway.facultades()).thenReturn(List.of(
                new FacultadEmision(14, "Facultad de Ciencias Médicas"),
                new FacultadEmision(15, "Escuela Técnica")));
        when(catalogoGateway.geograficas()).thenReturn(List.of(
                new GeograficaEmision(1, "Mendoza"),
                new GeograficaEmision(2, "San Rafael")));
    }

    @Test
    void resumenAgrupaPorFacultadYSedeDerivadaDelTipoDeChequera() {
        catalogos();
        when(borradorRepository.findAllSedesByLectivoIdAndEstado(38, EstadoBorrador.ABIERTO)).thenReturn(List.of(
                new BorradorSede(14, 1),
                new BorradorSede(14, 1),
                new BorradorSede(14, 2),
                new BorradorSede(15, 1)));

        List<ResumenBorradoresSede> resumen = service.resumenLectivo(38);

        assertThat(resumen).containsExactly(
                new ResumenBorradoresSede(14, "Facultad de Ciencias Médicas", 1, "Mendoza", 2L),
                new ResumenBorradoresSede(14, "Facultad de Ciencias Médicas", 2, "San Rafael", 1L),
                new ResumenBorradoresSede(15, "Escuela Técnica", 1, "Mendoza", 1L));
    }

    @Test
    void resumenDescartaBorradoresConTipoSinSede() {
        when(catalogoGateway.tiposChequera()).thenReturn(List.of(
                TipoChequeraEmision.builder().tipoChequeraId(3).geograficaId(null).build()));
        when(borradorRepository.findAllSedesByLectivoIdAndEstado(38, EstadoBorrador.ABIERTO))
                .thenReturn(List.of(new BorradorSede(14, 3)));

        assertThat(service.resumenLectivo(38)).isEmpty();
    }

    @Test
    void resumenSinBorradoresDevuelveListaVaciaSinCargarCatalogosDeNombres() {
        when(catalogoGateway.tiposChequera()).thenReturn(List.of());
        when(borradorRepository.findAllSedesByLectivoIdAndEstado(38, EstadoBorrador.ABIERTO)).thenReturn(List.of());

        assertThat(service.resumenLectivo(38)).isEmpty();
    }

    @Test
    void resumenConLectivoNuloDevuelveListaVacia() {
        assertThat(service.resumenLectivo(null)).isEmpty();
    }

    @Test
    void listarPorSedeFiltraLaSedeDerivadaYOrdenaPorApellidoYNombre() {
        when(catalogoGateway.tiposChequera()).thenReturn(List.of(
                TipoChequeraEmision.builder().tipoChequeraId(1).geograficaId(1).build(),
                TipoChequeraEmision.builder().tipoChequeraId(2).geograficaId(2).build()));
        BorradorChequera perez = BorradorChequera.builder().borradorId(2L).facultadId(14)
                .tipoChequeraId(1).personaApellido("Pérez").personaNombre("Ana").build();
        BorradorChequera alvarez = BorradorChequera.builder().borradorId(1L).facultadId(14)
                .tipoChequeraId(1).personaApellido("Álvarez").personaNombre("Beto").build();
        BorradorChequera otraSede = BorradorChequera.builder().borradorId(3L).facultadId(14)
                .tipoChequeraId(2).personaApellido("Aaa").personaNombre("Zzz").build();
        when(borradorRepository.findAllByLectivoIdAndFacultadIdAndEstado(38, 14, EstadoBorrador.ABIERTO))
                .thenReturn(List.of(perez, otraSede, alvarez));
        when(borradorEmisionService.enriquecerParaConsulta(any())).thenAnswer(invocation -> invocation.getArgument(0));

        List<BorradorChequera> resultado = service.listarPorSede(14, 38, 1);

        assertThat(resultado).extracting(BorradorChequera::getBorradorId).containsExactly(1L, 2L);
    }

    @Test
    void listarPorSedeConParametrosNulosDevuelveListaVacia() {
        assertThat(service.listarPorSede(null, 38, 1)).isEmpty();
        assertThat(service.listarPorSede(14, null, 1)).isEmpty();
        assertThat(service.listarPorSede(14, 38, null)).isEmpty();
    }

    @Test
    void listarDevuelveLaPaginaConNombresEnBloqueYElCreador() {
        when(catalogoGateway.tiposChequera()).thenReturn(List.of(
                TipoChequeraEmision.builder().tipoChequeraId(1).geograficaId(1).nombre("Grado").build()));
        when(catalogoGateway.facultades()).thenReturn(List.of(
                new FacultadEmision(14, "Facultad de Ciencias Médicas")));
        when(catalogoGateway.geograficas()).thenReturn(List.of(new GeograficaEmision(1, "Mendoza")));
        when(catalogoGateway.lectivos()).thenReturn(List.of(new LectivoEmision(38, "Lectivo 2026")));
        BorradorChequera borrador = BorradorChequera.builder()
                .borradorId(9L).estado(EstadoBorrador.ABIERTO)
                .personaId(new BigDecimal("1234567")).documentoId(1)
                .facultadId(14).tipoChequeraId(1).geograficaId(1).lectivoId(38)
                .usuarioId("42")
                .build();
        when(borradorRepository.findAllByLectivoIdAndFacultadIdAndTipoChequeraIdInAndEstado(38, 14,
                List.of(1), EstadoBorrador.ABIERTO, 0, 20))
                .thenReturn(new PaginaBorradores(List.of(borrador), 1));
        when(personaGateway.personas(List.of("1234567.1")))
                .thenReturn(Map.of("1234567.1", PersonaEmision.builder().apellido("Gómez")
                        .nombre("Luis").build()));
        when(personaGateway.nombreUsuario("42")).thenReturn("Pérez, Ana");

        var respuesta = service.listar(38, 14, 1, 0, 20);

        assertThat(respuesta.total()).isEqualTo(1);
        assertThat(respuesta.items()).hasSize(1);
        assertThat(respuesta.items().get(0).personaApellido()).isEqualTo("Gómez");
        assertThat(respuesta.items().get(0).facultadNombre()).isEqualTo("Facultad de Ciencias Médicas");
        assertThat(respuesta.items().get(0).geograficaNombre()).isEqualTo("Mendoza");
        assertThat(respuesta.items().get(0).tipoChequeraNombre()).isEqualTo("Grado");
        assertThat(respuesta.items().get(0).lectivoNombre()).isEqualTo("Lectivo 2026");
        assertThat(respuesta.items().get(0).usuarioNombre()).isEqualTo("Pérez, Ana");
    }

    @Test
    void contarUsaLosTiposDeLaSedeYDevuelveCeroSinFiltros() {
        when(catalogoGateway.tiposChequera()).thenReturn(List.of(
                TipoChequeraEmision.builder().tipoChequeraId(1).geograficaId(1).build(),
                TipoChequeraEmision.builder().tipoChequeraId(2).geograficaId(2).build()));
        when(borradorRepository.countByLectivoIdAndFacultadIdAndTipoChequeraIdInAndEstado(38, 14,
                List.of(1), EstadoBorrador.ABIERTO)).thenReturn(3L);

        assertThat(service.contar(14, 38, 1)).isEqualTo(3L);
        assertThat(service.contar(null, 38, 1)).isZero();
        assertThat(service.contar(14, null, 1)).isZero();
        assertThat(service.contar(14, 38, null)).isZero();
    }
}
