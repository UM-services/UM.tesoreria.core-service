package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.Contrato;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.entity.ContratoEntity;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.mapper.ContratoEnricher;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.mapper.ContratoMapper;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.repository.JpaContratoRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JpaContratoRepositoryAdapterTest {

    @Mock
    private JpaContratoRepository jpaContratoRepository;
    @Mock
    private ContratoMapper contratoMapper;
    @Mock
    private ContratoEnricher contratoEnricher;

    @InjectMocks
    private JpaContratoRepositoryAdapter adapter;

    private Contrato contrato(Long id) {
        return Contrato.builder().contratoId(id).facultadId(4).geograficaId(2)
                .personaId(new BigDecimal("38209918")).documentoId(1).build();
    }

    private ContratoEntity entity(Long id) {
        return ContratoEntity.builder().contratoId(id).facultadId(4).geograficaId(2)
                .personaId(new BigDecimal("38209918")).documentoId(1).build();
    }

    @Test
    void findByIdEnriqueceLaEntidadLeida() {
        ContratoEntity entity = entity(1L);
        Contrato base = contrato(1L);
        Contrato enriquecido = contrato(1L);
        when(jpaContratoRepository.findByContratoId(1L)).thenReturn(Optional.of(entity));
        when(contratoMapper.toDomainModel(entity)).thenReturn(base);
        when(contratoEnricher.enrich(base)).thenReturn(enriquecido);

        assertThat(adapter.findById(1L)).contains(enriquecido);
        verify(contratoEnricher).enrich(base);
    }

    @Test
    void lecturasEnLoteEnriquecenLosContratos() {
        OffsetDateTime referencia = OffsetDateTime.parse("2026-12-01T00:00:00Z");
        ContratoEntity entity = entity(1L);
        Contrato base = contrato(1L);
        when(jpaContratoRepository.findAllByFacultadIdAndGeograficaId(4, 2)).thenReturn(List.of(entity));
        when(jpaContratoRepository.findAllByAjusteAndHastaGreaterThanEqual((byte) 1, referencia))
                .thenReturn(List.of(entity));
        when(jpaContratoRepository.findAllByHastaGreaterThanEqual(referencia)).thenReturn(List.of(entity));
        when(jpaContratoRepository.findAllByPersonaIdAndDocumentoIdOrderByDesdeDesc(new BigDecimal("38209918"), 1))
                .thenReturn(List.of(entity));
        when(contratoMapper.toDomainModel(entity)).thenReturn(base);
        when(contratoEnricher.enrich(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

        assertThat(adapter.findAllByFacultad(4, 2)).containsExactly(base);
        assertThat(adapter.findAllAjustable(referencia)).containsExactly(base);
        assertThat(adapter.findAllVigente(referencia)).containsExactly(base);
        assertThat(adapter.findAllByPersona(new BigDecimal("38209918"), 1)).containsExactly(base);
        verify(contratoMapper, org.mockito.Mockito.times(4)).toDomainModel(entity);
        verify(contratoEnricher, org.mockito.Mockito.times(4)).enrich(anyList());
    }

    @Test
    void updateHaceMergeParcialYConservaLosCamposNoInformados() {
        ContratoEntity existingEntity = ContratoEntity.builder().contratoId(1L).facultadId(4).geograficaId(2)
                .personaId(new BigDecimal("38209918")).documentoId(1).cargo("Cargo viejo")
                .canonMensual(new BigDecimal("1000")).ajuste((byte) 1).build();
        Contrato actual = Contrato.builder().contratoId(1L).facultadId(4).geograficaId(2)
                .personaId(new BigDecimal("38209918")).documentoId(1).cargo("Cargo viejo")
                .canonMensual(new BigDecimal("1000")).ajuste((byte) 1).build();
        Contrato cambio = Contrato.builder().canonMensual(new BigDecimal("1200")).build();
        ContratoEntity mergedEntity = entity(1L);
        Contrato resultado = contrato(1L);
        when(jpaContratoRepository.findByContratoId(1L)).thenReturn(Optional.of(existingEntity));
        when(contratoMapper.toDomainModel(existingEntity)).thenReturn(actual);
        when(contratoMapper.toEntity(any())).thenReturn(mergedEntity);
        when(jpaContratoRepository.save(mergedEntity)).thenReturn(mergedEntity);
        when(contratoMapper.toDomainModel(mergedEntity)).thenReturn(resultado);

        assertThat(adapter.update(1L, cambio)).contains(resultado);

        ArgumentCaptor<Contrato> merged = ArgumentCaptor.forClass(Contrato.class);
        verify(contratoMapper).toEntity(merged.capture());
        assertThat(merged.getValue().getCargo()).isEqualTo("Cargo viejo");
        assertThat(merged.getValue().getCanonMensual()).isEqualByComparingTo("1200");
        assertThat(merged.getValue().getAjuste()).isEqualTo((byte) 1);
        assertThat(mergedEntity.getContratoId()).isEqualTo(1L);
        verify(contratoEnricher, never()).enrich(any(Contrato.class));
    }

    @Test
    void createSaveAllYDeleteDeleganEnElRepositorioJpa() {
        Contrato base = contrato(null);
        ContratoEntity entity = entity(null);
        ContratoEntity saved = entity(5L);
        Contrato savedDomain = contrato(5L);
        when(contratoMapper.toEntity(base)).thenReturn(entity);
        when(jpaContratoRepository.save(entity)).thenReturn(saved);
        when(contratoMapper.toDomainModel(saved)).thenReturn(savedDomain);
        assertThat(adapter.create(base)).isSameAs(savedDomain);

        when(jpaContratoRepository.saveAll(List.of(entity))).thenReturn(List.of(saved));
        assertThat(adapter.saveAll(List.of(base))).containsExactly(savedDomain);

        when(jpaContratoRepository.existsByContratoId(5L)).thenReturn(true);
        assertThat(adapter.deleteById(5L)).isTrue();
        verify(jpaContratoRepository).deleteByContratoId(5L);
        when(jpaContratoRepository.existsByContratoId(6L)).thenReturn(false);
        assertThat(adapter.deleteById(6L)).isFalse();
    }
}
