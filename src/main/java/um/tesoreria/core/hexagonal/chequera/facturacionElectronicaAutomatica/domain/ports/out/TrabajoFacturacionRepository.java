package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.EstadoTrabajoFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.IntentoFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.TrabajoFacturacion;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface TrabajoFacturacionRepository {

    Optional<TrabajoFacturacion> findByTrabajoId(Long trabajoId);

    Optional<TrabajoFacturacion> findByChequeraPagoId(Long chequeraPagoId);

    boolean existsByChequeraPagoId(Long chequeraPagoId);

    Set<Long> findChequeraPagoIdsEnCola(List<Long> chequeraPagoIds);

    TrabajoFacturacion save(TrabajoFacturacion trabajo);

    List<TrabajoFacturacion> saveAll(List<TrabajoFacturacion> trabajos);

    Optional<TrabajoFacturacion> reclamarSiguiente(OffsetDateTime ahora, OffsetDateTime leaseHasta);

    Optional<TrabajoFacturacion> findWithLockByTrabajoId(Long trabajoId);

    List<TrabajoFacturacion> findEnProcesoConLeaseVencido(OffsetDateTime limite);

    long count();

    long countByEstado(EstadoTrabajoFacturacion estado);

    long countByEstadoIn(List<EstadoTrabajoFacturacion> estados);

    List<TrabajoFacturacion> findAllByEstadoIn(List<EstadoTrabajoFacturacion> estados);

    Optional<TrabajoFacturacion> findUltimoEmitido();

    List<TrabajoFacturacion> findPagina(EstadoTrabajoFacturacion estado, int offset, int limite);

    long countIntentosByTrabajoId(Long trabajoId);

    IntentoFacturacion saveIntento(IntentoFacturacion intento);

    Optional<IntentoFacturacion> findUltimoIntento(Long trabajoId);
}
