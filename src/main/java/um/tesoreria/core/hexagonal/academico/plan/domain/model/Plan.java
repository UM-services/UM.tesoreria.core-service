package um.tesoreria.core.hexagonal.academico.plan.domain.model;

import lombok.*;

import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Plan {
    private Long uniqueId;
    private int facultadId;
    private int planId;

    @Builder.Default
    private String nombre = "";
    private OffsetDateTime fecha;

    @Builder.Default
    private byte publicar = 0;

    public String getPlanKey() {
        return facultadId + "." + planId;
    }
}
