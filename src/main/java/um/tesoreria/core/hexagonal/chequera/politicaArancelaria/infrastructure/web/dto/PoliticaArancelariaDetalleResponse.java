package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaMotivo;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaTareaEstado;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Detalle de una cuota o de una serie omitida. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PoliticaArancelariaDetalleResponse {

    private Long detalleId;
    private Long tareaId;
    private Long chequeraCuotaId;
    private String cuotaKey;
    private BigDecimal personaId;
    private Integer documentoId;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private Integer productoId;
    private Integer alternativaId;
    private Integer cuotaId;
    private Integer mes;
    private Integer anho;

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
    private OffsetDateTime created;
}
