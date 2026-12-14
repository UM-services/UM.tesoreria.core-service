/**
 *
 */
package um.tesoreria.core.service;

import tools.jackson.databind.DeserializationFeature;

import tools.jackson.databind.json.JsonMapper;
import lombok.extern.slf4j.Slf4j;
import um.tesoreria.core.exception.ProveedorArticuloException;
import um.tesoreria.core.repository.ProveedorArticuloRepository;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import tools.jackson.core.JacksonException;
import um.tesoreria.core.kotlin.model.ProveedorArticulo;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author daniel
 */
@Service
@Slf4j
public class ProveedorArticuloService {

	private final ProveedorArticuloRepository repository;

	public ProveedorArticuloService(ProveedorArticuloRepository repository) {
		this.repository = repository;
	}

	public List<ProveedorArticulo> findAllByProveedorMovimientoIds(List<Long> proveedorMovimientoIds,
                                                                   Boolean asignables) {
		List<ProveedorArticulo> proveedorArticulos = null;
		if (asignables) {
			proveedorArticulos = repository
					.findAllByProveedorMovimientoIdInAndEntregadoOrderByOrden(proveedorMovimientoIds, BigDecimal.ZERO);
		} else {
			proveedorArticulos = repository.findAllByProveedorMovimientoIdInOrderByOrden(proveedorMovimientoIds);
		}
		logProveedorArticulos(proveedorArticulos);
        return proveedorArticulos;
	}

	private void logProveedorArticulos(List<ProveedorArticulo> proveedorArticulos) {
		try {
			log.debug("ProveedorArticulos -> {}", JsonMapper.builder().disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES).findAndAddModules().build().writerWithDefaultPrettyPrinter().writeValueAsString(proveedorArticulos));
		} catch (JacksonException e) {
			log.debug("ProveedorArticulos jsonify error -> {}", e.getMessage());
		}
	}

	public List<ProveedorArticulo> findAllByProveedorMovimientoId(Long proveedorMovimientoId, Boolean asignables) {
		log.debug("Processing findAllByProveedorMovimientoId");
		if (asignables) {
			return repository.findAllByProveedorMovimientoIdAndEntregadoOrderByOrden(proveedorMovimientoId,
					BigDecimal.ZERO);
		}
		return repository.findAllByProveedorMovimientoIdOrderByOrden(proveedorMovimientoId);
	}

	public ProveedorArticulo findByProveedorArticuloId(Long proveedorArticuloId) {
		log.debug("Processing findByProveedorArticuloId");
		return repository.findByProveedorArticuloId(proveedorArticuloId)
				.orElseThrow(() -> new ProveedorArticuloException(proveedorArticuloId));
	}

	@Transactional
	public ProveedorArticulo add(ProveedorArticulo proveedorArticulo) {
		return repository.save(proveedorArticulo);
	}

	public ProveedorArticulo update(ProveedorArticulo newProveedorArticulo, Long proveedorArticuloId) {		log.debug("Processing update");
		return repository.findByProveedorArticuloId(proveedorArticuloId).map(proveedorArticulo -> {
			proveedorArticulo = new ProveedorArticulo(proveedorArticuloId,
					newProveedorArticulo.getProveedorMovimientoId(), newProveedorArticulo.getOrden(),
					newProveedorArticulo.getArticuloId(), newProveedorArticulo.getCantidad(),
					newProveedorArticulo.getConcepto(), newProveedorArticulo.getPrecioUnitario(),
					newProveedorArticulo.getPrecioFinal(), newProveedorArticulo.getEntregado(),
					newProveedorArticulo.getAsignado(), null);
			proveedorArticulo = repository.save(proveedorArticulo);
			return proveedorArticulo;
		}).orElseThrow(() -> new ProveedorArticuloException(proveedorArticuloId));
	}

	@Transactional
    public void deleteByProveedorArticuloId(Long proveedorArticuloId) {
		repository.deleteByProveedorArticuloId(proveedorArticuloId);
    }

	@Transactional
    public void deleteAllByProveedorArticuloIdIn(List<Long> proveedorArticuloIds) {
		log.debug("Processing deleteAllByProveedorArticuloIdIn");
		repository.deleteAllByProveedorArticuloIdIn(proveedorArticuloIds);
    }

	public void delete(ProveedorArticulo articulo) {
		log.debug("Processing delete");
		repository.delete(articulo);
	}

}
