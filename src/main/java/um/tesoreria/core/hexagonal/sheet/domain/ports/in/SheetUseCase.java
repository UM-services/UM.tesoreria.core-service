package um.tesoreria.core.hexagonal.sheet.domain.ports.in;

import java.time.OffsetDateTime;
import java.util.List;

public interface SheetUseCase {
    String generateIngresos(Integer anho, Integer mes);
    String generateDeuda(Integer facultadId, Integer lectivoId, Boolean soloDeudores,
                         List<Integer> tipoChequeraIds);
    String generateEjercicioOp(Integer ejercicioId);
    String generateEficienciaPre(Integer facultadId, Integer lectivoId);
    String generateComparativoPre(Integer facultadId, Integer lectivoId);
    String generateMatriculados(Integer facultadId, Integer lectivoId);
    String generateInscriptoCurso(Integer lectivoId);
    String generateEjercicioIngreso(Integer ejercicioId);
    String generateSuspendido(Integer facultadId, Integer geograficaId);
    String generateContratados(Integer anho, Integer mes);
    String generateLibroIva(OffsetDateTime fechaDesde, OffsetDateTime fechaHasta);
    byte[] generarLibroIvaXlsx(OffsetDateTime fechaDesde, OffsetDateTime fechaHasta);
    String generateProveedores();
    String generateFacturasPendientes(OffsetDateTime fechaDesde, OffsetDateTime fechaHasta);
}
