package um.tesoreria.core.hexagonal.guarani.alumnoGuarani.infrastructure.web.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChequeraContextFromGuaraniInternal {

    private Integer facultadId;
    private Integer geograficaId;
    private Integer tipoChequeraId;

}
