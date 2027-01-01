package um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model;

import java.time.LocalDate;

public record EjercicioInflacionData(Integer ejercicioId,
                                     LocalDate fechaInicio,
                                     LocalDate fechaFinal,
                                     Integer ordenContableResultado,
                                     Integer ordenContableBienesUso,
                                     Byte bloqueado) {

    public EjercicioInflacionData(Integer ejercicioId, LocalDate fechaInicio, LocalDate fechaFinal,
                                  Integer ordenContableResultado, Integer ordenContableBienesUso) {
        this(ejercicioId, fechaInicio, fechaFinal, ordenContableResultado, ordenContableBienesUso, (byte) 0);
    }
}
