package um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.infrastructure.persistence.mapper;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.domain.model.LectivoTotalImputacion;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.infrastructure.persistence.entity.LectivoTotalImputacionEntity;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class LectivoTotalImputacionMapperTest {

    private final LectivoTotalImputacionMapper mapper = new LectivoTotalImputacionMapper();

    @Test
    void toDomain_whenEntityIsNull_returnsNull() {
        assertThat(mapper.toDomain(null)).isNull();
    }

    @Test
    void toDomain_mapsScalarFields() {
        var entity = LectivoTotalImputacionEntity.builder()
                .lectivoTotalImputacionId(1L)
                .facultadId(100)
                .lectivoId(200)
                .tipoChequeraId(300)
                .productoId(400)
                .numeroCuenta(new BigDecimal("123.45"))
                .build();

        var domain = mapper.toDomain(entity);

        assertThat(domain.getLectivoTotalImputacionId()).isEqualTo(1L);
        assertThat(domain.getFacultadId()).isEqualTo(100);
        assertThat(domain.getLectivoId()).isEqualTo(200);
        assertThat(domain.getTipoChequeraId()).isEqualTo(300);
        assertThat(domain.getProductoId()).isEqualTo(400);
        assertThat(domain.getNumeroCuenta()).isEqualByComparingTo(new BigDecimal("123.45"));
        assertThat(domain.getFacultad()).isNull();
        assertThat(domain.getLectivo()).isNull();
        assertThat(domain.getTipoChequera()).isNull();
        assertThat(domain.getProducto()).isNull();
        assertThat(domain.getCuenta()).isNull();
    }

    @Test
    void toEntity_whenDomainIsNull_returnsNull() {
        assertThat(mapper.toEntity(null)).isNull();
    }

    @Test
    void toEntity_mapsAllFields() {
        var domain = LectivoTotalImputacion.builder()
                .lectivoTotalImputacionId(1L)
                .facultadId(100)
                .lectivoId(200)
                .tipoChequeraId(300)
                .productoId(400)
                .numeroCuenta(new BigDecimal("123.45"))
                .build();

        var entity = mapper.toEntity(domain);

        assertThat(entity.getLectivoTotalImputacionId()).isEqualTo(1L);
        assertThat(entity.getFacultadId()).isEqualTo(100);
        assertThat(entity.getLectivoId()).isEqualTo(200);
        assertThat(entity.getTipoChequeraId()).isEqualTo(300);
        assertThat(entity.getProductoId()).isEqualTo(400);
        assertThat(entity.getNumeroCuenta()).isEqualByComparingTo(new BigDecimal("123.45"));
    }
}
