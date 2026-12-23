package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.web.dto;

import java.time.OffsetDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import um.tesoreria.core.util.Jsonifier;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChequeraSerieDto {

    private Long chequeraSerieId;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
    private OffsetDateTime fecha;

    @Builder.Default
    private String observaciones = "";

    @Builder.Default
    private Integer alternativaId = 0;

    private ChequeraSerieFacultadDto facultad;
    private ChequeraSerieTipoChequeraDto tipoChequera;
    private ChequeraSeriePersonaDto persona;
    private ChequeraSerieDomicilioDto mails;
    private ChequeraSerieLectivoDto lectivo;
    private ChequeraSerieArancelTipoDto arancelTipo;
    private ChequeraSerieGeograficaDto geografica;
    private List<ChequeraSerieCuotaDto> chequeraCuotas;

    public String jsonify() {
        return Jsonifier.builder(this).build();
    }
}
