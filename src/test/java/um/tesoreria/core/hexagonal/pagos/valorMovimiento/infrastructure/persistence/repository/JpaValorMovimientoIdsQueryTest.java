package um.tesoreria.core.hexagonal.pagos.valorMovimiento.infrastructure.persistence.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {"spring.jpa.show-sql=false", "logging.level.org.hibernate.SQL=OFF"})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(JpaValorMovimientoIdsQueryTest.TestAuditingConfig.class)
class JpaValorMovimientoIdsQueryTest {

    @TestConfiguration
    @EnableJpaAuditing
    static class TestAuditingConfig {
    }

    @Autowired
    private JpaValorMovimientoRepository repository;

    @Autowired
    private JdbcTemplate jdbc;

    private Long ultimoId = 0L;

    private Long save(Long numero, String titular) {
        jdbc.update("INSERT INTO valores (val_id, val_numero, val_nombretitular, created) VALUES (?, ?, ?, NOW())",
                ++ultimoId, numero, titular);
        return ultimoId;
    }

    @Test
    void devuelveSoloLosPedidosQueExistenYCumplenNumeroYTitular() {
        Long luz = save(555L, "Luz del Sur SA");
        Long banco = save(555L, "Banco");
        Long otraLuz = save(999L, "Luz del Sur SA");
        save(555L, "Luz no pedida");
        List<Long> pedidos = List.of(luz, banco, otraLuz, 987654321L);

        assertThat(repository.findIds(pedidos, null, null)).containsExactlyInAnyOrder(luz, banco, otraLuz);
        assertThat(repository.findIds(pedidos, 555L, null)).containsExactlyInAnyOrder(luz, banco);
        assertThat(repository.findIds(pedidos, null, "del Sur")).containsExactlyInAnyOrder(luz, otraLuz);
        assertThat(repository.findIds(pedidos, 555L, "del Sur")).containsExactly(luz);
    }

    @Test
    void losComodinesDelTitularSeBuscanLiterales() {
        Long conComodines = save(1L, "100% A_B!");
        Long sinComodines = save(2L, "Banco");
        List<Long> pedidos = List.of(conComodines, sinComodines);

        assertThat(repository.findIds(pedidos, null, "%")).containsExactly(conComodines);
        assertThat(repository.findIds(pedidos, null, "_")).containsExactly(conComodines);
        assertThat(repository.findIds(pedidos, null, "!")).containsExactly(conComodines);
    }
}
