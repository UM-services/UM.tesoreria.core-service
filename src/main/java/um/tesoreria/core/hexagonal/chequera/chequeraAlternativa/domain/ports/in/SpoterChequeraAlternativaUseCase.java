package um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.in;

import java.util.List;

public interface SpoterChequeraAlternativaUseCase {
    record AlternativaData(Integer productoId, Integer alternativaId, String titulo, Integer cuotas) {
    }
    void saveAll(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, List<AlternativaData> items);
}
