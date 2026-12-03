package um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.web.dto;

/** Tipo de cargo del catálogo que consume la pantalla de Contratos. */
public record CargoTipoContratadoResponse(
        Integer cargoTipoId,
        String nombre,
        Byte aCargo) {
}
