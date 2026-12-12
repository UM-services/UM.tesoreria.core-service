package um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model;

public enum PeriodoArancel {
    ANUAL,
    PRIMER_SEMESTRE,
    SEGUNDO_SEMESTRE,
    OTRO;

    public static PeriodoArancel desde(String valor) {
        if (valor == null) {
            return OTRO;
        }
        try {
            return valueOf(valor);
        } catch (IllegalArgumentException e) {
            return OTRO;
        }
    }

    public boolean sumaEnPrimerSemestre() {
        return this == ANUAL || this == PRIMER_SEMESTRE;
    }

    public boolean sumaEnSegundoSemestre() {
        return this == ANUAL || this == SEGUNDO_SEMESTRE;
    }
}
