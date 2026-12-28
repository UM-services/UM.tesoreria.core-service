package um.tesoreria.core.hexagonal.chequera.baja.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.baja.domain.model.Baja;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.BajaReporte;

import java.util.List;
import java.util.Optional;

public interface BajaRepository {

    List<Baja> findAllByChequeraIdIn(List<Long> chequeraIds);

    List<Baja> findAllByLectivoIdAndChequeraSerieGeograficaId(Integer lectivoId, Integer geograficaId);

    List<BajaReporte> findReporteByLectivoIdAndChequeraSerieGeograficaId(Integer lectivoId, Integer geograficaId);

    Optional<Baja> findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(Integer facultadId, Integer tipoChequeraId,
                                                                       Long chequeraSerieId);

    Optional<Baja> findById(Long bajaId);

    Baja save(Baja baja);

    void deleteByFacultadIdAndTipoChequeraIdAndChequeraSerieId(Integer facultadId, Integer tipoChequeraId,
                                                                Long chequeraSerieId);

}
