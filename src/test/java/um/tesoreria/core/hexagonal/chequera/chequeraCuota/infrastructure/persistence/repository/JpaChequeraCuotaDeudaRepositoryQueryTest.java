package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaSerieClave;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.entity.ChequeraCuotaEntity;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity.ChequeraSerieEntity;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.repository.JpaChequeraSerieRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(JpaChequeraCuotaDeudaRepositoryQueryTest.TestAuditingConfig.class)
class JpaChequeraCuotaDeudaRepositoryQueryTest {

    @EnableJpaAuditing
    static class TestAuditingConfig {}

    @Autowired
    private JpaChequeraCuotaDeudaRepository repository;
    @Autowired
    private JpaChequeraSerieRepository serieRepository;

    @Test
    void proyectaLaDeudaEscalarYFiltraPorClavesDeSerie() {
        var serie = serieRepository.saveAndFlush(ChequeraSerieEntity.builder()
                .facultadId(14)
                .tipoChequeraId(38)
                .chequeraSerieId(5L)
                .personaId(BigDecimal.valueOf(111))
                .documentoId(111)
                .lectivoId(37)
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
                .arancelTipoId(9)
                .vencimiento1(OffsetDateTime.parse("2026-03-01T10:00:00-03:00"))
                .importe1(BigDecimal.valueOf(100))
                .codigoBarras("123")
                .pagado((byte) 0)
                .baja((byte) 0)
                .manual((byte) 0)
                .build());

        var deuda = repository
                .findAllByFacultadIdAndSeriesAndMesAndAnhoAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
                        14, List.of(new ChequeraCuotaSerieClave(14, 38, 5L)), 2, 2026, (byte) 0, (byte) 0,
                        OffsetDateTime.parse("2026-03-31T23:59:59-03:00"), BigDecimal.ZERO);

        assertThat(deuda).singleElement().satisfies(row -> {
            assertThat(row.getFacultadId()).isEqualTo(14);
            assertThat(row.getTipoChequeraId()).isEqualTo(38);
            assertThat(row.getChequeraSerieId()).isEqualTo(5L);
            assertThat(row.getChequeraId()).isEqualTo(serie.getChequeraId());
            assertThat(row.getArancelTipoId()).isEqualTo(9L);
            assertThat(row.getImporte1()).isEqualByComparingTo("100");
            assertThat(row.getCodigoBarras()).isEqualTo("123");
        });
    }

    @Test
    void paginaElRangoDeVencimientos() {
        repository.saveAndFlush(ChequeraCuotaEntity.builder()
                .chequeraId(900L)
                .facultadId(20)
                .tipoChequeraId(2)
                .chequeraSerieId(777L)
                .productoId(9901)
                .alternativaId(1)
                .cuotaId(1)
                .mes(3)
                .anho(2026)
                .vencimiento1(OffsetDateTime.parse("2026-03-15T03:00:00Z"))
                .importe1(new BigDecimal("100.00"))
                .pagado((byte) 0)
                .baja((byte) 0)
                .manual((byte) 0)
                .build());

        var deuda = repository.findAllByVencimiento1Between(
                OffsetDateTime.parse("2026-03-01T00:00:00Z"),
                OffsetDateTime.parse("2026-03-31T23:59:59Z"),
                PageRequest.of(0, 10));

        assertThat(deuda).singleElement().satisfies(row -> {
            assertThat(row.getChequeraCuotaId()).isNotNull();
            assertThat(row.getFacultadId()).isEqualTo(20);
            assertThat(row.getChequeraSerie()).isNull();
        });
    }
}
