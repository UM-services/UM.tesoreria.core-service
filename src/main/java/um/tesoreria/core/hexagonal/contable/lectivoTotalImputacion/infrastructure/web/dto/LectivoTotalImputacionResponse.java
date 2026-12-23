package um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.domain.model.CuentaImputacion;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.domain.model.FacultadImputacion;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.domain.model.LectivoImputacion;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.domain.model.ProductoImputacion;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.domain.model.TipoChequeraImputacion;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LectivoTotalImputacionResponse {
    private Long lectivoTotalImputacionId;
    private Integer facultadId;
    private Integer lectivoId;
    private Integer tipoChequeraId;
    private Integer productoId;
    private BigDecimal numeroCuenta;

    private FacultadImputacion facultad;
    private LectivoImputacion lectivo;
    private TipoChequeraImputacion tipoChequera;
    private ProductoImputacion producto;
    private CuentaImputacion cuenta;
}
