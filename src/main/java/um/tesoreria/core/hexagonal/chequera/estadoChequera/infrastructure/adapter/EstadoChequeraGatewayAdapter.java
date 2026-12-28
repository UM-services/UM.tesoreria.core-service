package um.tesoreria.core.hexagonal.chequera.estadoChequera.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.ports.in.GetArancelTipoByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.ports.in.ChequeraFacadeUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.in.GetChequeraAlternativaByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.CalculateDeudaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.application.exception.TesoreriaEstadoGatewayException;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.AlternativaEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.ChequeraSerieEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.CuotaPagoEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.DebitoChequeraEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.HabilitacionTesoreriaEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.HabilitacionTesoreriaSolicitud;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.PagoEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.PersonaEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.ports.out.EstadoChequeraGateway;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.GetTipoChequeraByIdUseCase;
import um.tesoreria.core.hexagonal.cobranza.debito.domain.ports.in.ChequeraDebitoUseCase;
import um.tesoreria.core.hexagonal.cobranza.debitoTipo.domain.ports.in.GetDebitoTipoByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.tesoreria.core.hexagonal.extern.facultad.tesoreriaEstado.domain.ports.in.FindTesoreriaEstadoByUniqueUseCase;
import um.tesoreria.core.hexagonal.extern.facultad.tesoreriaEstado.domain.ports.in.SaveTesoreriaEstadoUseCase;
import um.tesoreria.core.hexagonal.lectivo.domain.ports.in.GetLectivoByIdUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByUniqueUseCase;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class EstadoChequeraGatewayAdapter implements EstadoChequeraGateway {

    private final GetChequeraSerieByUniqueUseCase getChequeraSerieByUniqueUseCase;
    private final CalculateDeudaUseCase calculateDeudaUseCase;
    private final GetFacultadByIdUseCase getFacultadByIdUseCase;
    private final GetTipoChequeraByIdUseCase getTipoChequeraByIdUseCase;
    private final GetPersonaByUniqueUseCase getPersonaByUniqueUseCase;
    private final GetLectivoByIdUseCase getLectivoByIdUseCase;
    private final GetArancelTipoByIdUseCase getArancelTipoByIdUseCase;
    private final ChequeraFacadeUseCase chequeraFacadeUseCase;
    private final GetChequeraAlternativaByUniqueUseCase getChequeraAlternativaByUniqueUseCase;
    private final ChequeraDebitoUseCase chequeraDebitoUseCase;
    private final GetDebitoTipoByIdUseCase getDebitoTipoByIdUseCase;
    private final FindTesoreriaEstadoByUniqueUseCase findTesoreriaEstadoByUniqueUseCase;
    private final SaveTesoreriaEstadoUseCase saveTesoreriaEstadoUseCase;

    @Override
    public Optional<ChequeraSerieEstado> findSerie(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return getChequeraSerieByUniqueUseCase.getByUnique(facultadId, tipoChequeraId, chequeraSerieId)
                .map(serie -> ChequeraSerieEstado.builder()
                        .facultadId(serie.getFacultadId())
                        .tipoChequeraId(serie.getTipoChequeraId())
                        .chequeraSerieId(serie.getChequeraSerieId())
                        .personaId(serie.getPersonaId())
                        .documentoId(serie.getDocumentoId())
                        .lectivoId(serie.getLectivoId())
                        .arancelTipoId(serie.getArancelTipoId())
                        .tipoImpresionId(serie.getTipoImpresionId())
                        .hpum(serie.getHpum())
                        .becaPorcentaje(serie.getBecaPorcentaje())
                        .build());
    }

    @Override
    public BigDecimal calcularDeuda(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return getChequeraSerieByUniqueUseCase.getByUnique(facultadId, tipoChequeraId, chequeraSerieId)
                .map(serie -> {
                    var deuda = calculateDeudaUseCase.calculateDeudaExtended(new CalculateDeudaUseCase.SerieDeuda(
                            serie.getPersonaId(), serie.getDocumentoId(), serie.getFacultadId(),
                            serie.getTipoChequeraId(), serie.getChequeraSerieId(), serie.getLectivoId(),
                            serie.getAlternativaId(), serie.getChequeraId()));
                    return deuda == null || deuda.getDeuda() == null ? BigDecimal.ZERO : deuda.getDeuda();
                })
                .orElse(BigDecimal.ZERO);
    }

    @Override
    public Optional<String> findFacultadNombre(Integer facultadId) {
        return getFacultadByIdUseCase.getById(facultadId).map(facultad -> facultad.getNombre());
    }

    @Override
    public String findTipoChequeraNombre(Integer tipoChequeraId) {
        return getTipoChequeraByIdUseCase.getTipoChequeraById(tipoChequeraId)
                .map(tipoChequera -> tipoChequera.getNombre())
                .orElseThrow(() -> new IllegalStateException("Cannot find TipoChequera " + tipoChequeraId));
    }

    @Override
    public Optional<PersonaEstado> findPersona(BigDecimal personaId, Integer documentoId) {
        return getPersonaByUniqueUseCase.findOptionalByUnique(personaId, documentoId)
                .map(persona -> PersonaEstado.builder()
                        .apellido(persona.getApellido())
                        .nombre(persona.getNombre())
                        .build());
    }

    @Override
    public Optional<String> findLectivoNombre(Integer lectivoId) {
        return getLectivoByIdUseCase.getLectivoById(lectivoId).map(lectivo -> lectivo.getNombre());
    }

    @Override
    public Optional<String> findArancelTipoDescripcion(Integer arancelTipoId) {
        return getArancelTipoByIdUseCase.getArancelTipoById(arancelTipoId)
                .map(arancelTipo -> arancelTipo.getDescripcion());
    }

    @Override
    public List<CuotaPagoEstado> findCuotaPagos(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                                Integer alternativaId) {
        return chequeraFacadeUseCase.findAllCuotaPagosByChequera(facultadId, tipoChequeraId, chequeraSerieId,
                        alternativaId).stream()
                .map(cuota -> CuotaPagoEstado.builder()
                        .productoId(cuota.getProductoId())
                        .alternativaId(cuota.getAlternativaId())
                        .cuotaId(cuota.getCuotaId())
                        .mes(cuota.getMes())
                        .anho(cuota.getAnho())
                        .vencimiento1(cuota.getVencimiento1())
                        .importe1(cuota.getImporte1())
                        .pagado(cuota.getPagado())
                        .baja(cuota.getBaja())
                        .compensada(cuota.getCompensada())
                        .productoNombre(cuota.getProductoNombre())
                        .pagos(cuota.getPagos() == null ? List.of() : cuota.getPagos().stream()
                                .map(pago -> PagoEstado.builder()
                                        .orden(pago.getOrden())
                                        .fecha(pago.getFecha())
                                        .importe(pago.getImporte())
                                        .archivo(pago.getArchivo())
                                        .build())
                                .toList())
                        .build())
                .toList();
    }

    @Override
    public Optional<AlternativaEstado> findAlternativa(Integer facultadId, Integer tipoChequeraId,
                                                       Long chequeraSerieId, Integer productoId, Integer alternativaId) {
        return getChequeraAlternativaByUniqueUseCase.getChequeraAlternativaByUnique(facultadId, tipoChequeraId,
                        chequeraSerieId, productoId, alternativaId)
                .map(alternativa -> AlternativaEstado.builder()
                        .titulo(alternativa.getTitulo())
                        .cuotas(alternativa.getCuotas())
                        .build());
    }

    @Override
    public List<DebitoChequeraEstado> findDebitos(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return chequeraDebitoUseCase.findAllByChequera(facultadId, tipoChequeraId, chequeraSerieId).stream()
                .map(debito -> DebitoChequeraEstado.builder()
                        .productoId(debito.getProductoId())
                        .alternativaId(debito.getAlternativaId())
                        .cuotaId(debito.getCuotaId())
                        .debitoTipoId(debito.getDebitoTipoId())
                        .cbu(debito.getCbu())
                        .fechaVencimiento(debito.getFechaVencimiento())
                        .fechaEnvio(debito.getFechaEnvio())
                        .rechazado(debito.getRechazado())
                        .motivoRechazo(debito.getMotivoRechazo())
                        .build())
                .toList();
    }

    @Override
    public Optional<String> findDebitoTipoNombre(Integer debitoTipoId) {
        return getDebitoTipoByIdUseCase.getDebitoTipoById(debitoTipoId)
                .map(debitoTipo -> debitoTipo.getNombre());
    }

    @Override
    public Optional<HabilitacionTesoreriaEstado> findHabilitacion(Integer facultadId, BigDecimal personaId,
                                                                   Integer documentoId) {
        return findTesoreriaEstadoByUniqueUseCase.findByUnique(facultadId, personaId, documentoId)
                .map(estado -> HabilitacionTesoreriaEstado.builder()
                        .tesoreriaEstadoId(estado.getTesoreriaEstadoId())
                        .manual(estado.getManual())
                        .fechaTope(estado.getFechaTope())
                        .observaciones(estado.getObservaciones())
                        .build());
    }

    @Override
    public HabilitacionTesoreriaEstado saveHabilitacion(HabilitacionTesoreriaSolicitud solicitud) {
        try {
            var guardado = saveTesoreriaEstadoUseCase.save(solicitud.getFacultadId(), solicitud.getPersonaId(),
                    solicitud.getDocumentoId(), solicitud.getDeuda(), solicitud.getManual(),
                    solicitud.getObservaciones(), solicitud.getFechaTope());
            return HabilitacionTesoreriaEstado.builder()
                    .tesoreriaEstadoId(guardado.getTesoreriaEstadoId())
                    .manual(guardado.getManual())
                    .fechaTope(guardado.getFechaTope())
                    .observaciones(guardado.getObservaciones())
                    .build();
        } catch (RuntimeException e) {
            throw new TesoreriaEstadoGatewayException(e.getMessage());
        }
    }
}
