package um.tesoreria.core.hexagonal.compras.articulo.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.compras.articulo.application.exception.ArticuloConflictException;
import um.tesoreria.core.hexagonal.compras.articulo.application.exception.ArticuloException;
import um.tesoreria.core.hexagonal.compras.articulo.domain.ports.in.DeleteArticuloUseCase;
import um.tesoreria.core.hexagonal.compras.articulo.domain.ports.out.ArticuloHistorialGateway;
import um.tesoreria.core.hexagonal.compras.articulo.domain.ports.out.ArticuloRepository;
import um.tesoreria.core.hexagonal.compras.articulo.domain.ports.out.ArticuloUbicacionGateway;
import um.tesoreria.core.hexagonal.compras.articulo.domain.ports.out.ReferenciasArticuloRepository;

/**
 * Baja segura: solo si ninguna tabla de negocio usa el artículo (la comprobación es explícita porque
 * {@code movprov_detallefactura} no tiene FK). Sus vínculos {@code ubicacion_articulo} se borran con él.
 * Orden de bloqueo: artículo y después vínculos. Con el artículo bloqueado, una entrega o un vínculo nuevos
 * esperan (su FK lo lee) y al confirmar la baja fallan; una línea de factura nueva no espera (sin FK).
 */
@Component
@RequiredArgsConstructor
public class DeleteArticuloUseCaseImpl implements DeleteArticuloUseCase {
    private final ArticuloRepository repository;
    private final ReferenciasArticuloRepository referenciasRepository;
    private final ArticuloUbicacionGateway articuloUbicacionGateway;
    private final ArticuloHistorialGateway articuloHistorialGateway;

    @Override
    @Transactional
    public void deleteArticulo(Long id) {
        var antes = ArticuloEstado.de(repository.findByIdForUpdate(id).orElseThrow(() -> new ArticuloException(id)));
        var referencias = referenciasRepository.findReferencias(id);
        if (!referencias.isEmpty()) {
            throw ArticuloConflictException.referenciado(id, referencias);
        }
        var resultado = articuloUbicacionGateway.eliminarVinculos(id);
        if (!resultado.eliminado()) {
            // Interbloqueo (ArticuloService lo reintenta) o espera vencida; cualquier otro choque sale como conflicto
            if (resultado.reintentable() || resultado.bloqueado()) {
                throw ArticuloConflictException.bloqueado(id, resultado.reintentable());
            }
            throw ArticuloConflictException.conflicto(id);
        }
        repository.deleteById(id);
        articuloHistorialGateway.registrarBaja(ArticuloEstado.ENTIDAD, antes.clave(), antes);
    }
}
