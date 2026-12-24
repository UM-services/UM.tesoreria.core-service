package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.baja.domain.ports.in.BajaConsultaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.FindCuotaKeysBySeriesUseCase;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.in.FindSeriesConBorradorAbiertoUseCase;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaContextoMercadoPago;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out.PoliticaArancelariaProcesoGateway;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.in.ActualizarContextosMercadoPagoPoliticaUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetPersonasByNumeroUseCase;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class PoliticaArancelariaProcesoGatewayAdapter implements PoliticaArancelariaProcesoGateway {

    private final GetPersonasByNumeroUseCase getPersonasByNumeroUseCase;
    private final FindCuotaKeysBySeriesUseCase findCuotaKeysBySeriesUseCase;
    private final BajaConsultaUseCase bajaConsultaUseCase;
    private final FindSeriesConBorradorAbiertoUseCase findSeriesConBorradorAbiertoUseCase;
    private final ActualizarContextosMercadoPagoPoliticaUseCase actualizarContextosUseCase;

    @Override
    public List<Integer> findDocumentosPorPersona(BigDecimal personaId) {
        return getPersonasByNumeroUseCase.findAllByNumeroDocumento(personaId).stream()
                .map(persona -> persona.getDocumentoId())
                .filter(documento -> documento != null)
                .distinct()
                .toList();
    }

    @Override
    public Set<String> findCuotaKeysBySeries(Integer facultadId, Integer tipoChequeraId,
                                             List<Long> chequeraSerieIds) {
        return findCuotaKeysBySeriesUseCase.findCuotaKeysBySeries(facultadId, tipoChequeraId,
                chequeraSerieIds);
    }

    @Override
    public Set<Long> findChequeraIdsConBaja(List<Long> chequeraIds) {
        if (chequeraIds == null || chequeraIds.isEmpty()) {
            return Set.of();
        }
        return bajaConsultaUseCase.findAllResumenByChequeraIdIn(chequeraIds).stream()
                .map(resumen -> resumen.chequeraId())
                .filter(chequeraId -> chequeraId != null)
                .collect(Collectors.toSet());
    }

    @Override
    public boolean tieneBaja(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return bajaConsultaUseCase.findDatosByUnique(facultadId, tipoChequeraId, chequeraSerieId).isPresent();
    }

    @Override
    public Set<Long> findSeriesConBorradorAbierto(Integer facultadId, Collection<Long> chequeraSerieIds) {
        return findSeriesConBorradorAbiertoUseCase.findSeriesConBorradorAbierto(facultadId, chequeraSerieIds);
    }

    @Override
    public Set<Long> marcarContextosPendientes(List<Long> chequeraCuotaIds) {
        return actualizarContextosUseCase.marcarActivosPendientes(chequeraCuotaIds);
    }

    @Override
    public void guardarContextosPendientes(List<PoliticaArancelariaContextoMercadoPago> contextos) {
        if (contextos == null || contextos.isEmpty()) {
            return;
        }
        actualizarContextosUseCase.guardarPendientes(contextos.stream()
                .map(contexto -> new ActualizarContextosMercadoPagoPoliticaUseCase.Solicitud(
                        contexto.getChequeraCuotaId(), contexto.getFechaVencimiento(), contexto.getImporte()))
                .toList());
    }
}
