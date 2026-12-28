package um.tesoreria.core.hexagonal.consultas.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChequeraSerieReporteConsulta {
    private Long chequeraId;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private BigDecimal personaId;
    private Integer documentoId;
    private Integer lectivoId;
    private Integer cursoId;
    private Integer geograficaId;
    private Integer cuotasPagadas;
    private Byte algoPagado;
    private Byte asentado;
    private OffsetDateTime fecha;

    public String getPersonaKey() {
        return personaId == null ? "" : personaId + "." + documentoId;
    }
}
