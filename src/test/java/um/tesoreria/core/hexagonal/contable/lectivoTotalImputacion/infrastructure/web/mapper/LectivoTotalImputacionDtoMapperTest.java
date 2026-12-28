package um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.infrastructure.web.mapper;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.domain.model.CuentaImputacion;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.domain.model.FacultadImputacion;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.domain.model.LectivoImputacion;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.domain.model.LectivoTotalImputacion;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.domain.model.ProductoImputacion;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.domain.model.TipoChequeraImputacion;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.infrastructure.web.dto.LectivoTotalImputacionRequest;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.infrastructure.web.dto.LectivoTotalImputacionResponse;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class LectivoTotalImputacionDtoMapperTest {

    private final LectivoTotalImputacionDtoMapper mapper = new LectivoTotalImputacionDtoMapper();

    @Test
    void toDomain_whenRequestIsNull_returnsNull() {
        assertThat(mapper.toDomain(null)).isNull();
    }

    @Test
    void toDomain_mapsAllFields() {
        var request = new LectivoTotalImputacionRequest();
        request.setLectivoTotalImputacionId(1L);
        request.setFacultadId(100);
        request.setLectivoId(200);
        request.setTipoChequeraId(300);
        request.setProductoId(400);
        request.setNumeroCuenta(new BigDecimal("123.45"));

        var domain = mapper.toDomain(request);

        assertThat(domain.getLectivoTotalImputacionId()).isEqualTo(1L);
        assertThat(domain.getFacultadId()).isEqualTo(100);
        assertThat(domain.getLectivoId()).isEqualTo(200);
        assertThat(domain.getTipoChequeraId()).isEqualTo(300);
        assertThat(domain.getProductoId()).isEqualTo(400);
        assertThat(domain.getNumeroCuenta()).isEqualByComparingTo(new BigDecimal("123.45"));
    }

    @Test
    void toResponse_whenDomainIsNull_returnsNull() {
        assertThat(mapper.toResponse(null)).isNull();
    }

    @Test
    void toResponse_mapsAllFields() {
        var domain = LectivoTotalImputacion.builder()
                .lectivoTotalImputacionId(1L)
                .facultadId(100)
                .lectivoId(200)
                .tipoChequeraId(300)
                .productoId(400)
                .numeroCuenta(new BigDecimal("123.45"))
                .build();

        var response = mapper.toResponse(domain);

        assertThat(response.getLectivoTotalImputacionId()).isEqualTo(1L);
        assertThat(response.getFacultadId()).isEqualTo(100);
        assertThat(response.getLectivoId()).isEqualTo(200);
        assertThat(response.getTipoChequeraId()).isEqualTo(300);
        assertThat(response.getProductoId()).isEqualTo(400);
        assertThat(response.getNumeroCuenta()).isEqualByComparingTo(new BigDecimal("123.45"));
    }


    @Test
    void toResponse_conservaLasReferenciasAnidadas() {
        var facultad = FacultadImputacion.builder().facultadId(2).nombre("Facultad").build();
        var lectivo = LectivoImputacion.builder().lectivoId(32).nombre("Lectivo").build();
        var tipoChequera = TipoChequeraImputacion.builder().tipoChequeraId(608).nombre("Tipo").build();
        var producto = ProductoImputacion.builder().productoId(2).nombre("Matrícula").build();
        var cuenta = CuentaImputacion.builder().numeroCuenta(new BigDecimal("30101030002")).nombre("Cuenta").build();
        var domain = LectivoTotalImputacion.builder()
                .lectivoTotalImputacionId(1L)
                .facultadId(2).lectivoId(32).tipoChequeraId(608).productoId(2)
                .numeroCuenta(new BigDecimal("30101030002"))
                .facultad(facultad).lectivo(lectivo).tipoChequera(tipoChequera)
                .producto(producto).cuenta(cuenta)
                .build();

        var response = mapper.toResponse(domain);

        assertThat(response.getFacultad()).isSameAs(facultad);
        assertThat(response.getLectivo()).isSameAs(lectivo);
        assertThat(response.getTipoChequera()).isSameAs(tipoChequera);
        assertThat(response.getProducto()).isSameAs(producto);
        assertThat(response.getCuenta()).isSameAs(cuenta);
    }
}
