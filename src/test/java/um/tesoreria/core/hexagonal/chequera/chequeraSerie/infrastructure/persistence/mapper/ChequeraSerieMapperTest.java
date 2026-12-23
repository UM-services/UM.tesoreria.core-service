package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.mapper;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity.ChequeraSerieEntity;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ChequeraSerieMapperTest {

    private final ChequeraSerieMapper mapper = new ChequeraSerieMapper();

    @Test
    void toEstadoUsuarioDomainPropagaHpumMarcado() {
        var entity = entity().hpum((byte) 1).build();

        var domain = mapper.toEstadoUsuarioDomain(entity);

        assertThat(domain.getHpum()).isEqualTo((byte) 1);
    }

    @Test
    void toEstadoUsuarioDomainPropagaHpumSinMarca() {
        var entity = entity().hpum((byte) 0).build();

        var domain = mapper.toEstadoUsuarioDomain(entity);

        assertThat(domain.getHpum()).isEqualTo((byte) 0);
    }

    @Test
    void toEstadoUsuarioDomainUsaCeroCuandoHpumEsNulo() {
        var entity = entity().hpum(null).build();

        var domain = mapper.toEstadoUsuarioDomain(entity);

        assertThat(domain.getHpum()).isEqualTo((byte) 0);
    }

    @Test
    void toEstadoUsuarioDomainNullDevuelveNull() {
        assertThat(mapper.toEstadoUsuarioDomain(null)).isNull();
    }

    private ChequeraSerieEntity.ChequeraSerieEntityBuilder entity() {
        return ChequeraSerieEntity.builder()
                .chequeraId(331642L)
                .facultadId(15)
                .tipoChequeraId(400)
                .chequeraSerieId(1668L)
                .personaId(new BigDecimal("49083260"))
                .documentoId(1)
                .lectivoId(37)
                .geograficaId(1)
                .alternativaId(1);
    }
}
