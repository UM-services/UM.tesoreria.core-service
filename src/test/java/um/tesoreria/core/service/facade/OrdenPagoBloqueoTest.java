package um.tesoreria.core.service.facade;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({OrdenPagoBloqueo.class, OrdenPagoBloqueoTest.TestAuditingConfig.class})
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class OrdenPagoBloqueoTest {

    @EnableJpaAuditing
    static class TestAuditingConfig {
    }

    @Autowired
    private OrdenPagoBloqueo bloqueo;
    @Autowired
    private PlatformTransactionManager transactionManager;
    @Autowired
    private JdbcTemplate jdbc;

    @AfterEach
    void limpiar() {
        jdbc.update("delete from movprov_detallecomprobantes");
        jdbc.update("delete from movprov");
    }

    private void movprov(long id, String cancelado) {
        jdbc.update("insert into movprov (MvP_ID, MvP_Prefijo, MvP_NroComprob, MvP_NetoSinDescuento, MvP_Descuento, MvP_Neto,"
                + " MvP_Importe, MvP_Cancelado, MvP_Concepto, MvP_ConCargo, MvP_SolicFactura, created, updated)"
                + " values (?, 1, ?, 0, 0, 0, 100, ?, 'x', 0, 0, now(), now())", id, id, new BigDecimal(cancelado));
    }

    private void aplicacion(long id, long orden, long factura, String importe) {
        jdbc.update("insert into movprov_detallecomprobantes (OpC_ID, OpC_OrP_ID, OpC_MvP_ID, OpC_Importe, created, updated)"
                + " values (?, ?, ?, ?, now(), now())", id, orden, factura, new BigDecimal(importe));
    }

    private BigDecimal cancelado(long id) {
        return jdbc.queryForObject("select MvP_Cancelado from movprov where MvP_ID = ?", BigDecimal.class, id);
    }

    @Test
    void devuelveLasFacturasAplicadasEnOrdenAscendente() {
        movprov(1, "0");
        movprov(20, "60");
        movprov(10, "60");
        aplicacion(1, 1, 20, "30");
        aplicacion(2, 1, 10, "30");

        List<Long> facturas = new TransactionTemplate(transactionManager).execute(s -> bloqueo.bloquear(1L));

        assertThat(facturas).containsExactly(10L, 20L);
    }

    @Test
    void exigeUnaTransaccionEnCurso() {
        assertThatThrownBy(() -> bloqueo.bloquear(1L)).isInstanceOf(Exception.class);
    }

    @Test
    void dosOrdenesQueCompartenUnaFacturaSeSerializanYNoPierdenLaActualizacion() throws Exception {
        movprov(1, "0");
        movprov(2, "0");
        movprov(10, "100");
        aplicacion(1, 1, 10, "60");
        aplicacion(2, 2, 10, "40");
        TransactionTemplate tx = new TransactionTemplate(transactionManager);
        CountDownLatch primeraBloqueo = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<BigDecimal> primera = pool.submit(() -> tx.execute(s -> {
                bloqueo.bloquear(1L);
                primeraBloqueo.countDown();
                dormir(700);
                BigDecimal nuevo = cancelado(10).subtract(new BigDecimal("60"));
                jdbc.update("update movprov set MvP_Cancelado = ? where MvP_ID = 10", nuevo);
                return nuevo;
            }));
            Future<BigDecimal> segunda = pool.submit(() -> {
                primeraBloqueo.await();
                return tx.execute(s -> {
                    bloqueo.bloquear(2L);
                    BigDecimal visto = cancelado(10);
                    jdbc.update("update movprov set MvP_Cancelado = ? where MvP_ID = 10", visto.subtract(new BigDecimal("40")));
                    return visto;
                });
            });

            assertThat(primera.get(10, TimeUnit.SECONDS)).isEqualByComparingTo("40");
            assertThat(segunda.get(10, TimeUnit.SECONDS)).isEqualByComparingTo("40");
        } finally {
            pool.shutdownNow();
        }
        assertThat(cancelado(10)).isEqualByComparingTo("0");
    }

    @Test
    void unBloqueoQueVenceSalePorLaExcepcionDeSpringYNoPorLaDeJpa() throws Exception {
        movprov(1, "0");
        TransactionTemplate tx = new TransactionTemplate(transactionManager);
        CountDownLatch tomado = new CountDownLatch(1);
        CountDownLatch soltar = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<?> dueno = pool.submit(() -> tx.execute(s -> {
                bloqueo.bloquear(1L);
                tomado.countDown();
                try {
                    soltar.await(10, TimeUnit.SECONDS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                return null;
            }));
            tomado.await();
            Future<?> espera = pool.submit(() -> tx.execute(s -> {
                jdbc.execute("SET LOCK_TIMEOUT 300");
                try {
                    return bloqueo.bloquear(1L);
                } finally {
                    jdbc.execute("SET LOCK_TIMEOUT 2000");
                }
            }));
            assertThatThrownBy(() -> espera.get(10, TimeUnit.SECONDS))
                    .cause()
                    .isInstanceOf(org.springframework.dao.CannotAcquireLockException.class);
            soltar.countDown();
            dueno.get(10, TimeUnit.SECONDS);
        } finally {
            soltar.countDown();
            pool.shutdownNow();
        }
    }

    private static void dormir(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
