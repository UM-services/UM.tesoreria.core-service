package um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model;

import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChequeraCuotaDeuda {

    private Long chequeraCuotaId;
    private Long chequeraId;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private Integer productoId;
    private Integer alternativaId;
    private Integer cuotaId;
    @Builder.Default
    private int mes = 0;
    @Builder.Default
    private int anho = 0;
    private Long arancelTipoId;
    private OffsetDateTime vencimiento1;
    @Builder.Default
    private BigDecimal importe1 = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal importe1Original = BigDecimal.ZERO;
    private OffsetDateTime vencimiento2;
    @Builder.Default
    private BigDecimal importe2 = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal importe2Original = BigDecimal.ZERO;
    private OffsetDateTime vencimiento3;
    @Builder.Default
    private BigDecimal importe3 = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal importe3Original = BigDecimal.ZERO;
    @Builder.Default
    private String codigoBarras = "";
    @Builder.Default
    private String i2Of5 = "";
    @Builder.Default
    private byte pagado = 0;
    @Builder.Default
    private byte baja = 0;
    @Builder.Default
    private byte manual = 0;
    @Builder.Default
    private int tramoId = 0;

    private Serie chequeraSerie;
    private Producto producto;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Serie {
        private Long chequeraId;
        private Integer facultadId;
        private Integer tipoChequeraId;
        private Long chequeraSerieId;
        private BigDecimal personaId;
        private Integer documentoId;
        private Facultad facultad;
        private TipoChequera tipoChequera;
        private Geografica geografica;
        private Lectivo lectivo;
        private Persona persona;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Producto {
        private Integer productoId;
        private String nombre;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Facultad {
        private Integer facultadId;
        private String nombre;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TipoChequera {
        private Integer tipoChequeraId;
        private String nombre;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Geografica {
        private Integer geograficaId;
        private String nombre;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Lectivo {
        private Integer lectivoId;
        private String nombre;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Persona {
        private BigDecimal personaId;
        private Integer documentoId;
        private String apellido;
        private String nombre;
        private String cuit;
        private String sexo;
    }

}
