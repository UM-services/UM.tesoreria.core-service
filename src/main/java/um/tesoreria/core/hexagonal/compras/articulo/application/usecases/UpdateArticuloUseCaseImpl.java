package um.tesoreria.core.hexagonal.compras.articulo.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.compras.articulo.application.exception.ArticuloException;
import um.tesoreria.core.hexagonal.compras.articulo.domain.model.Articulo;
import um.tesoreria.core.hexagonal.compras.articulo.domain.ports.in.UpdateArticuloUseCase;
import um.tesoreria.core.hexagonal.compras.articulo.domain.ports.out.ArticuloCuentaGateway;
import um.tesoreria.core.hexagonal.compras.articulo.domain.ports.out.ArticuloHistorialGateway;
import um.tesoreria.core.hexagonal.compras.articulo.domain.ports.out.ArticuloRepository;

@Component
@RequiredArgsConstructor
public class UpdateArticuloUseCaseImpl implements UpdateArticuloUseCase {
    private final ArticuloRepository repository;
    private final ArticuloCuentaGateway articuloCuentaGateway;
    private final ArticuloHistorialGateway articuloHistorialGateway;
    @Override
    @Transactional
    public Articulo updateArticulo(Long id, Articulo cambios) {
        ArticuloReglas.validarCambios(cambios);
        ArticuloReglas.normalizarNumeros(cambios);
        // Antes del bloqueo: si la cuenta no existe no hace falta tomar el artículo
        ArticuloReglas.validarCuentaExistente(cambios, articuloCuentaGateway);
        // Bloqueada antes de leer el estado actual: dos ediciones del core se serializan
        Articulo actual = repository.findByIdForUpdate(id).orElseThrow(() -> new ArticuloException(id));
        // El "antes" sale de la lectura con bloqueo: es lo último confirmado
        var antes = ArticuloEstado.de(actual);
        var guardado = repository.update(actual.conCambios(cambios));
        var despues = ArticuloEstado.de(guardado);
        // Sin cambios no hay UPDATE (Hibernate no escribe una entidad sin modificar) y no se registra
        if (!antes.equals(despues)) {
            articuloHistorialGateway.registrarEdicion(ArticuloEstado.ENTIDAD, despues.clave(), antes, despues);
        }
        return guardado;
    }
}
