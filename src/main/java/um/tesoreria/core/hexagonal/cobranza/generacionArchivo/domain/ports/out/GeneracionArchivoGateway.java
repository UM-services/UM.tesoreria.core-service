package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.ports.out;

import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.GeneracionCuota;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.GeneracionInconsistenciaCuota;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.GeneracionSerie;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface GeneracionArchivoGateway {

    Optional<GeneracionCuota> findCuotaByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                                Integer productoId, Integer alternativaId, Integer cuotaId);

    void actualizarVencimientosCuota(Long chequeraCuotaId, OffsetDateTime vencimiento1, OffsetDateTime vencimiento2,
                                     OffsetDateTime vencimiento3);

    List<GeneracionCuota> findCuotasByIds(List<Long> chequeraCuotaIds);

    List<GeneracionInconsistenciaCuota> findInconsistenciasResumen(OffsetDateTime desde, OffsetDateTime hasta);

    Optional<GeneracionSerie> findSerieByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    boolean isPagado(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId,
                     Integer alternativaId, Integer cuotaId);

}
