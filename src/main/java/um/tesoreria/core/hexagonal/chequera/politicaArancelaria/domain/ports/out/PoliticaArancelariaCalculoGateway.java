package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaLectivoCuota;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaReferencia;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaSeleccion;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Optional;

/** Cálculo y catálogos usados por la P.A.: porcentaje, lectivo, diseño y referencia de cuota. */
public interface PoliticaArancelariaCalculoGateway {

    Optional<BigDecimal> findPorcentaje(Integer arancelTipoId, Integer productoId);

    PoliticaArancelariaReferencia resolver(PoliticaArancelariaSeleccion seleccion, LocalDate hoy,
                                           Integer lectivoCorriente);

    void invalidarReferencias();

    Optional<PoliticaArancelariaLectivoCuota> findLectivoCuotaPorFecha(Integer facultadId, Integer lectivoId,
                                                                       Integer tipoChequeraId, Integer productoId,
                                                                       Integer alternativaId, OffsetDateTime fecha);

    Optional<PoliticaArancelariaLectivoCuota> findLectivoCuotaByUniqueKey(Integer facultadId, Integer lectivoId,
                                                                          Integer tipoChequeraId, Integer productoId,
                                                                          Integer alternativaId, Integer cuotaId);

    Integer findLectivoIdByFecha(OffsetDateTime fecha);

    Optional<Integer> findLastLectivoId();
}
