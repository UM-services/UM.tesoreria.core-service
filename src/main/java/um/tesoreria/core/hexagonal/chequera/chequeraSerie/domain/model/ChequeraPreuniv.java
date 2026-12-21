package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.text.MessageFormat;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChequeraPreuniv {
    private Long chequeraId;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private Integer lectivoId;
    private Integer geograficaId;
    private Integer arancelTipoId;
    private BigDecimal personaId;
    private Integer documentoId;
    private String personaKey;
    private String facultadNombre;
    private String geograficaNombre;
    private String tipoChequeraNombre;
    private String lectivoNombre;
    private String arancelTipoDescripcion;
    private String personaApellido;
    private String personaNombre;

    public String getChequera() {
        return MessageFormat.format("{0}/{1}/{2}", this.facultadId, this.tipoChequeraId,
                this.chequeraSerieId);
    }
}
