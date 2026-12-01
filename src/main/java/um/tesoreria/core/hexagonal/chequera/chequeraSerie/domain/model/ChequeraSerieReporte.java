package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Chequera plana para los reportes de grado por carrera/curso y bajas.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChequeraSerieReporte {

    private Long chequeraId;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private BigDecimal personaId;
    private Integer documentoId;
    private Integer lectivoId;
    private Integer cursoId;
    private Integer geograficaId;
    private Integer alternativaId;
    private Integer cuotasPagadas;
    private Byte algoPagado;
    private Byte asentado;
    private OffsetDateTime fecha;

    public String getPersonaKey() {
        return personaId == null ? "" : personaId + "." + documentoId;
    }

}
