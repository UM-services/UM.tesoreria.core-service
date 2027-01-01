package um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model;

/** Los dos asientos de inflación del legacy: "Cuentas Resultado" y "Cuentas Bienes Uso". */
public enum VarianteInflacion {
    RESULTADO("resultado"),
    BIENES_USO("bienes-uso");

    private final String ruta;

    VarianteInflacion(String ruta) {
        this.ruta = ruta;
    }

    public String ruta() {
        return ruta;
    }

    public static VarianteInflacion desdeRuta(String ruta) {
        for (VarianteInflacion variante : values()) {
            if (variante.ruta.equals(ruta)) {
                return variante;
            }
        }
        throw new IllegalArgumentException("Variante desconocida: " + ruta + " (usar resultado o bienes-uso)");
    }
}
