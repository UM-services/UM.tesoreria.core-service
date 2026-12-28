package um.tesoreria.core.hexagonal.compras.costoParameter.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;

public record CostoParameter(
        List<ArticuloItem> articulos,
        List<ComprobanteItem> comprobantes,
        List<UbicacionItem> ubicacions,
        List<UbicacionArticuloItem> ubicacionArticulos) {

    public record CuentaItem(BigDecimal numeroCuenta, String nombre, Byte integradora, Integer grado,
                             BigDecimal grado1, BigDecimal grado2, BigDecimal grado3, BigDecimal grado4,
                             Integer geograficaId, OffsetDateTime fechaBloqueo, Byte visible,
                             Long cuentaContableId, LocalDateTime created, LocalDateTime updated) {
    }

    public record ArticuloItem(Long articuloId, String nombre, String descripcion, String unidad,
                               BigDecimal precio, Byte inventariable, Long stockMinimo, BigDecimal numeroCuenta,
                               String tipo, Byte directo, Byte habilitado, CuentaItem cuenta) {
    }

    public record ComprobanteItem(Integer comprobanteId, String descripcion, Integer tipoTransaccionId,
                                  Byte ordenPago, Byte aplicaPendiente, Byte cuentaCorriente, Byte debita,
                                  Long diasVigencia, Byte facturacionElectronica, Integer comprobanteAfipId,
                                  Integer puntoVenta, String letraComprobante) {
    }

    public record UbicacionItem(Integer ubicacionId, String nombre, Integer dependenciaId,
                                Integer geograficaId) {
    }

    public record UbicacionArticuloItem(Long ubicacionArticuloId, Integer ubicacionId, Long articuloId,
                                        BigDecimal numeroCuenta, UbicacionItem ubicacion,
                                        ArticuloItem articulo, CuentaItem cuenta) {
    }
}
