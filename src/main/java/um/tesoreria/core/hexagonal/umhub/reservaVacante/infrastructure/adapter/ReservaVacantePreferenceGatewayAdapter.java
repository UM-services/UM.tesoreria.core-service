package um.tesoreria.core.hexagonal.umhub.reservaVacante.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.in.CreateReservaVacanteContextUseCase;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.in.SendReservaVacantePreferenceUseCase;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.ReservaVacante;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.ports.out.ReservaVacantePreferenceGateway;

@Component
@RequiredArgsConstructor
public class ReservaVacantePreferenceGatewayAdapter implements ReservaVacantePreferenceGateway {

    private final CreateReservaVacanteContextUseCase createReservaVacanteContextUseCase;
    private final SendReservaVacantePreferenceUseCase sendReservaVacantePreferenceUseCase;

    @Override
    public Long createContext(ReservaVacante reservaVacante) {
        return createReservaVacanteContextUseCase.create(reservaVacante.getReservaVacanteId(),
                reservaVacante.getVencimiento(), reservaVacante.getImporte());
    }

    @Override
    public void createPreference(Long mercadoPagoContextId, ReservaVacante reservaVacante) {
        sendReservaVacantePreferenceUseCase.send(mercadoPagoContextId, toPayload(reservaVacante));
    }

    private ReservaVacantePreferenciaPayload toPayload(ReservaVacante reserva) {
        if (reserva == null) {
            return null;
        }
        var campanha = reserva.getCampanha() == null ? null : new ReservaVacantePreferenciaPayload.CampanhaPreferenciaPayload(
                reserva.getCampanha().getCampanhaId(),
                reserva.getCampanha().getNombre(),
                reserva.getCampanha().getActiva(),
                reserva.getCampanha().getValorReserva(),
                reserva.getCampanha().getCreated());
        var persona = reserva.getPersona() == null ? null : new ReservaVacantePreferenciaPayload.PersonaPreferenciaPayload(
                reserva.getPersona().getUniqueId(),
                reserva.getPersona().getPersonaId(),
                reserva.getPersona().getDocumentoId(),
                reserva.getPersona().getApellido(),
                reserva.getPersona().getNombre(),
                reserva.getPersona().getSexo(),
                reserva.getPersona().getPrimero(),
                reserva.getPersona().getCuit(),
                reserva.getPersona().getCbu(),
                reserva.getPersona().getPassword(),
                reserva.getPersona().getHpum(),
                reserva.getPersona().getNumeroPrefijo(),
                reserva.getPersona().getNumeroPosfijo(),
                reserva.getPersona().getGuaraniPersona());
        var domicilio = reserva.getDomicilio() == null ? null : new ReservaVacantePreferenciaPayload.DomicilioPreferenciaPayload(
                reserva.getDomicilio().getDomicilioId(),
                reserva.getDomicilio().getPersonaId(),
                reserva.getDomicilio().getDocumentoId(),
                reserva.getDomicilio().getFecha(),
                reserva.getDomicilio().getCalle(),
                reserva.getDomicilio().getPuerta(),
                reserva.getDomicilio().getPiso(),
                reserva.getDomicilio().getDpto(),
                reserva.getDomicilio().getTelefono(),
                reserva.getDomicilio().getMovil(),
                reserva.getDomicilio().getObservaciones(),
                reserva.getDomicilio().getCodigoPostal(),
                reserva.getDomicilio().getFacultadId(),
                reserva.getDomicilio().getProvinciaId(),
                reserva.getDomicilio().getLocalidadId(),
                reserva.getDomicilio().getEmailPersonal(),
                reserva.getDomicilio().getEmailInstitucional(),
                reserva.getDomicilio().getLaboral(),
                reserva.getDomicilio().getEmailPagador());
        return new ReservaVacantePreferenciaPayload(
                reserva.getReservaVacanteId(),
                reserva.getPersonaUniqueId(),
                reserva.getCampanhaId(),
                reserva.getEstado(),
                reserva.getImporte(),
                reserva.getVencimiento(),
                reserva.getNotificacionPago(),
                campanha,
                persona,
                domicilio,
                reserva.getCreated(),
                reserva.getUpdated());
    }
}
