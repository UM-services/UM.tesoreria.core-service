package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Resultado de una cuota dentro de una corrida de P.A. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PoliticaArancelariaResultado {

    private Long chequeraCuotaId;
    private String cuotaKey;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private Integer productoId;
    private Integer alternativaId;
    private Integer cuotaId;
    private Integer mes;
    private Integer anho;
    private Integer documentoId;

    private PoliticaArancelariaTareaEstado estado;
    private PoliticaArancelariaMotivo motivo;

    private BigDecimal importe3Antes;
    private BigDecimal importe3Despues;
    private OffsetDateTime vencimiento3Antes;
    private OffsetDateTime vencimiento3Despues;
    private Byte manualAntes;
    private Byte manualDespues;

    private String referenciaKey;
    private String regla;
    private BigDecimal valorReferencia;
    private String codigoBarras;
}
