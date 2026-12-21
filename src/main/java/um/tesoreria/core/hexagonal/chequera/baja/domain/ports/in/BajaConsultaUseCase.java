package um.tesoreria.core.hexagonal.chequera.baja.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.baja.domain.model.BajaReporte;

import java.time.OffsetDateTime;
import java.util.List;

public interface BajaConsultaUseCase {
    record BajaResumen(Long bajaId, Long chequeraId, OffsetDateTime fecha) {
    }

    List<BajaResumen> findAllResumenByChequeraIdIn(List<Long> chequeraIds);

    List<BajaReporte> findReporteByLectivoAndGeografica(Integer lectivoId, Integer geograficaId);
}
