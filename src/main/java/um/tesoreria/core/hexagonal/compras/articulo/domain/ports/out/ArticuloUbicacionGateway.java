package um.tesoreria.core.hexagonal.compras.articulo.domain.ports.out;

public interface ArticuloUbicacionGateway {

    Resultado eliminarVinculos(Long articuloId);

    record Resultado(boolean eliminado, boolean reintentable, boolean bloqueado) {

        public static Resultado ok() {
            return new Resultado(true, false, false);
        }

        public static Resultado conflicto(boolean reintentable, boolean bloqueado) {
            return new Resultado(false, reintentable, bloqueado);
        }
    }
}
