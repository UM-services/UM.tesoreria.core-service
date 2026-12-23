package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioResumen {
    private Long userId;
    private String login;
    private String nombre;
    private Integer dependenciaId;
    private Integer geograficaId;
    private Byte imprimeChequera;
    private Byte numeroOpManual;
    private Byte habilitaOpEliminacion;
    private Byte eliminaChequera;
    private Byte modificaChequera;
    private OffsetDateTime lastLog;
    private String googleMail;
    private Byte activo;
    private Byte administrador;
    private Byte usuarioExterno;
    private Byte debeCambiarClave;
}
