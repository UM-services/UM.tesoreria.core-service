package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSeriePage;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSeriePageRequest;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.DeudaCalculada;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraSerieGateway;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraSerieRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChequerasPorUsuarioAsignadasServiceTest {

    @Mock
    private ChequeraSerieGateway gateway;
    @Mock
    private ChequeraSerieRepository chequeraRepository;
    @InjectMocks
    private ChequerasPorUsuarioAsignadasService service;

    @Test
    void withoutAssignedFacultiesReturnsEmptyWithoutReadingChequeras() {
        when(gateway.findFacultadIdsByUserId(7L)).thenReturn(List.of());

        var result = service.findAll(7L, 2026, null, null, 0, 20);

        assertThat(result.getContent()).isEmpty();
        assertThat(result.getTotalElements()).isZero();
        verify(chequeraRepository, never())
                .findAllByLectivoIdAndFacultadIdInAndGeograficaIdInAndTipoChequeraIdIn(
                        any(), any(), any(), any(), any(ChequeraSeriePageRequest.class));
    }

    @Test
    void withoutAssignedSedesReturnsEmptyWithoutReadingChequeras() {
        when(gateway.findFacultadIdsByUserId(7L)).thenReturn(List.of(2));
        when(gateway.findGeograficaIdsByUserId(7L)).thenReturn(List.of());

        var result = service.findAll(7L, 2026, null, null, 0, 20);

        assertThat(result.getContent()).isEmpty();
        verify(chequeraRepository, never())
                .findAllByLectivoIdAndFacultadIdInAndGeograficaIdInAndTipoChequeraIdIn(
                        any(), any(), any(), any(), any(ChequeraSeriePageRequest.class));
    }

    @Test
    void withoutAssignedClasesReturnsEmptyWithoutReadingChequeras() {
        when(gateway.findFacultadIdsByUserId(7L)).thenReturn(List.of(2));
        when(gateway.findGeograficaIdsByUserId(7L)).thenReturn(List.of(1));
        when(gateway.findClaseChequeraIdsByUserId(7L)).thenReturn(List.of());

        var result = service.findAll(7L, 2026, null, null, 0, 20);

        assertThat(result.getContent()).isEmpty();
        verify(chequeraRepository, never())
                .findAllByLectivoIdAndFacultadIdInAndGeograficaIdInAndTipoChequeraIdIn(
                        any(), any(), any(), any(), any(ChequeraSeriePageRequest.class));
    }

    @Test
    void assignedClasesWithoutTypesReturnEmpty() {
        when(gateway.findFacultadIdsByUserId(7L)).thenReturn(List.of(2));
        when(gateway.findGeograficaIdsByUserId(7L)).thenReturn(List.of(1));
        when(gateway.findClaseChequeraIdsByUserId(7L)).thenReturn(List.of(9));
        when(gateway.findTipoChequeraIdsByClaseChequeraIds(List.of(9))).thenReturn(List.of());

        var result = service.findAll(7L, 2026, null, null, 0, 20);

        assertThat(result.getContent()).isEmpty();
        verify(chequeraRepository, never())
                .findAllByLectivoIdAndFacultadIdInAndGeograficaIdInAndTipoChequeraIdIn(
                        any(), any(), any(), any(), any(ChequeraSeriePageRequest.class));
    }

    @Test
    void readsOnlyTheIntersectionOfFacultiesSedesAndClassTypesAndCalculatesDebt() {
        var chequera = ChequeraSerie.builder().chequeraId(10L).facultadId(2).geograficaId(1).build();
        var debt = new DeudaCalculada(new BigDecimal("120.50"), 2);
        when(gateway.findFacultadIdsByUserId(7L)).thenReturn(List.of(2, 2, 3));
        when(gateway.findGeograficaIdsByUserId(7L)).thenReturn(List.of(1));
        when(gateway.findClaseChequeraIdsByUserId(7L)).thenReturn(List.of(5, 5, 6));
        when(gateway.findTipoChequeraIdsByClaseChequeraIds(List.of(5, 6))).thenReturn(List.of(21, 21, 22));
        when(chequeraRepository.findAllByLectivoIdAndFacultadIdInAndGeograficaIdInAndTipoChequeraIdIn(
                eq(2026), eq(List.of(2, 3)), eq(List.of(1)), eq(List.of(21, 22)),
                any(ChequeraSeriePageRequest.class)))
                .thenReturn(new ChequeraSeriePage(List.of(chequera), 1, 0, 20, null));
        when(gateway.calcularDeuda(chequera)).thenReturn(debt);

        var result = service.findAll(7L, 2026, null, null, 0, 20);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().getFirst().getImporteDeuda()).isEqualByComparingTo("120.50");
        assertThat(result.getContent().getFirst().getCuotasDeuda()).isEqualTo(2);
        assertThat(result.getPageable().getSort().getOrderFor("chequeraId").getDirection().name()).isEqualTo("DESC");
    }

    @Test
    void studentFilterUsesBothPersonaAndDocumentoWithinAllAssignedDimensions() {
        var personaId = new BigDecimal("12345678");
        when(gateway.findFacultadIdsByUserId(7L)).thenReturn(List.of(2));
        when(gateway.findGeograficaIdsByUserId(7L)).thenReturn(List.of(1));
        when(gateway.findClaseChequeraIdsByUserId(7L)).thenReturn(List.of(5));
        when(gateway.findTipoChequeraIdsByClaseChequeraIds(List.of(5))).thenReturn(List.of(21));
        when(chequeraRepository.findAllByLectivoIdAndFacultadIdInAndGeograficaIdInAndTipoChequeraIdInAndPersonaIdAndDocumentoId(
                eq(2026), eq(List.of(2)), eq(List.of(1)), eq(List.of(21)), eq(personaId), eq(4),
                any(ChequeraSeriePageRequest.class)))
                .thenReturn(new ChequeraSeriePage(List.of(), 0, 0, 20, null));

        var result = service.findAll(7L, 2026, personaId, 4, 0, 20);

        assertThat(result.getContent()).isEmpty();
        verify(chequeraRepository).findAllByLectivoIdAndFacultadIdInAndGeograficaIdInAndTipoChequeraIdInAndPersonaIdAndDocumentoId(
                eq(2026), eq(List.of(2)), eq(List.of(1)), eq(List.of(21)), eq(personaId), eq(4),
                any(ChequeraSeriePageRequest.class));
    }

    @Test
    void rejectsPartialStudentIdentityAndOversizedPage() {
        assertThatThrownBy(() -> service.findAll(7L, 2026, BigDecimal.ONE, null, 0, 20))
                .isInstanceOf(ChequerasPorUsuarioAsignadasService.InvalidQueryException.class);
        assertThatThrownBy(() -> service.findAll(7L, 2026, null, null, 0, 101))
                .isInstanceOf(ChequerasPorUsuarioAsignadasService.InvalidQueryException.class);
        verify(gateway, never()).findFacultadIdsByUserId(any());
    }
}
