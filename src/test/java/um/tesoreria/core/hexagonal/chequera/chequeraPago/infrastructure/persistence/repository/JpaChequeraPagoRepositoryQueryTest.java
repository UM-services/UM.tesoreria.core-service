package um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.repository;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.entity.ChequeraCuotaEntity;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.repository.JpaChequeraCuotaRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.entity.ChequeraPagoEntity;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity.ChequeraSerieEntity;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.repository.JpaChequeraSerieRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(JpaChequeraPagoRepositoryQueryTest.TestAuditingConfig.class)
class JpaChequeraPagoRepositoryQueryTest {

    @EnableJpaAuditing
    static class TestAuditingConfig {}

    @Autowired
    private EntityManager entityManager;
    @Autowired
    private JpaChequeraPagoRepository repository;
    @Autowired
    private JpaChequeraSerieRepository serieRepository;
    @Autowired
    private JpaChequeraCuotaRepository cuotaRepository;

    @Test
    void proyectaLaPlanillaSinHidratarEntidades() {
        var cuota = seedPago();
        entityManager.clear();

        var planilla = repository.findPlanilla(14, 38, List.of(5L));

        assertThat(planilla).singleElement().satisfies(fila -> {
            assertThat(fila.getChequeraPagoId()).isNotNull();
            assertThat(fila.getFacultadId()).isEqualTo(14);
            assertThat(fila.getTipoChequeraId()).isEqualTo(38);
            assertThat(fila.getChequeraSerieId()).isEqualTo(5L);
            assertThat(fila.getMes()).isEqualTo(2);
            assertThat(fila.getAnho()).isEqualTo(2026);
            assertThat(fila.getImporte()).isEqualByComparingTo("100");
            assertThat(fila.getFacultadNombre()).isEmpty();
            assertThat(fila.getTipoPagoNombre()).isEmpty();
            assertThat(fila.getEmailPersonal()).isEmpty();
        });
        assertThat(planilla.get(0).getChequeraPagoId()).isNotNull();
        assertThat(cuota.getChequeraCuotaId()).isNotNull();
    }

    @Test
    void filtraPorLasClavesDeSerieResueltas() {
        seedPago();
        entityManager.clear();

        var planilla = repository.findPlanilla(14, 38, List.of(999L));

        assertThat(planilla).isEmpty();
    }

    @Test
    void laConsultaPorClavesDevuelveLosPagosDeLaSerie() {
        seedPago();
        entityManager.clear();

        var pagos = repository
                .findWithGraphByFacultadIdAndTipoChequeraIdAndChequeraSerieIdIn(14, 38, List.of(5L));

        assertThat(pagos).singleElement().satisfies(pago -> {
            assertThat(pago.getChequeraCuotaId()).isNotNull();
            assertThat(pago.getChequeraSerieId()).isEqualTo(5L);
        });
    }

    private ChequeraCuotaEntity seedPago() {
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
        var cuota = cuotaRepository.saveAndFlush(ChequeraCuotaEntity.builder()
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
        repository.saveAndFlush(ChequeraPagoEntity.builder()
                .chequeraCuotaId(cuota.getChequeraCuotaId())
                .facultadId(14)
                .tipoChequeraId(38)
                .chequeraSerieId(5L)
                .productoId(6)
                .alternativaId(1)
                .cuotaId(1)
                .orden(1)
                .mes(2)
                .anho(2026)
                .fecha(OffsetDateTime.parse("2026-03-02T10:00:00-03:00"))
                .importe(BigDecimal.valueOf(100))
                .build());
        return cuota;
    }
}
