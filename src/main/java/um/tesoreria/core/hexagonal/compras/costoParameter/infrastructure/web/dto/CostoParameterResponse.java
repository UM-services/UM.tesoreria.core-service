package um.tesoreria.core.hexagonal.compras.costoParameter.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;

public record CostoParameterResponse(
        List<ArticuloResponse> articulos,
        List<ComprobanteResponse> comprobantes,
        List<UbicacionResponse> ubicacions,
        List<UbicacionArticuloResponse> ubicacionArticulos) {

    public record CuentaResponse(BigDecimal numeroCuenta, String nombre, Byte integradora, Integer grado,
                                 BigDecimal grado1, BigDecimal grado2, BigDecimal grado3, BigDecimal grado4,
                                 Integer geograficaId, OffsetDateTime fechaBloqueo, Byte visible,
                                 Long cuentaContableId, LocalDateTime created, LocalDateTime updated) {
    }

    public record ArticuloResponse(Long articuloId, String nombre, String descripcion, String unidad,
                                   BigDecimal precio, Byte inventariable, Long stockMinimo,
                                   BigDecimal numeroCuenta, String tipo, Byte directo, Byte habilitado,
                                   CuentaResponse cuenta) {
    }

    public record ComprobanteResponse(Integer comprobanteId, String descripcion, Integer tipoTransaccionId,
                                      Byte ordenPago, Byte aplicaPendiente, Byte cuentaCorriente,
                                      Byte debita, Long diasVigencia, Byte facturacionElectronica,
                                      Integer comprobanteAfipId, Integer puntoVenta,
                                      String letraComprobante) {
    }

    public record UbicacionResponse(Integer ubicacionId, String nombre, Integer dependenciaId,
                                    Integer geograficaId) {
    }

    public record UbicacionArticuloResponse(Long ubicacionArticuloId, Integer ubicacionId, Long articuloId,
                                            BigDecimal numeroCuenta, UbicacionResponse ubicacion,
                                            ArticuloResponse articulo, CuentaResponse cuenta) {
    }
}
