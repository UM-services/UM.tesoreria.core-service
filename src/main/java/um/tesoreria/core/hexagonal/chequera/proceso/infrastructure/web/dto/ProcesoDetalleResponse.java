package um.tesoreria.core.hexagonal.chequera.proceso.infrastructure.web.dto;

/** Proceso + estado resumido de cada job hijo. */
public record ProcesoDetalleResponse(ProcesoResponse proceso,
                                     String estadoEmision,
                                     String estadoDebitos,
                                     String estadoMailing) {
}
