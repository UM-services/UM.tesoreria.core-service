package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioChequeraFacultadResponse {
    private Long usuarioChequeraFacultadId;
    private Long userId;
    private Integer facultadId;
    private LocalDateTime created;
    private LocalDateTime updated;
    private UsuarioResumenResponse usuario;
    private FacultadResumenResponse facultad;
}
