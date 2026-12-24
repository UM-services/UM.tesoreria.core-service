package um.tesoreria.core.hexagonal.auth.domain.model;

import java.time.OffsetDateTime;

/** Proyección plana de un usuario para el mapeo auth sin depender de entidades de otros slices. */
public record UsuarioAuthDatos(
        Long userId,
        String login,
        String password,
        String nombre,
        Integer dependenciaId,
        Integer geograficaId,
        Byte imprimeChequera,
        Byte numeroOpManual,
        Byte habilitaOpEliminacion,
        Byte eliminaChequera,
        Byte modificaChequera,
        OffsetDateTime lastLog,
        String googleMail,
        Byte activo,
        Byte administrador,
        Byte usuarioExterno,
        Byte debeCambiarClave) {
}
