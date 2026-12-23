package um.tesoreria.core.hexagonal.pagos.valorMovimiento.infrastructure.persistence.mapper;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.model.ValorMovimiento;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.infrastructure.persistence.entity.ValorMovimientoEntity;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class ValorMovimientoMapperTest {
    final ValorMovimientoMapper mapper = new ValorMovimientoMapper();

    @Test
    void mapeaIdaYVueltaLosCamposDeAnulacion() {
        ValorMovimiento domain = new ValorMovimiento(5L, 1, OffsetDateTime.parse("2026-06-30T00:00:00Z"), 7L,
                8L, null, new BigDecimal("10"), "Anulado", "Titular", "20-1", 0L,
                null, null, "letras", OffsetDateTime.parse("2026-10-21T00:00:00Z"), 9);

        ValorMovimientoEntity entity = mapper.toEntity(domain);
        assertThat(entity.getFechaContableAnulacion()).isEqualTo(domain.fechaContableAnulacion());
        assertThat(entity.getOrdenContableAnulacion()).isEqualTo(9);

        ValorMovimiento vuelta = mapper.toDomain(entity);
        assertThat(vuelta).isEqualTo(domain);
    }

    @Test
    void constructorDeCompatibilidadMantieneAnulacionEnNull() {
        ValorMovimiento valor = new ValorMovimiento(1L, 2, null, 3L, null, null,
                BigDecimal.ONE, "Emitido", "", "", 0L, null, null, "");
        assertThat(valor.fechaContableAnulacion()).isNull();
        assertThat(valor.ordenContableAnulacion()).isNull();
    }
}
