package um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model;

import java.time.LocalDate;

public record EjercicioInflacionData(Integer ejercicioId, LocalDate fechaInicio, LocalDate fechaFinal,
                                     Integer ordenContableResultado, Integer ordenContableBienesUso) {
}
