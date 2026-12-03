package um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.application.exception;

/**
 * El catálogo de cursos o tipos de cargo no está disponible.
 *
 * <p>Se traduce a 503 en el controller: el navegador nunca recibe el 401/403 del servicio
 * externo, para no confundirlo con una sesión de Tesorería vencida.
 */
public class CatalogoNoDisponibleException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public CatalogoNoDisponibleException(String message, Throwable cause) {
        super(message, cause);
    }

}
