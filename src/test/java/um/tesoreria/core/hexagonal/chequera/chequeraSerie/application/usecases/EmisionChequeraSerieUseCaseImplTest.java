package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.CreateChequeraSerieUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.EmisionChequeraSerieUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.UpdateChequeraSerieUseCase;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmisionChequeraSerieUseCaseImplTest {

    @Mock
    private CreateChequeraSerieUseCase createUseCase;
    @Mock
    private UpdateChequeraSerieUseCase updateUseCase;
    @Mock
    private GetChequeraSerieByIdUseCase getByIdUseCase;

    @InjectMocks
    private EmisionChequeraSerieUseCaseImpl useCase;

    @Test
    void creaLaSerieConLosDefaultsNoNulos() {
        when(createUseCase.create(any())).thenAnswer(invocation -> invocation.getArgument(0));

        ChequeraSerie serie = useCase.crear(new EmisionChequeraSerieUseCase.DatosSerie(
                5, 2, 10L, new BigDecimal("49024730"), 1, 38, 3, null, 1, null,
                2, "tester", null, null, null, null, null, null, null, null, null, null, 2,
                (byte) 0, (byte) 0, null));

        assertEquals(5, serie.getFacultadId());
        assertEquals(2, serie.getTipoChequeraId());
        assertEquals(10L, serie.getChequeraSerieId());
        assertEquals(0, serie.getCursoId());
        assertEquals("", serie.getObservaciones());
        assertEquals((byte) 0, serie.getHpum());
        assertEquals(BigDecimal.ZERO, serie.getBecaPorcentaje());
        assertEquals((byte) 0, serie.getAsentado());
        assertEquals(0, serie.getCuotasPagadas());
        assertEquals((byte) 0, serie.getAlgoPagado());
        assertNotNull(serie.getFecha());
        verify(createUseCase).create(any());
    }

    @Test
    void actualizaSoloLosCamposDeEmisionYConservaLosPagos() {
        ChequeraSerie existente = ChequeraSerie.builder()
                .chequeraId(1L).facultadId(5).tipoChequeraId(2).chequeraSerieId(10L)
                .personaId(new BigDecimal("49024730")).documentoId(1).lectivoId(38)
                .asentado((byte) 0).observaciones("original").alternativaId(1)
                .cuotasPagadas(2).algoPagado((byte) 1).retenida((byte) 1)
                .build();
        when(getByIdUseCase.getById(1L)).thenReturn(Optional.of(existente));
        when(updateUseCase.update(any(), eq(1L))).thenAnswer(invocation -> invocation.getArgument(0));

        ChequeraSerie actualizada = useCase.actualizar(1L, new EmisionChequeraSerieUseCase.DatosSerie(
                5, 2, 10L, new BigDecimal("49024730"), 1, 38, 9, 4, 1, null,
                2, "operador", (byte) 5, new BigDecimal("0.30"), "RES-1", null, 77L, 3, (byte) 1,
                null, null, null, 2, (byte) 0, (byte) 0, 0L));

        assertEquals(9, actualizada.getArancelTipoId());
        assertEquals(4, actualizada.getCursoId());
        assertEquals(2, actualizada.getAlternativaId());
        assertEquals("operador", actualizada.getUsuarioId());
        assertEquals((byte) 5, actualizada.getHpum());
        assertEquals(new BigDecimal("0.30"), actualizada.getBecaPorcentaje());
        assertEquals(3, actualizada.getCuotasPagadas());
        assertEquals((byte) 1, actualizada.getAlgoPagado());
        assertEquals((byte) 1, actualizada.getRetenida());
        assertEquals("original", actualizada.getObservaciones());
        verify(updateUseCase).update(existente, 1L);
    }
}
