package um.tesoreria.core.hexagonal.chequera.tipoChequera.application.service;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.application.exception.TipoChequeraSedeException;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraSede;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.out.TipoChequeraSedeGateway;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.out.TipoChequeraSedeRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TipoChequeraSedeServiceTest {
    @Test
    void moduloSTesoreDevuelveTodasLasSedes() {
        TipoChequeraSedeRepository repository = mock(TipoChequeraSedeRepository.class);
        TipoChequeraSedeGateway gateway = mock(TipoChequeraSedeGateway.class);
        var sede = TipoChequeraSede.builder().tipoChequeraId(1).nombre("Cuota").build();
        when(repository.findAll()).thenReturn(List.of(sede));
        var service = new TipoChequeraSedeService(repository, gateway);

        assertThat(service.findAllByGeograficaId(2, "STesore")).containsExactly(sede);
    }

    @Test
    void lectivoYFacultadFiltraPorSedeYUsaIdsDeSeries() {
        TipoChequeraSedeRepository repository = mock(TipoChequeraSedeRepository.class);
        TipoChequeraSedeGateway gateway = mock(TipoChequeraSedeGateway.class);
        var sede = TipoChequeraSede.builder().tipoChequeraId(4).nombre("Cuota").build();
        when(gateway.findTipoChequeraIdsByLectivoIdAndFacultadIdAndGeograficaId(10, 2, 5))
                .thenReturn(List.of(4));
        when(repository.findAllByIds(List.of(4))).thenReturn(List.of(sede));
        var service = new TipoChequeraSedeService(repository, gateway);

        assertThat(service.findAllByLectivoIdAndFacultadId(10, 2, 5, "Otro")).containsExactly(sede);
    }

    @Test
    void tableroFiltraTipoYClase() {
        TipoChequeraSedeRepository repository = mock(TipoChequeraSedeRepository.class);
        TipoChequeraSedeGateway gateway = mock(TipoChequeraSedeGateway.class);
        when(gateway.findTipoChequeraIdsByGeograficaIdAndFacultadIdInAndLectivoIdIn(3, List.of(1, 2, 3, 4, 5, 14, 15),
                List.of(9, 10))).thenReturn(List.of(8));
        when(repository.findAllByTipoChequeraIdInAndClaseChequeraIdIn(List.of(8), List.of(2, 5)))
                .thenReturn(List.of(TipoChequeraSede.builder().tipoChequeraId(8).build()));
        var service = new TipoChequeraSedeService(repository, gateway);

        assertThat(service.findAllByLectivoIdAndGeograficaId(10, 3)).hasSize(1);
    }

    @Test
    void personaUsaIdsDeSeriesDeLaPersona() {
        TipoChequeraSedeRepository repository = mock(TipoChequeraSedeRepository.class);
        TipoChequeraSedeGateway gateway = mock(TipoChequeraSedeGateway.class);
        when(gateway.findTipoChequeraIdsByPersonaIdAndDocumentoIdAndLectivoIdAndFacultadId(
                new BigDecimal("123"), 1, 10, 2)).thenReturn(List.of(5));
        when(repository.findAllByIds(List.of(5))).thenReturn(List.of(TipoChequeraSede.builder().tipoChequeraId(5).build()));
        var service = new TipoChequeraSedeService(repository, gateway);

        assertThat(service.findAllByPersonaId(new BigDecimal("123"), 1, 10, 2)).hasSize(1);
    }

    @Test
    void findByTipoChequeraIdLanzaSiNoExiste() {
        TipoChequeraSedeRepository repository = mock(TipoChequeraSedeRepository.class);
        when(repository.findByTipoChequeraId(99)).thenReturn(Optional.empty());
        var service = new TipoChequeraSedeService(repository, mock(TipoChequeraSedeGateway.class));

        assertThatThrownBy(() -> service.findByTipoChequeraId(99)).isInstanceOf(TipoChequeraSedeException.class);
    }
}
