package um.tesoreria.core.hexagonal.cobranza.debito.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.cobranza.debito.application.exception.DebitoException;
import um.tesoreria.core.hexagonal.cobranza.debito.domain.model.Debito;
import um.tesoreria.core.hexagonal.cobranza.debito.domain.ports.out.DebitoRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DebitoServiceTest {

    @Mock
    DebitoRepository repository;

    @Test
    void consultaPorChequeraYGuardaLaActualizacionPreservandoAuditoria() {
        Debito actual = Debito.builder().debitoId(9L).facultadId(1).observaciones("vieja").build();
        when(repository.findByDebitoId(9L)).thenReturn(Optional.of(actual));
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(repository.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(1, 2, 100L))
                .thenReturn(List.of(actual));

        DebitoService service = new DebitoService(repository);
        assertThat(service.findAllByChequera(1, 2, 100L)).containsExactly(actual);
        Debito cambios = Debito.builder().debitoId(9L).facultadId(1).observaciones("nueva")
                .rechazado((byte) 1).build();
        Debito resultado = service.update(cambios, 9L);

        assertThat(resultado.getDebitoId()).isEqualTo(9L);
        assertThat(resultado.getObservaciones()).isEqualTo("nueva");
        assertThat(resultado.getRechazado()).isEqualTo((byte) 1);
        verify(repository).save(any());
    }

    @Test
    void unDebitoInexistenteLanzaLaExcepcionDelSlice() {
        when(repository.findByDebitoId(7L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> new DebitoService(repository).findByDebitoId(7L))
                .isInstanceOf(DebitoException.class);
    }
}
