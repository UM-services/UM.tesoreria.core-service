package um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.web.dto;

/** Curso del catálogo que consume la pantalla de Contratos (contrato independiente de Haberes). */
public record CursoContratadoResponse(
        Long cursoId,
        String nombre,
        Integer facultadId,
        Integer geograficaId,
        Byte anual,
        Byte semestre1,
        Byte semestre2) {
}
