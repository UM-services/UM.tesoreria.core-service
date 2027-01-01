package um.tesoreria.core.hexagonal.chequera.chequera.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ArancelTipoData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.CarreraData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraCuotaData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraEliminadaData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraPagoData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraSerieData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.DebitoData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.DomicilioData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.EnvioSolicitudCreacionData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.FacultadData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.GeograficaData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.LectivoAlternativaData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.LectivoData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.LegajoData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.MercadoPagoContextData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.PersonaData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.SpoterDataData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.TipoChequeraData;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface ChequeraGateway {

    ChequeraSerieData findSerieByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    ChequeraSerieData findSerieByChequeraId(Long chequeraId);

    Optional<ChequeraSerieData> findLastPreuniversitario(BigDecimal personaId, Integer documentoId, Integer facultadId);

    List<ChequeraSerieData> findSeriesByPersonaFacultadLectivo(BigDecimal personaId, Integer documentoId,
                                                               Integer facultadId, Integer lectivoId);

    void updateSerieAlternativa(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                Integer alternativaId);

    void deleteSerie(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    List<ChequeraCuotaData> findCuotas(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                       Integer alternativaId);

    List<ChequeraCuotaData> findCuotasConImporte(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                                 Integer alternativaId);

    List<ChequeraCuotaData> findCuotasDebidas(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                              Integer alternativaId, OffsetDateTime referencia);

    ChequeraCuotaData findCuotaByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                        Integer productoId, Integer alternativaId, Integer cuotaId);

    void deleteCuotas(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    List<ChequeraPagoData> findPagosByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    void deletePagosByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    void deleteAsientosByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    void deleteAlternativas(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    void deleteTotales(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    void markControlEliminada(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    boolean existsEliminada(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    void registerEliminada(ChequeraEliminadaData chequeraEliminada);

    FacultadData findFacultad(Integer facultadId);

    Optional<FacultadData> findFacultadOptional(Integer facultadId);

    TipoChequeraData findTipoChequera(Integer tipoChequeraId);

    PersonaData findPersona(BigDecimal personaId, Integer documentoId);

    Optional<PersonaData> findPersonaOptional(BigDecimal personaId, Integer documentoId);

    PersonaData findPersonaById(BigDecimal personaId);

    Optional<DomicilioData> findDomicilio(BigDecimal personaId, Integer documentoId);

    Optional<DomicilioData> updateEmailInstitucional(BigDecimal personaId, Integer documentoId, String email);

    LectivoData findLectivo(Integer lectivoId);

    Optional<LectivoData> findLectivoOptional(Integer lectivoId);

    LectivoData findLectivoByFecha(OffsetDateTime fecha);

    Optional<ArancelTipoData> findArancelTipo(Integer arancelTipoId);

    Optional<GeograficaData> findGeografica(Integer geograficaId);

    String findProductoNombre(Integer productoId);

    Optional<MercadoPagoContextData> findActiveContext(Long chequeraCuotaId);

    Optional<DebitoData> findLastDebito(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                        Integer alternativaId);

    List<DebitoData> findDebitosByAlternativa(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                              Integer alternativaId, Integer debitoTipoId);

    void addDebito(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Long chequeraId,
                   Integer productoId, Integer alternativaId, Integer cuotaId, OffsetDateTime fechaVencimiento,
                   Integer debitoTipoId, String cbu, String numeroTarjeta, String observaciones);

    Optional<SpoterDataData> findSpoterData(BigDecimal personaId, Integer documentoId, Integer facultadId,
                                            Integer geograficaId, Integer lectivoId);

    SpoterDataData addSpoterData(SpoterDataData spoterData);

    Optional<LegajoData> findLegajo(Integer facultadId, BigDecimal personaId, Integer documentoId);

    Optional<CarreraData> findCarrera(Integer facultadId, Integer planId, Integer carreraId);

    Optional<LectivoAlternativaData> findLectivoAlternativa(Integer facultadId, Integer lectivoId,
                                                            Integer tipoChequeraId, Integer productoId,
                                                            Integer alternativaId);

    Integer findCursoIdByClaseChequera(Integer claseChequeraId);

    boolean existsCarreraChequera(Integer facultadId, Integer lectivoId, Integer planId, Integer carreraId,
                                 Integer claseChequeraId, Integer cursoId, Integer geograficaId);

    EnvioSolicitudCreacionData crearEnvioSolicitud(ChequeraSerieData serie, Long jobId, String origen);

    void track(Long chequeraId);

}
