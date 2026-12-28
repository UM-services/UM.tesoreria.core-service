package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.repository;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.entity.ChequeraCuotaEntity;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity.ChequeraSerieEntity;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.repository.JpaChequeraSerieRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(JpaChequeraCuotaRepositoryQueryTest.TestAuditingConfig.class)
class JpaChequeraCuotaRepositoryQueryTest {

    @EnableJpaAuditing
    static class TestAuditingConfig {}

    @Autowired
    private EntityManager entityManager;
    @Autowired
    private JpaChequeraCuotaRepository repository;
    @Autowired
    private JpaChequeraSerieRepository serieRepository;

    @Test
    void cargaLasCuotasSinFetchCruzado() {
        var serie = serieRepository.saveAndFlush(ChequeraSerieEntity.builder()
                .facultadId(14)
                .tipoChequeraId(38)
                .chequeraSerieId(5L)
                .personaId(BigDecimal.valueOf(111))
                .documentoId(111)
                .lectivoId(1)
                .geograficaId(1)
                .alternativaId(1)
                .build());
        repository.saveAndFlush(ChequeraCuotaEntity.builder()
                .chequeraId(serie.getChequeraId())
                .facultadId(14)
                .tipoChequeraId(38)
                .chequeraSerieId(5L)
                .productoId(6)
                .alternativaId(1)
                .cuotaId(1)
                .mes(2)
                .anho(2026)
                .vencimiento1(OffsetDateTime.parse("2026-03-01T10:00:00-03:00"))
                .importe1(BigDecimal.valueOf(100))
                .pagado((byte) 0)
                .baja((byte) 0)
                .manual((byte) 0)
                .build());

        entityManager.clear();
        var cuotas = repository.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaId(
                14, 38, 5L, 1, Sort.by("vencimiento1").ascending());

        assertThat(cuotas).singleElement().satisfies(cuota -> {
            assertThat(cuota.getChequeraCuotaId()).isNotNull();
            assertThat(cuota.getFacultadId()).isEqualTo(14);
            assertThat(cuota.getTipoChequeraId()).isEqualTo(38);
            assertThat(cuota.getChequeraSerieId()).isEqualTo(5L);
        });
    }

    @Test
    void buscaConImporteYSinFetchCruzado() {
        var serie = serieRepository.saveAndFlush(ChequeraSerieEntity.builder()
                .facultadId(14)
                .tipoChequeraId(38)
                .chequeraSerieId(6L)
                .personaId(BigDecimal.valueOf(112))
                .documentoId(112)
                .lectivoId(1)
                .geograficaId(1)
                .alternativaId(1)
                .build());
        repository.saveAndFlush(ChequeraCuotaEntity.builder()
                .chequeraId(serie.getChequeraId())
                .facultadId(14)
                .tipoChequeraId(38)
                .chequeraSerieId(6L)
                .productoId(6)
                .alternativaId(1)
                .cuotaId(1)
                .mes(2)
                .anho(2026)
                .vencimiento1(OffsetDateTime.parse("2026-03-01T10:00:00-03:00"))
                .importe1(BigDecimal.valueOf(100))
                .pagado((byte) 0)
                .baja((byte) 0)
                .manual((byte) 0)
                .build());

        entityManager.clear();
        var cuotas = repository
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdAndBajaAndImporte1GreaterThan(
                        14, 38, 6L, 1, (byte) 0, BigDecimal.ZERO, Sort.by("vencimiento1").ascending());

        assertThat(cuotas).singleElement().satisfies(cuota ->
                assertThat(cuota.getChequeraSerieId()).isEqualTo(6L));
    }
}
