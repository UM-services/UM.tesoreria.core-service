package um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequera;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraGeografica;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.entity.TipoChequeraEntity;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.mapper.TipoChequeraMapper;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.repository.JpaTipoChequeraRepository;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.repository.JpaTipoChequeraSearchRepository;
import um.tesoreria.core.hexagonal.contable.lectivoTotal.domain.model.LectivoTotal;
import um.tesoreria.core.hexagonal.contable.lectivoTotal.domain.ports.in.LectivoTotalUseCase;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JpaTipoChequeraRepositoryAdapterTest {

    private final JpaTipoChequeraRepository jpa = mock(JpaTipoChequeraRepository.class);
    private final JpaTipoChequeraSearchRepository search = mock(JpaTipoChequeraSearchRepository.class);
    private final LectivoTotalUseCase lectivoTotal = mock(LectivoTotalUseCase.class);
    private final TipoChequeraMapper mapper = mock(TipoChequeraMapper.class);
    private final JpaTipoChequeraRepositoryAdapter adapter =
            new JpaTipoChequeraRepositoryAdapter(jpa, search, lectivoTotal, mapper);

    @Test
    void asignablesUsaLosTiposDeLectivoYOrdenaPorNombre() {
        when(lectivoTotal.findAllByLectivo(5, 37)).thenReturn(List.of(
                LectivoTotal.builder().tipoChequeraId(2).total(BigDecimal.ZERO).build(),
                LectivoTotal.builder().tipoChequeraId(2).total(BigDecimal.ONE).build(),
                LectivoTotal.builder().tipoChequeraId(4).total(BigDecimal.TEN).build()));
        var entity = TipoChequeraEntity.builder().tipoChequeraId(2).nombre("Cuota").build();
        var domain = TipoChequera.builder().tipoChequeraId(2).nombre("Cuota")
                .geografica(TipoChequeraGeografica.builder().geograficaId(1).build()).build();
        when(jpa.findAllByTipoChequeraIdInAndGeograficaIdAndClaseChequeraId(eq(List.of(2, 4)), eq(1), eq(2), any()))
                .thenReturn(List.of(entity));
        when(mapper.toDomainModels(List.of(entity))).thenReturn(List.of(domain));

        List<TipoChequera> result = adapter.findAllAsignable(5, 37, 1, 2);

        assertThat(result).containsExactly(domain);
        assertThat(result.getFirst().getGeografica().getGeograficaId()).isEqualTo(1);
    }

}
