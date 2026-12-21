package um.tesoreria.core.hexagonal.sheet.domain.ports.out;

import um.tesoreria.core.hexagonal.sheet.domain.model.SheetData;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface SheetGateway {
    List<SheetData.FacultadData> findAllFacultades();
    List<SheetData.FacultadData> findFacultadesForReport();
    SheetData.FacultadData findFacultadById(Integer facultadId);
    List<SheetData.GeograficaData> findAllGeograficas();
    List<SheetData.TipoPagoData> findAllTiposPago();
    List<SheetData.IngresoPeriodoData> findIngresosByPeriodo(Integer anho, Integer mes);
    List<SheetData.LectivoData> findAllLectivos();
    Optional<SheetData.LectivoData> findLectivoById(Integer lectivoId);
    void sincronizarCarrera(Integer facultadId);
    void sincronizarCarreraAlumno(Integer facultadId, BigDecimal personaId, Integer documentoId);
    List<SheetData.CarreraKeyData> findCarreraKeysByFacultad(Integer facultadId);
    List<SheetData.TipoChequeraData> findAllTiposChequera();
    List<SheetData.ArancelTipoData> findAllAranceles();
    List<SheetData.ChequeraSerieData> findChequeraSeriesByFacultadLectivoTipo(Integer facultadId,
                                                                              Integer lectivoId,
                                                                              Integer tipoChequeraId);
    List<SheetData.ChequeraSerieData> findChequeraSeriesByLectivoFacultad(Integer lectivoId,
                                                                          Integer facultadId);
    List<SheetData.ChequeraSerieData> findChequeraSeriesByPersona(BigDecimal personaId, Integer documentoId);
    Optional<SheetData.ChequeraSerieData> findChequeraSerieByUnique(Integer facultadId,
                                                                    Integer tipoChequeraId,
                                                                    Long chequeraSerieId);
    List<SheetData.BajaData> findBajasByChequeraIds(List<Long> chequeraIds);
    List<SheetData.LegajoKeyData> findLegajoKeysByFacultadAndUnifieds(Integer facultadId,
                                                                      List<String> keys);
    List<SheetData.LegajoKeyFacultadData> findLegajosFacultadByKeys(Integer facultadId,
                                                                    List<String> keys);
    List<SheetData.DomicilioKeyData> findDomiciliosByUnifieds(List<String> keys);
    List<SheetData.PersonaKeyData> findPersonasByUnifieds(List<String> keys, List<String> sortProperties);
    SheetData.DeudaChequeraData calculateDeuda(Integer facultadId, Integer tipoChequeraId,
                                               Long chequeraSerieId);
    SheetData.DeudaChequeraData calculateDeudaVacia();
    Optional<SheetData.BajaFacultadData> findBajaFacultad(Integer facultadId, BigDecimal personaId,
                                                          Integer documentoId, Integer lectivoId);
    void saveLegajos(List<SheetData.LegajoSaveData> legajos);
    Optional<SheetData.EjercicioData> findEjercicioById(Integer ejercicioId);
    List<SheetData.ProveedorMovimientoData> findOrdenesPago(OffsetDateTime desde, OffsetDateTime hasta);
    List<SheetData.PreunivMatricResumenData> findPreunivMatricResumen(Integer facultadId, Integer lectivoId);
    List<SheetData.PreTurnoData> findPreTurnos(Integer facultadId, Integer lectivoId);
    List<SheetData.PlanData> findPlanesByFacultad(Integer facultadId);
    List<SheetData.CarreraData> findCarrerasByFacultad(Integer facultadId);
    List<SheetData.ChequeraPreunivData> findChequeraPreunivByFacultadLectivo(Integer facultadId,
                                                                             Integer lectivoId);
    List<SheetData.ChequeraPreunivData> findChequeraPreunivByFacultadLectivoGeograficaKeys(
            Integer facultadId, Integer lectivoId, Integer geograficaId, List<String> keys);
    List<SheetData.PreunivCarreraData> findPreunivCarrerasByCarrera(Integer facultadId, Integer lectivoId,
                                                                    Integer geograficaId, Integer turnoId,
                                                                    Integer planId, Integer carreraId);
    List<SheetData.PreunivCarreraData> findPreunivCarrerasByLectivo(Integer facultadId, Integer lectivoId);
    List<SheetData.PreunivResumenData> findPreunivResumen(Integer facultadId, Integer lectivoId);
    List<SheetData.PersonaKeyFacultadData> findPersonasFacultadByUnifieds(Integer facultadId,
                                                                          List<String> keys);
    List<SheetData.InscripcionFacultadData> findInscripcionesByLectivo(Integer facultadId,
                                                                       Integer lectivoId);
    List<SheetData.InscriptoCursoData> findInscriptosCursoByLectivo(Integer facultadId, Integer lectivoId);
    List<SheetData.TipoPagoAcreditacionData> findTipoPagoAcreditacionesByFecha(OffsetDateTime fecha);
    Optional<SheetData.IngresoAsientoData> findIngresoAsientoByUnique(OffsetDateTime fecha,
                                                                      Integer tipoPagoId);
    List<SheetData.CuentaMovimientoData> findCuentaMovimientosByAsiento(OffsetDateTime fecha,
                                                                        Integer orden, Integer itemDesde,
                                                                        Integer debita);
    List<SheetData.PersonaSuspendidoData> findPersonasSuspendidasBySede(Integer facultadId,
                                                                        Integer geograficaId);
    void deletePersonaSuspendido(Long personaSuspendidoId);
    List<SheetData.ContratoPeriodoData> findContratosPeriodoByPeriodo(Integer anho, Integer mes);
    List<SheetData.FacturacionElectronicaData> findFacturacionesByPeriodo(OffsetDateTime desde,
                                                                          OffsetDateTime hasta);
    List<SheetData.EnvioFacturacionData> findEnviosByFacturacionIds(List<Long> ids);
    Optional<SheetData.ChequeraPagoData> findChequeraPagoById(Long chequeraPagoId);
    Optional<SheetData.ComprobanteData> findComprobanteById(Integer comprobanteId);
    List<SheetData.ProveedorData> findAllProveedores();
    void sincronizarFechaPagoProveedores();
    List<SheetData.FacturaPendienteData> findFacturasPendientes(OffsetDateTime desde, OffsetDateTime hasta);
}
