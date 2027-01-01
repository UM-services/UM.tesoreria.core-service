package um.tesoreria.core.hexagonal.personas.postal.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Postal {

    private Integer codigopostal;
    @Builder.Default
    private String distrito = "";
    @Builder.Default
    private String localidad = "";
    @Builder.Default
    private String provincia = "";
    private LocalDateTime created;
    private LocalDateTime updated;

}
