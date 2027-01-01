package um.tesoreria.core.hexagonal.ubicacionArticulo.domain.ports.in;

/**
 * Variante de {@link DeleteUbicacionArticulosByArticuloUseCase} que informa los choques de bloqueo o
 * concurrencia como resultado, sin obligar a los consumidores a depender de la excepción del slice.
 */
public interface DeleteUbicacionArticulosByArticuloResultUseCase {

    Resultado eliminarPorArticulo(Long articuloId);

    record Resultado(boolean eliminado, boolean reintentable, boolean bloqueado) {

        public static Resultado ok() {
            return new Resultado(true, false, false);
        }

        public static Resultado conflicto(boolean reintentable, boolean bloqueado) {
            return new Resultado(false, reintentable, bloqueado);
        }
    }
}
