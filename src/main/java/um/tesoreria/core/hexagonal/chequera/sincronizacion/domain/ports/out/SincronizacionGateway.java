package um.tesoreria.core.hexagonal.chequera.sincronizacion.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.sincronizacion.domain.model.CarreraFacultadData;
import um.tesoreria.core.hexagonal.chequera.sincronizacion.domain.model.LegajoFacultadData;
import um.tesoreria.core.hexagonal.chequera.sincronizacion.domain.model.LegajoInfoData;
import um.tesoreria.core.hexagonal.chequera.sincronizacion.domain.model.PlanFacultadData;
import um.tesoreria.core.hexagonal.chequera.sincronizacion.domain.model.SincronizacionLdapData;
import um.tesoreria.core.hexagonal.chequera.sincronizacion.domain.model.SincronizacionSerieData;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface SincronizacionGateway {
    List<SincronizacionSerieData> findSeriesByLectivoAndFacultad(Integer lectivoId, Integer facultadId);
    Optional<SincronizacionLdapData> findInfoLdap(BigDecimal personaId);
    void actualizarEmailInstitucional(BigDecimal personaId, Integer documentoId, String email);

    Optional<LegajoFacultadData> findLegajoFacultad(Integer facultadId, BigDecimal personaId, Integer documentoId);
    Optional<PlanFacultadData> findPlanFacultad(Integer facultadId, Integer planId);
    Optional<CarreraFacultadData> findCarreraFacultad(Integer facultadId, Integer planId, Integer carreraId);
    List<PlanFacultadData> findAllPlanFacultad(Integer facultadId);
    List<CarreraFacultadData> findAllCarreraFacultad(Integer facultadId);

    boolean existsPlan(Integer facultadId, Integer planId);
    void createPlan(PlanFacultadData data);
    boolean existsCarrera(Integer facultadId, Integer planId, Integer carreraId);
    void createCarrera(CarreraFacultadData data);
    Optional<LegajoInfoData> findLegajoInfo(Integer facultadId, BigDecimal personaId, Integer documentoId);
    void saveLegajo(Long legajoId, BigDecimal personaId, Integer documentoId, Integer facultadId,
                    Long numeroLegajo, OffsetDateTime fecha, Integer lectivoId, Integer planId,
                    Integer carreraId, Integer geograficaId, String contrasenha, byte intercambio,
                    byte tieneCarrera);
}
