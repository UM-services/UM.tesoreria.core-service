package um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.model.ChequeraAlternativa;
import java.util.List;

public interface SaveAllChequeraAlternativaUseCase {
    List<ChequeraAlternativa> saveAllChequeraAlternativa(List<ChequeraAlternativa> chequeraAlternativas);

    record NuevaChequeraAlternativa(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                    Integer productoId, Integer alternativaId, String titulo, int cuotas) {
    }

    List<ChequeraAlternativa> saveAllDatos(List<NuevaChequeraAlternativa> datos);
}
