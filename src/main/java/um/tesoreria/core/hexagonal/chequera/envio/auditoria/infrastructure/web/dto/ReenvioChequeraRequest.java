package um.tesoreria.core.hexagonal.chequera.envio.auditoria.infrastructure.web.dto;

/** Reenvío deliberado de una chequera desde la auditoría. */
public record ReenvioChequeraRequest(
        Long chequeraId,
        Boolean copiaInformes) {
}
