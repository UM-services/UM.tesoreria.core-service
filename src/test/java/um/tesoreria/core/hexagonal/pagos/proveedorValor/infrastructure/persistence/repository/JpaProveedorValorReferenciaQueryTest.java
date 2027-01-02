package um.tesoreria.core.hexagonal.pagos.proveedorValor.infrastructure.persistence.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.model.ProveedorValorReferencia;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.infrastructure.persistence.entity.ProveedorValorEntity;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {"spring.jpa.show-sql=false", "logging.level.org.hibernate.SQL=OFF"})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(JpaProveedorValorReferenciaQueryTest.TestAuditingConfig.class)
class JpaProveedorValorReferenciaQueryTest {

    @TestConfiguration
    @EnableJpaAuditing
    static class TestAuditingConfig {
    }

    @Autowired
    private JpaProveedorValorRepository repository;

    private void save(Long proveedorMovimientoId, Integer orden, Long valorMovimientoId) {
        repository.saveAndFlush(ProveedorValorEntity.builder()
                .proveedorMovimientoId(proveedorMovimientoId)
                .orden(orden)
                .valorMovimientoId(valorMovimientoId)
                .build());
    }

    @Test
    void traeSoloElVinculoDeLasOrdenesPedidas() {
        save(10L, 1, 100L);
        save(10L, 2, 101L);
        save(11L, 1, 102L);
        save(12L, 1, 103L);

        assertThat(repository.findAllByProveedorMovimientoIdIn(List.of(10L, 11L))).containsExactlyInAnyOrder(
                new ProveedorValorReferencia(10L, 100L),
                new ProveedorValorReferencia(10L, 101L),
                new ProveedorValorReferencia(11L, 102L));
    }
}
