package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Fila de detalle (antes/después) de una cuota o de una serie omitida. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PoliticaArancelariaDetalle {

    private Long detalleId;
    private Long jobId;
    private Long tareaId;
    private Long chequeraCuotaId;
    private String cuotaKey;
    private BigDecimal personaId;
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
    private OffsetDateTime created;
}
