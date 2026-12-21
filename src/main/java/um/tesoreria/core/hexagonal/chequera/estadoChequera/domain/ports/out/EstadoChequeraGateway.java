package um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.AlternativaEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.ChequeraSerieEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.CuotaPagoEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.DebitoChequeraEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.HabilitacionTesoreriaEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.HabilitacionTesoreriaSolicitud;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.PersonaEstado;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface EstadoChequeraGateway {

    Optional<ChequeraSerieEstado> findSerie(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    BigDecimal calcularDeuda(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    Optional<String> findFacultadNombre(Integer facultadId);

    String findTipoChequeraNombre(Integer tipoChequeraId);

    Optional<PersonaEstado> findPersona(BigDecimal personaId, Integer documentoId);

    Optional<String> findLectivoNombre(Integer lectivoId);

    Optional<String> findArancelTipoDescripcion(Integer arancelTipoId);

    List<CuotaPagoEstado> findCuotaPagos(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                         Integer alternativaId);

    Optional<AlternativaEstado> findAlternativa(Integer facultadId, Integer tipoChequeraId,
                                                 Long chequeraSerieId, Integer productoId, Integer alternativaId);

    List<DebitoChequeraEstado> findDebitos(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    Optional<String> findDebitoTipoNombre(Integer debitoTipoId);

    Optional<HabilitacionTesoreriaEstado> findHabilitacion(Integer facultadId, BigDecimal personaId,
                                                            Integer documentoId);

    HabilitacionTesoreriaEstado saveHabilitacion(HabilitacionTesoreriaSolicitud solicitud);
}
