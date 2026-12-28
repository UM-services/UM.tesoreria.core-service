package um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LectivoTotalImputacion {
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
