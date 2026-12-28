package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieClave;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieEstadoUsuario;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.FacultadSedeChequera;

import java.math.BigDecimal;
import java.util.List;

public interface JpaChequeraSerieRepositoryCustom {

    List<FacultadSedeChequera> findAllFacultadSedeByLectivo(Integer lectivoId);

    List<ChequeraSerieClave> findClavesByLectivoId(Integer lectivoId);

    List<ChequeraSerieClave> findClavesByGeograficaId(Integer geograficaId);

    List<ChequeraSerieClave> findClavesByFacultadIdAndLectivoId(Integer facultadId, Integer lectivoId);

    List<ChequeraSerieClave> findClavesByFacultadIdAndLectivoIdAndGeograficaId(Integer facultadId, Integer lectivoId,
                                                                              Integer geograficaId);

    List<ChequeraSerieClave> findClavesByFacultadIdAndTipoChequeraIdAndLectivoIdAndGeograficaId(
            Integer facultadId, Integer tipoChequeraId, Integer lectivoId, Integer geograficaId);

    Page<ChequeraSerieEstadoUsuario> findEstadoUsuarioByLectivoIdAndFacultadIdIn(
            Integer lectivoId, List<Integer> facultadIds, Pageable pageable);

    Page<ChequeraSerieEstadoUsuario> findEstadoUsuarioByLectivoIdAndFacultadIdInAndPersonaIdAndDocumentoId(
            Integer lectivoId, List<Integer> facultadIds, BigDecimal personaId, Integer documentoId, Pageable pageable);

    Page<ChequeraSerieEstadoUsuario> findEstadoUsuarioByLectivoIdAndFacultadIdInAndGeograficaIdInAndTipoChequeraIdIn(
            Integer lectivoId, List<Integer> facultadIds, List<Integer> geograficaIds,
            List<Integer> tipoChequeraIds, Pageable pageable);

    Page<ChequeraSerieEstadoUsuario> findEstadoUsuarioByLectivoIdAndFacultadIdInAndGeograficaIdInAndTipoChequeraIdInAndPersonaIdAndDocumentoId(
            Integer lectivoId, List<Integer> facultadIds, List<Integer> geograficaIds,
            List<Integer> tipoChequeraIds, BigDecimal personaId, Integer documentoId, Pageable pageable);

    List<String> findPersonaKeysByFacultadIdIn(List<Integer> facultadIds);

}
