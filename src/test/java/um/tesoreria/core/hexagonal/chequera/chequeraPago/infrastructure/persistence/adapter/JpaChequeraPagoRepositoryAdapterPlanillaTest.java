package um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoPlanilla;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.out.ChequeraPagoReferenciaGateway;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.mapper.ChequeraPagoMapper;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.repository.JpaChequeraPagoRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByFacultadUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JpaChequeraPagoRepositoryAdapterPlanillaTest {

    private final JpaChequeraPagoRepository repository = mock(JpaChequeraPagoRepository.class);
    private final ChequeraPagoMapper mapper = mock(ChequeraPagoMapper.class);
    private final ChequeraPagoReferenciaGateway referenciaGateway = mock(ChequeraPagoReferenciaGateway.class);
    private final GetChequeraSerieByFacultadUseCase getChequeraSerieByFacultadUseCase =
            mock(GetChequeraSerieByFacultadUseCase.class);
    private final JpaChequeraPagoRepositoryAdapter adapter =
            new JpaChequeraPagoRepositoryAdapter(repository, mapper, referenciaGateway,
                    getChequeraSerieByFacultadUseCase);

    // protects=la planilla se delega a la consulta de proyección con la sede; fails_when=arma entidades
    // anidadas o ignora la sede.
    @Test
    void delegaLaPlanillaAProyeccionConSede() {
        when(getChequeraSerieByFacultadUseCase.getAllByFacultadAndLectivoAndTipo(14, 1, 38))
                .thenReturn(List.of(serie(5L, 1)));
        when(repository.findPlanilla(14, 38, List.of(5L))).thenReturn(List.of(planilla()));

        var planilla = adapter.findPlanilla(14, 38, 1, 1);

        assertThat(planilla).hasSize(1);
        var fila = planilla.get(0);
        assertThat(fila.getFacultadNombre()).isEqualTo("Facultad");
        assertThat(fila.getTipoChequeraNombre()).isEqualTo("Tipo");
        assertThat(fila.getLectivoNombre()).isEqualTo("Lectivo");
        assertThat(fila.getGeograficaId()).isEqualTo(1);
        assertThat(fila.getGeograficaNombre()).isEqualTo("Sede 1");
        assertThat(fila.getPersonaId()).isEqualByComparingTo("111");
        assertThat(fila.getDocumentoId()).isEqualTo(111);
        assertThat(fila.getApellido()).isEqualTo("Pérez");
        assertThat(fila.getNombre()).isEqualTo("Ana");
        assertThat(fila.getMes()).isEqualTo(1);
        assertThat(fila.getAnho()).isEqualTo(2026);
        assertThat(fila.getImporte()).isEqualByComparingTo("1000");
        assertThat(fila.getTipoPagoNombre()).isEqualTo("Efectivo");
        assertThat(fila.getEmailInstitucional()).isEqualTo("institucional@um.edu.ar");
        assertThat(fila.getEmailPersonal()).isEqualTo("personal@um.edu.ar");
    }

    @Test
    void sinSedeUsaIgualLaResolucionDeSeries() {
        when(getChequeraSerieByFacultadUseCase.getAllByFacultadAndLectivoAndTipo(14, 1, 38))
                .thenReturn(List.of(serie(5L, 1)));
        when(repository.findPlanilla(14, 38, List.of(5L))).thenReturn(List.of());

        adapter.findPlanilla(14, 38, 1, 0);

        verify(repository).findPlanilla(14, 38, List.of(5L));
    }

    private ChequeraSerie serie(Long chequeraSerieId, Integer geograficaId) {
        return ChequeraSerie.builder()
                .facultadId(14)
                .tipoChequeraId(38)
                .chequeraSerieId(chequeraSerieId)
                .lectivoId(1)
                .geograficaId(geograficaId)
                .build();
    }

    private ChequeraPagoPlanilla planilla() {
        return ChequeraPagoPlanilla.builder()
                .chequeraPagoId(1L)
                .facultadId(14)
                .facultadNombre("Facultad")
                .tipoChequeraId(38)
                .tipoChequeraNombre("Tipo")
                .chequeraSerieId(1L)
                .lectivoId(1)
                .lectivoNombre("Lectivo")
                .geograficaId(1)
                .geograficaNombre("Sede 1")
                .personaId(BigDecimal.valueOf(111))
                .documentoId(111)
                .apellido("Pérez")
                .nombre("Ana")
                .mes(1)
                .anho(2026)
                .fecha(OffsetDateTime.parse("2026-03-01T10:00:00-03:00"))
                .importe(BigDecimal.valueOf(1000))
                .tipoPagoNombre("Efectivo")
                .emailInstitucional("institucional@um.edu.ar")
                .emailPersonal("personal@um.edu.ar")
                .build();
    }
}
