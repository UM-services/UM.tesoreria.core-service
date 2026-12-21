package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.mapper;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaDeuda;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.entity.ChequeraCuotaEntity;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class ChequeraCuotaDeudaMapperTest {

    private final ChequeraCuotaDeudaMapper mapper = new ChequeraCuotaDeudaMapper();

    @Test
    void mapsScalarFieldsAndDefaults() {
        ChequeraCuotaEntity entity = ChequeraCuotaEntity.builder()
                .chequeraCuotaId(1L)
                .chequeraId(2L)
                .facultadId(3)
                .tipoChequeraId(4)
                .chequeraSerieId(5L)
                .productoId(6)
                .alternativaId(7)
                .cuotaId(8)
                .arancelTipoId(9)
                .vencimiento1(OffsetDateTime.parse("2026-01-10T10:00:00-03:00"))
                .importe1(new BigDecimal("100.00"))
                .codigoBarras("123")
                .build();

        ChequeraCuotaDeuda result = mapper.toDomain(entity);

        assertThat(result.getChequeraCuotaId()).isEqualTo(1L);
        assertThat(result.getChequeraId()).isEqualTo(2L);
        assertThat(result.getArancelTipoId()).isEqualTo(9L);
        assertThat(result.getImporte1()).isEqualByComparingTo("100.00");
        assertThat(result.getCodigoBarras()).isEqualTo("123");
        assertThat(result.getMes()).isZero();
        assertThat(result.getAnho()).isZero();
        assertThat(result.getPagado()).isZero();
    }

    @Test
    void mapsNullEntityAsNull() {
        assertThat(mapper.toDomain(null)).isNull();
    }
}
