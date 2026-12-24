package um.tesoreria.core.hexagonal.cobranza.importacionPago.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.cobranza.debito.domain.model.Debito;
import um.tesoreria.core.hexagonal.cobranza.debito.domain.ports.in.ChequeraDebitoUseCase;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.model.DebitoCobranza;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JpaDebitoCobranzaRepositoryAdapterTest {

    @Mock
    private ChequeraDebitoUseCase chequeraDebitoUseCase;

    @InjectMocks
    private JpaDebitoCobranzaRepositoryAdapter adapter;

    @Test
    void findByIdYPorCuotaMapeanElDebitoCompleto() {
        Debito debito = Debito.builder()
                .debitoId(55L)
                .facultadId(6)
                .tipoChequeraId(2)
                .chequeraSerieId(123L)
                .productoId(1)
                .alternativaId(1)
                .cuotaId(2)
                .debitoTipoId(1)
                .rechazado((byte) 1)
                .motivoRechazo("TARJETA VENCIDA")
                .archivoBancoId(10L)
                .build();
        when(chequeraDebitoUseCase.findOptionalByDebitoId(55L)).thenReturn(Optional.of(debito));
        when(chequeraDebitoUseCase.findOptionalByCuota(6, 2, 123L, 1, 1, 2, 1))
                .thenReturn(Optional.of(debito));

        DebitoCobranza porId = adapter.findById(55L).orElseThrow();
        DebitoCobranza porCuota = adapter.findByCuota(6, 2, 123L, 1, 1, 2, 1).orElseThrow();

        assertThat(porId.getDebitoId()).isEqualTo(55L);
        assertThat(porId.getChequeraSerieId()).isEqualTo(123L);
        assertThat(porId.getRechazado()).isEqualTo((byte) 1);
        assertThat(porId.getMotivoRechazo()).isEqualTo("TARJETA VENCIDA");
        assertThat(porId.getArchivoBancoId()).isEqualTo(10L);
        assertThat(porCuota.getDebitoId()).isEqualTo(55L);
        assertThat(porCuota.getDebitoTipoId()).isEqualTo(1);
    }

    @Test
    void marcarArchivoYRechazadoDeleganEnElPuertoPublico() {
        adapter.marcarArchivoBanco(55L, 10L);
        adapter.marcarRechazado(55L, "TARJETA VENCIDA", 10L);

        verify(chequeraDebitoUseCase).marcarArchivoBanco(55L, 10L);
        verify(chequeraDebitoUseCase).marcarRechazado(55L, "TARJETA VENCIDA", 10L);
    }

    @Test
    void findAllByArchivoBancoIdsCortoYTraduceLosDebitos() {
        adapter.findAllByArchivoBancoIds(List.of());
        verifyNoInteractions(chequeraDebitoUseCase);

        when(chequeraDebitoUseCase.findAllByArchivoBancoIds(List.of(10L, 11L)))
                .thenReturn(List.of(
                        Debito.builder().debitoId(55L).facultadId(6).tipoChequeraId(2)
                                .chequeraSerieId(123L).productoId(1).alternativaId(1).cuotaId(1)
                                .archivoBancoId(10L).build(),
                        Debito.builder().debitoId(56L).facultadId(6).tipoChequeraId(2)
                                .chequeraSerieId(123L).productoId(1).alternativaId(1).cuotaId(2)
                                .archivoBancoId(11L).build()));

        List<DebitoCobranza> result = adapter.findAllByArchivoBancoIds(List.of(10L, 11L));

        assertThat(result).extracting(DebitoCobranza::getDebitoId).containsExactly(55L, 56L);
        assertThat(result).extracting(DebitoCobranza::getArchivoBancoId).containsExactly(10L, 11L);
    }
}
