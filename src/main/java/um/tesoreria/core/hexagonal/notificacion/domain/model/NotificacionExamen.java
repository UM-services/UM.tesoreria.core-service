package um.tesoreria.core.hexagonal.notificacion.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificacionExamen {

    private Long notificacionexamenId;
    private Integer facultadId;
    private Integer geograficaId;
    private String email;
    private LocalDateTime created;
    private LocalDateTime updated;

}
