package um.tesoreria.core.hexagonal.contratos.contrato.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.contratos.contrato.application.service.ContratoService;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.AjusteContrato;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.Contrato;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoPeriodo;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.in.ContratoFacturaUseCase;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.in.ContratoPeriodoUseCase;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.out.ContratoExternoGateway;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContratoToolServiceTest {

    @Mock
    private ContratoFacturaUseCase contratoFacturaService;

    @Mock
    private ContratoPeriodoUseCase contratoPeriodoService;

    @Mock
    private ContratoService contratoService;

    @Mock
    private ContratoExternoGateway contratoExternoGateway;

    @InjectMocks
    private ContratoToolService service;

    @Test
    void resetMarcaTemporal_poneEnCeroLosPeriodosMarcados() {
        ContratoPeriodo primero = new ContratoPeriodo();
        primero.setContratoPeriodoId(1L);
        primero.setMarcaTemporal((byte) 1);
        ContratoPeriodo segundo = new ContratoPeriodo();
        segundo.setContratoPeriodoId(2L);
        segundo.setMarcaTemporal((byte) 1);
        when(contratoPeriodoService.findAllMarcadoByContrato(5L)).thenReturn(List.of(primero, segundo));

        Boolean result = service.resetMarcaTemporal(5L);

        assertThat(result).isTrue();
        assertThat(primero.getMarcaTemporal()).isZero();
        assertThat(segundo.getMarcaTemporal()).isZero();
        verify(contratoPeriodoService).saveAll(List.of(primero, segundo));
    }

    @Test
    void resetMarcaTemporal_sinPeriodosMarcados_noGuardaNada() {
        when(contratoPeriodoService.findAllMarcadoByContrato(5L)).thenReturn(List.of());

        Boolean result = service.resetMarcaTemporal(5L);

        assertThat(result).isTrue();
        verify(contratoPeriodoService, never()).saveAll(any());
    }

    private static final OffsetDateTime REFERENCIA = OffsetDateTime.parse("2026-12-01T00:00:00Z");

    private static Contrato contrato(Long id, String canon, String canonSinAjuste) {
        return Contrato.builder()
                .contratoId(id)
                .personaId(new BigDecimal("100"))
                .documentoId(1)
                .facultadId(1)
                .geograficaId(2)
                .desde(REFERENCIA)
                .hasta(REFERENCIA.plusMonths(2))
                .canonMensual(new BigDecimal(canon))
                .canonMensualSinAjuste(new BigDecimal(canonSinAjuste))
                .build();
    }

    @Test
    void previewAjuste_aplicaElPorcentajeSobreElCanonSinAjuste() {
        when(contratoService.getContratosAjustables(REFERENCIA))
                .thenReturn(List.of(contrato(7L, "1000", "1000")));

        AjusteContrato ajuste = service.previewAjuste(REFERENCIA, new BigDecimal("10"));

        assertThat(ajuste.items()).singleElement()
                .satisfies(item -> assertThat(item.canonNuevo()).isEqualByComparingTo("1100"));
        assertThat(ajuste.totalAntes()).isEqualByComparingTo("1000");
        assertThat(ajuste.totalDespues()).isEqualByComparingTo("1100");
        verifyNoInteractions(contratoPeriodoService);
    }

    @Test
    void previewAjuste_redondeaAlEnteroConRedondeoBancario() {
        when(contratoService.getContratosAjustables(REFERENCIA))
                .thenReturn(List.of(contrato(7L, "1050", "1050")));

        AjusteContrato ajuste = service.previewAjuste(REFERENCIA, new BigDecimal("2.5"));

        // 1050 * 1.025 = 1076.25 -> HALF_EVEN -> 1076
        assertThat(ajuste.items()).singleElement()
                .satisfies(item -> assertThat(item.canonNuevo()).isEqualByComparingTo("1076"));
    }

    @Test
    void aplicarAjuste_guardaElCanonNuevoYNoTocaLosPeriodos() {
        Contrato existente = contrato(7L, "1000", "1000");
        when(contratoService.getContratosAjustables(REFERENCIA)).thenReturn(List.of(existente));

        AjusteContrato ajuste = service.aplicarAjuste(REFERENCIA, new BigDecimal("10"));

        assertThat(existente.getCanonMensual()).isEqualByComparingTo("1100");
        assertThat(ajuste.items()).hasSize(1);
        verify(contratoService).saveAllContratos(List.of(existente));
        verifyNoInteractions(contratoPeriodoService);
    }
}
