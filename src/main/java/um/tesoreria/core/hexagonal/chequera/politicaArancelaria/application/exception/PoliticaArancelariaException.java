package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.application.exception;

import lombok.Getter;

/** Error de negocio de la P.A. automática. */
@Getter
public class PoliticaArancelariaException extends RuntimeException {

    public static final String CORRIDA_EN_CURSO = "CORRIDA_EN_CURSO";
    public static final String SIN_LECTIVO = "SIN_LECTIVO";
    public static final String JOB_INEXISTENTE = "JOB_INEXISTENTE";
    public static final String JOB_TERMINAL = "JOB_TERMINAL";

    private final String codigo;

    public PoliticaArancelariaException(String codigo, String mensaje) {
        super(mensaje);
        this.codigo = codigo;
    }

    public PoliticaArancelariaException(String codigo, String mensaje, Throwable causa) {
        super(mensaje, causa);
        this.codigo = codigo;
    }
}
