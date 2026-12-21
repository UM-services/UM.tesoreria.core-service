package um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClickPagosLinea {

    private String tipoRegistro = "";

    // Header
    private int codigoBoton = 0;
    private OffsetDateTime fechaProceso;
    private OffsetDateTime fechaEnvio;
    private int numeroLote = 0;

    // Trailer
    private int cantidadRegistros = 0;
    private BigDecimal importe = BigDecimal.ZERO;
    private int cantidadTransacciones = 0;

    // Datos
    private String r = "R";
    private int codigoTerminal = 0;
    private String adicional1 = "";
    private int codigoSucursal = 0;
    private long relleno1 = 0;
    private long transaccion = 0;
    private String codigoOperacion = "";
    private int tipoTransaccion = 0;
    private int relleno2 = 0;
    private int codigoEnte = 0;
    private String adicional2 = "";
    private BigDecimal adicional3 = BigDecimal.ZERO;
    private BigDecimal adicional4 = BigDecimal.ZERO;
    private int moneda = 0;
    private int adicional5 = 0;
    private int relleno3 = 0;
    private String relleno4 = "";
    private int relleno5 = 0;
    private long comercioId = 0;
    private LocalTime horaTransaccion;
    private int relleno6 = 0;
    private int relleno7 = 0;
    private int relleno8 = 0;
    private OffsetDateTime fechaLiquidacion;
    private long adicional6 = 0;
    private int relleno9 = 0;
    private String codigoBarra = "";
    private OffsetDateTime fechaPago;
    private String modoPago = "";
    private long adicional7 = 0;
    private BigDecimal transaccionProcesadorPagoId = BigDecimal.ZERO;
    private int formaPago = 0;
    private int adicional8 = 0;
    private String adicional9 = "";
    private String adicional10 = "";
    private long adicional11 = 0;
    private String transaccionEnteId = "";
    private String clave1 = "";
    private String clave2 = "";
    private int facultadId = 0;
    private int tipoChequeraId = 0;
    private long chequeraSerieId = 0;
    private int alternativaId = 0;
    private int productoId = 0;
    private int cuotaId = 0;
    private String clave3 = "";
    private String descripcion = "";
    private Long chequeraCuotaId;
    private Boolean processed = false;

}
