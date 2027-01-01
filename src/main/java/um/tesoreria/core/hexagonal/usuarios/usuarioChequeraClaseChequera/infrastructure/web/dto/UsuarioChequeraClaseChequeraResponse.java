package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioChequeraClaseChequeraResponse {
    private Long usuarioChequeraClaseChequeraId;
    private Long userId;
    private Integer claseChequeraId;
    private LocalDateTime created;
    private LocalDateTime updated;
    private ClaseChequeraResumenResponse claseChequera;
}
