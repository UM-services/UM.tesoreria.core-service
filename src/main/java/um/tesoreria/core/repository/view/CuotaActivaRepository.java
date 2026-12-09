/**
 *
 */
package um.tesoreria.core.repository.view;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.model.view.CuotaActiva;
import um.tesoreria.core.model.view.pk.CuotaActivaPk;

import java.util.List;

/**
 * Acceso de sólo lectura a {@code vw_cuotasActivas} para el consolidado de emisión.
 *
 * @author daniel
 */
@Repository
public interface CuotaActivaRepository extends JpaRepository<CuotaActiva, CuotaActivaPk> {

    List<CuotaActiva> findAllByMesAndAnho(Integer mes, Integer anho);

}
