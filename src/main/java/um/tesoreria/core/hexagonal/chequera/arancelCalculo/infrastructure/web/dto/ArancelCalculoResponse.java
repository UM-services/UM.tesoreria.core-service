package um.tesoreria.core.hexagonal.chequera.arancelCalculo.infrastructure.web.dto;

import lombok.*;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArancelCalculoResponse {
    private SemestreResponse semestre1;
    private SemestreResponse semestre2;
    private Map<String, String> destinoCuotas;
    private List<String> advertencias;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SemestreResponse {
        private Integer curso;
        private Integer cantidad;
        private Integer cursa;
        private Integer limite;
        private String tipo;
    }
}
