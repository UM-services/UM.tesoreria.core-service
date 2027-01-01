package um.tesoreria.core.hexagonal.chequera.emision.domain.ports.in;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Resolución de la cuota de referencia de una P.A. Expone primitivos/records propios para que
 * otros slices la consuman sin importar los modelos internos de emisión.
 */
public interface CuotaReferenciaUseCase {

    Referencia resolver(Seleccion seleccion, LocalDate hoy, Integer lectivoCorriente);

    void invalidar();

    record Seleccion(
            BigDecimal personaId,
            Integer documentoId,
            Integer facultadId,
            Integer tipoChequeraId,
            Integer alternativaId,
            Long chequeraSerieId,
            Integer productoId,
            Integer cuotaId,
            Integer arancelTipoId,
            Integer arancelTipoSerieId,
            BigDecimal becaPorcentaje) {
    }

    record Referencia(
            Long chequeraCuotaId,
            String key,
            String regla,
            String origen,
            BigDecimal valor) {

        public static Referencia sinReferencia() {
            return new Referencia(null, null, "SIN_REFERENCIA", "SIN_REFERENCIA", BigDecimal.ZERO);
        }
    }
}
