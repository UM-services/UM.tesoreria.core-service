package um.tesoreria.core.hexagonal.chequera.chequera.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LegajoData {

    private Integer facultadId;
    private Integer planId;
    private Integer carreraId;

}
