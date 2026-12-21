package um.tesoreria.core.hexagonal.dependencias.geografica.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GeograficaLectivo {

    private String unified;
    private Integer geograficaId;

    @Builder.Default
    private String nombre = "";

    @Builder.Default
    private Byte sinchequera = 0;

    private Integer lectivoId;
}
