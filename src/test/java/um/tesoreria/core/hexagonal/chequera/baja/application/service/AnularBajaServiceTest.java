package um.tesoreria.core.hexagonal.chequera.baja.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import um.tesoreria.core.hexagonal.chequera.baja.application.exception.BajaException;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.DatosBaja;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.DebitoBaja;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.ResultadoAnulacionBaja;
import um.tesoreria.core.hexagonal.chequera.baja.domain.ports.out.AnulacionBajaGateway;
import um.tesoreria.core.hexagonal.chequera.baja.domain.ports.out.DebitoBajaRepository;
import um.tesoreria.core.hexagonal.chequera.baja.domain.ports.out.SeguroBajaRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AnularBajaServiceTest {

    @Mock
    private BajaService bajaService;
    @Mock
    private AnulacionBajaGateway anulacionBajaGateway;
    @Mock
    private DebitoBajaRepository debitoBajaRepository;
    @Mock
    private SeguroBajaRepository seguroBajaRepository;

    private AnularBajaService service;

    @BeforeEach
    void setUp() {
        service = new AnularBajaService(bajaService, anulacionBajaGateway, debitoBajaRepository, seguroBajaRepository);
        when(bajaService.findDatosByUnique(6, 2, 123L)).thenReturn(Optional.of(new DatosBaja(
                6, 2, 123L, 1, new BigDecimal("45719365"), 12345678,
                OffsetDateTime.parse("2026-03-15T00:00:00Z"), "Baja")));
        when(anulacionBajaGateway.findCuotas(6, 2, 123L)).thenReturn(List.of(
                new AnulacionBajaGateway.CuotaBaja(99L, 6, 2, 123L, 1, 1, 1)));
        when(debitoBajaRepository.findAllAsociados(any(), any(), any(), any(), any(), any()))
                .thenReturn(List.of(DebitoBaja.builder().debitoId(10L).build()));
    }

    @Test
    void anulaLaBajaEnUnaSolaOperacion() {
        ResultadoAnulacionBaja resultado = service.anular(6, 2, 123L);

        assertThat(resultado.cuotasActualizadas()).isEqualTo(1);
        assertThat(resultado.debitosActualizados()).isEqualTo(1);
        assertThat(resultado.bajaEliminada()).isTrue();
        verify(anulacionBajaGateway).marcarCuotaActiva(99L);
        verify(anulacionBajaGateway).recalcularTotal(6, 2, 123L, 1, 1);
        verify(debitoBajaRepository).limpiarFechaBaja(10L);
        verify(seguroBajaRepository).resetBaja(12345678, new BigDecimal("45719365"), 1);
        verify(bajaService).deleteByUnique(6, 2, 123L);
    }

    @Test
    void fallaSiNoHayBajaVigente() {
        when(bajaService.findDatosByUnique(6, 2, 999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.anular(6, 2, 999L))
                .isInstanceOf(BajaException.class);
        verify(bajaService, never()).deleteByUnique(any(), any(), any());
    }
}
