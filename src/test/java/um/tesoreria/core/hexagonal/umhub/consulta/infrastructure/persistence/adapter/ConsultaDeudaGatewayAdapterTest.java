package um.tesoreria.core.hexagonal.umhub.consulta.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaDeuda;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaDeudaChequera;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaVencimiento;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetDeudaPersonaUseCase;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ConsultaDeudaGatewayAdapterTest {

    private final GetDeudaPersonaUseCase deudaUseCase = mock(GetDeudaPersonaUseCase.class);
    private final ConsultaDeudaGatewayAdapter adapter = new ConsultaDeudaGatewayAdapter(deudaUseCase);

    @Test
    void mapeaDeudaChequerasYVencimientosDelModoPedido() {
        BigDecimal numero = new BigDecimal("30123456");
        when(deudaUseCase.deudaByPersona(numero, 1)).thenReturn(PersonaDeuda.builder()
                .cuotas(2).deuda(new BigDecimal("100.00"))
                .deudas(List.of(PersonaDeudaChequera.builder()
                        .personaId(numero).documentoId(1).facultadId(2).facultad("Ingenieria")
                        .tipochequeraId(400).tipochequera("Matricula").chequeraserieId(1567L)
                        .lectivoId(37).lectivo("2026").alternativaId(1).total(new BigDecimal("120"))
                        .deuda(new BigDecimal("100")).cuotas(2).chequeraId(331541L)
                        .vencimiento1(java.time.OffsetDateTime.parse("2026-10-01T00:00:00Z"))
                        .importe1(new BigDecimal("50")).build()))
                .vencimientos(List.of(PersonaVencimiento.builder()
                        .chequeraCuotaId(99L).mercadoPagoContextId(5L).producto("Cuota")
                        .periodo("2026-10").vencimiento("2026-10-01").importe(new BigDecimal("50"))
                        .initPoint("https://mp").build()))
                .build());
        when(deudaUseCase.deudaByPersonaExtended(numero, 8)).thenReturn(PersonaDeuda.builder()
                .cuotas(1).deuda(new BigDecimal("10.00")).deudas(List.of()).vencimientos(List.of()).build());

        assertThat(adapter.getDeuda(numero, 1, false)).satisfies(d -> {
            assertThat(d.getCuotas()).isEqualTo(2);
            assertThat(d.getDeuda()).isEqualByComparingTo("100.00");
            assertThat(d.getDeudas()).singleElement().satisfies(c -> {
                assertThat(c.getTipochequeraId()).isEqualTo(400);
                assertThat(c.getChequeraserieId()).isEqualTo(1567L);
                assertThat(c.getVencimiento1()).isEqualTo(java.time.OffsetDateTime.parse("2026-10-01T00:00:00Z"));
            });
            assertThat(d.getVencimientos()).singleElement()
                    .satisfies(v -> assertThat(v.getInitPoint()).isEqualTo("https://mp"));
        });
        assertThat(adapter.getDeuda(numero, 8, true)).satisfies(d -> {
            assertThat(d.getCuotas()).isEqualTo(1);
            assertThat(d.getDeudas()).isEmpty();
        });
    }

}
