package um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

/** Totales, alternativas, débitos y efectos posteriores a la emisión. */
public interface EmisionProcesoGateway {

    List<TotalLectivo> totalesLectivo(Integer facultadId, Integer lectivoId, Integer tipoChequeraId);

    List<TotalSerie> totalesSerie(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    void guardarTotales(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                        List<TotalGuardar> totales);

    List<AlternativaLectivo> alternativasLectivo(Integer facultadId, Integer lectivoId, Integer tipoChequeraId);

    List<AlternativaSerie> alternativasSerie(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    void guardarAlternativas(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                             List<AlternativaGuardar> alternativas);

    void actualizarVencimientosDebito(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                      List<CambioVencimiento> cambios);

    void trackChequera(Long chequeraId);

    void extenderDebito(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    record TotalLectivo(Integer productoId, BigDecimal total) {
    }

    record TotalSerie(Integer productoId, BigDecimal total, BigDecimal pagado) {
    }

    record TotalGuardar(Integer productoId, BigDecimal total) {
    }

    record AlternativaLectivo(Integer productoId, Integer alternativaId, String titulo, Integer cuotas) {
    }

    record AlternativaSerie(Long chequeraAlternativaId, Integer productoId, Integer alternativaId,
                            String titulo, Integer cuotas) {
    }

    record AlternativaGuardar(Integer productoId, Integer alternativaId, String titulo, Integer cuotas) {
    }

    record CambioVencimiento(Integer productoId, Integer alternativaId, Integer cuotaId,
                             OffsetDateTime fechaVencimiento) {
    }
}
