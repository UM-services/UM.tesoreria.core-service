package um.tesoreria.core.hexagonal.chequera.baja.infrastructure.persistence.adapter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.BajaReporte;
import um.tesoreria.core.hexagonal.chequera.baja.infrastructure.persistence.entity.BajaEntity;
import um.tesoreria.core.hexagonal.chequera.baja.infrastructure.persistence.mapper.BajaMapper;
import um.tesoreria.core.hexagonal.chequera.baja.infrastructure.persistence.repository.JpaBajaRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByIdUseCase;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JpaBajaRepositoryAdapterTest {

    @Mock
    private JpaBajaRepository repository;
    @Mock
    private GetChequeraSerieByIdUseCase getChequeraSerieByIdUseCase;

    private JpaBajaRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new JpaBajaRepositoryAdapter(repository, new BajaMapper(), getChequeraSerieByIdUseCase);
    }

    @Test
    void filtraLasBajasPorLaGeograficaDeSuChequeraSerie() {
        var fecha = OffsetDateTime.parse("2003-08-25T00:00:00Z");
        var bajaMendoza = BajaEntity.builder().bajaId(2L).chequeraId(131L).lectivoId(14)
                .fecha(fecha).observaciones("").egresado((byte) 0).build();
        var bajaOtra = BajaEntity.builder().bajaId(3L).chequeraId(132L).lectivoId(14)
                .fecha(fecha).observaciones("").egresado((byte) 1).build();
        when(repository.findAllByLectivoId(14)).thenReturn(List.of(bajaMendoza, bajaOtra));
        when(getChequeraSerieByIdUseCase.getById(131L))
                .thenReturn(Optional.of(ChequeraSerie.builder().geograficaId(1).build()));
        when(getChequeraSerieByIdUseCase.getById(132L))
                .thenReturn(Optional.of(ChequeraSerie.builder().geograficaId(2).build()));

        var bajas = adapter.findAllByLectivoIdAndChequeraSerieGeograficaId(14, 1);
        var reportes = adapter.findReporteByLectivoIdAndChequeraSerieGeograficaId(14, 1);

        assertThat(bajas).extracting(baja -> baja.getBajaId()).containsExactly(2L);
        assertThat(reportes).containsExactly(new BajaReporte(131L, fecha, "", (byte) 0));
    }

}
