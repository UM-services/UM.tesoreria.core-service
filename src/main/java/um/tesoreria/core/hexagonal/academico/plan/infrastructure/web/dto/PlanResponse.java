package um.tesoreria.core.hexagonal.academico.plan.infrastructure.web.dto;

import lombok.*;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlanResponse {
    private Long uniqueId;
    private int facultadId;
    private int planId;
    private String nombre;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
    private OffsetDateTime fecha;
    private byte publicar;
}
