package um.tesoreria.core.hexagonal.chequera.baja.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.baja.domain.model.BajaReporte;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.DatosBaja;

import java.util.Optional;

import java.time.OffsetDateTime;
import java.util.List;

public interface BajaConsultaUseCase {
    record BajaResumen(Long bajaId, Long chequeraId, OffsetDateTime fecha) {
    }

    List<BajaResumen> findAllResumenByChequeraIdIn(List<Long> chequeraIds);

    List<BajaReporte> findReporteByLectivoAndGeografica(Integer lectivoId, Integer geograficaId);

    Optional<DatosBaja> findDatosByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
}
