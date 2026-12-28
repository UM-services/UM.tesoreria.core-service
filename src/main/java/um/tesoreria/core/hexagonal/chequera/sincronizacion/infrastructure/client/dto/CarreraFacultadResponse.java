package um.tesoreria.core.hexagonal.chequera.sincronizacion.infrastructure.client.dto;

public record CarreraFacultadResponse(Integer facultadId, Integer planId, Integer carreraId, Long uniqueId,
                                      String nombre, String iniciales, String titulo, Byte trabajoFinal,
                                      String resolucion, Byte chequeraUnica, Integer bloqueId,
                                      Integer obligatorias, Integer optativas, Byte vigente) {
}
