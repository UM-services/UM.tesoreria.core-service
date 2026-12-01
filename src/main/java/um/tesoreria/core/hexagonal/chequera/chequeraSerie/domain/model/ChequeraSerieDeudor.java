package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Datos mínimos de una chequera para el listado de deudores. Evita cargar las
 * asociaciones EAGER de {@link ChequeraSerie} en facultades con muchas series.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChequeraSerieDeudor {

    private Long chequeraId;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private BigDecimal personaId;
    private Integer documentoId;
    private Integer lectivoId;
    private Integer geograficaId;
    private Integer alternativaId;

    public String getPersonaKey() {
        return personaId == null ? "" : personaId + "." + documentoId;
    }

}
