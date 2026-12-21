package um.tesoreria.core.hexagonal.chequera.spoter.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.spoter.domain.model.SpoterAlternativaData;
import um.tesoreria.core.hexagonal.chequera.spoter.domain.model.SpoterCarreraChequeraData;
import um.tesoreria.core.hexagonal.chequera.spoter.domain.model.SpoterChequeraSerieData;
import um.tesoreria.core.hexagonal.chequera.spoter.domain.model.SpoterCuotaData;
import um.tesoreria.core.hexagonal.chequera.spoter.domain.model.SpoterLectivoCuotaData;
import um.tesoreria.core.hexagonal.chequera.spoter.domain.model.SpoterTotalData;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface SpoterGateway {
    boolean existsCurso(Integer cursoId);
    Optional<SpoterCarreraChequeraData> findCarreraChequera(Integer facultadId, Integer lectivoId,
                                                             Integer planId, Integer carreraId,
                                                             Integer claseChequeraId, Integer curso,
                                                             Integer geograficaId);
    void ensurePersona(BigDecimal personaId, Integer documentoId, String apellido, String nombre);
    void ensureDomicilio(BigDecimal personaId, Integer documentoId, String celular, Integer facultadId,
                         String emailPersonal);
    void ensureLegajo(Integer facultadId, BigDecimal personaId, Integer documentoId, Integer lectivoId,
                      Integer planId, Integer carreraId, Integer geograficaId);
    long findLastChequeraSerieIdForControl(Integer facultadId, Integer tipoChequeraId);
    void addChequeraSerieControl(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
    Long findLastBuild();
    SpoterChequeraSerieData createChequeraSerie(Integer facultadId, Integer tipoChequeraId,
                                                Long chequeraSerieId, BigDecimal personaId, Integer documentoId,
                                                Integer lectivoId, Integer cursoId, Integer geograficaId,
                                                Long build, OffsetDateTime fecha);
    List<SpoterTotalData> findLectivoTotales(Integer facultadId, Integer lectivoId, Integer tipoChequeraId);
    void saveChequeraTotals(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                            List<SpoterTotalData> items);
    List<SpoterAlternativaData> findLectivoAlternativas(Integer facultadId, Integer lectivoId,
                                                        Integer tipoChequeraId, Integer alternativaId);
    void saveChequeraAlternativas(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                  List<SpoterAlternativaData> items);
    List<SpoterLectivoCuotaData> findLectivoCuotas(Integer facultadId, Integer lectivoId,
                                                   Integer tipoChequeraId, Integer alternativaId);
    void saveChequeraCuotas(List<SpoterCuotaData> cuotas);
}
