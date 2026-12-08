package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaContexto;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaPersonaResultado;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaResultado;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaTareaEstado;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.in.AplicarPoliticaPersonaUseCase;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.ConsistenciaContexto;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.EstadoConsistencia;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.in.VerificarConsistenciaCuotaUseCase;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PoliticaArancelariaPersonaCompletaServiceTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 8);
    private static final BigDecimal PERSONA_ID = new BigDecimal("50478688");
    private static final Integer DOCUMENTO_ID = 1;

    @Mock
    private AplicarPoliticaPersonaUseCase personaUseCase;

    @Mock
    private VerificarConsistenciaCuotaUseCase verificarConsistenciaCuotaUseCase;

    private final PoliticaArancelariaPersonaProperties properties = new PoliticaArancelariaPersonaProperties();

    private PoliticaArancelariaPersonaCompletaService service() {
        return new PoliticaArancelariaPersonaCompletaService(
                personaUseCase, verificarConsistenciaCuotaUseCase, properties);
    }

    @Test
    void verificaSoloCuotasOkDistintas() {
        var resultado = resultado(
                detalle(1L, PoliticaArancelariaTareaEstado.OK),
                detalle(2L, PoliticaArancelariaTareaEstado.OK),
                detalle(2L, PoliticaArancelariaTareaEstado.OK),
                detalle(3L, PoliticaArancelariaTareaEstado.OMITIDA));
        when(personaUseCase.procesar(eq(PERSONA_ID), eq(DOCUMENTO_ID), any())).thenReturn(resultado);
        when(verificarConsistenciaCuotaUseCase.verificar(anyLong(), eq(false)))
                .thenReturn(consistencia(1L, EstadoConsistencia.ACTUALIZADO),
                        consistencia(2L, EstadoConsistencia.CONSISTENTE));

        var completa = service().procesar(PERSONA_ID, DOCUMENTO_ID, contexto(false));

        assertThat(completa.resultado()).isSameAs(resultado);
        assertThat(completa.preferencias()).hasSize(2);
        assertThat(completa.preferenciasOmitidasPorTiempo()).isZero();
        verify(verificarConsistenciaCuotaUseCase).verificar(1L, false);
        verify(verificarConsistenciaCuotaUseCase).verificar(2L, false);
        verify(verificarConsistenciaCuotaUseCase, never()).verificar(3L, false);
    }

    @Test
    void dryRunNoEjecutaPreferencias() {
        var resultado = resultado(detalle(1L, PoliticaArancelariaTareaEstado.OK));
        when(personaUseCase.procesar(eq(PERSONA_ID), eq(DOCUMENTO_ID), any())).thenReturn(resultado);

        var completa = service().procesar(PERSONA_ID, DOCUMENTO_ID, contexto(true));

        assertThat(completa.preferencias()).isEmpty();
        verifyNoInteractions(verificarConsistenciaCuotaUseCase);
    }

    @Test
    void sinCuotasOkNoEjecutaPreferencias() {
        var resultado = resultado(detalle(3L, PoliticaArancelariaTareaEstado.OMITIDA));
        when(personaUseCase.procesar(eq(PERSONA_ID), eq(DOCUMENTO_ID), any())).thenReturn(resultado);

        var completa = service().procesar(PERSONA_ID, DOCUMENTO_ID, contexto(false));

        assertThat(completa.preferencias()).isEmpty();
        verifyNoInteractions(verificarConsistenciaCuotaUseCase);
    }

    @Test
    void unFalloEnUnaCuotaNoAbortaElResto() {
        var resultado = resultado(
                detalle(1L, PoliticaArancelariaTareaEstado.OK),
                detalle(2L, PoliticaArancelariaTareaEstado.OK));
        when(personaUseCase.procesar(eq(PERSONA_ID), eq(DOCUMENTO_ID), any())).thenReturn(resultado);
        when(verificarConsistenciaCuotaUseCase.verificar(1L, false))
                .thenThrow(new IllegalStateException("MP caido"));
        when(verificarConsistenciaCuotaUseCase.verificar(2L, false))
                .thenReturn(consistencia(2L, EstadoConsistencia.ACTUALIZADO));

        var completa = service().procesar(PERSONA_ID, DOCUMENTO_ID, contexto(false));

        assertThat(completa.preferencias()).hasSize(2);
        assertThat(completa.preferencias().get(0).getEstado()).isEqualTo(EstadoConsistencia.ERROR);
        assertThat(completa.preferencias().get(0).getError()).contains("MP caido");
        assertThat(completa.preferencias().get(1).getEstado()).isEqualTo(EstadoConsistencia.ACTUALIZADO);
    }

    @Test
    void alAgotarseElPresupuestoOmiteLasRestantes() {
        properties.setPreferenciasTimeoutMs(1);
        var resultado = resultado(
                detalle(1L, PoliticaArancelariaTareaEstado.OK),
                detalle(2L, PoliticaArancelariaTareaEstado.OK));
        when(personaUseCase.procesar(eq(PERSONA_ID), eq(DOCUMENTO_ID), any())).thenReturn(resultado);
        when(verificarConsistenciaCuotaUseCase.verificar(1L, false)).thenAnswer(invocation -> {
            Thread.sleep(10);
            return consistencia(1L, EstadoConsistencia.ACTUALIZADO);
        });

        var completa = service().procesar(PERSONA_ID, DOCUMENTO_ID, contexto(false));

        assertThat(completa.preferencias()).hasSize(1);
        assertThat(completa.preferenciasOmitidasPorTiempo()).isEqualTo(1);
        verify(verificarConsistenciaCuotaUseCase, never()).verificar(2L, false);
    }

    private PoliticaArancelariaContexto contexto(boolean dryRun) {
        return PoliticaArancelariaContexto.manual(HOY, 37, dryRun);
    }

    private PoliticaArancelariaPersonaResultado resultado(PoliticaArancelariaResultado... detalles) {
        return PoliticaArancelariaPersonaResultado.builder()
                .personaId(PERSONA_ID)
                .documentoId(DOCUMENTO_ID)
                .detalles(new ArrayList<>(List.of(detalles)))
                .build();
    }

    private PoliticaArancelariaResultado detalle(Long chequeraCuotaId, PoliticaArancelariaTareaEstado estado) {
        return PoliticaArancelariaResultado.builder()
                .chequeraCuotaId(chequeraCuotaId)
                .estado(estado)
                .build();
    }

    private ConsistenciaContexto consistencia(Long chequeraCuotaId, EstadoConsistencia estado) {
        return ConsistenciaContexto.builder()
                .chequeraCuotaId(chequeraCuotaId)
                .estado(estado)
                .build();
    }

}
