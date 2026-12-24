package um.tesoreria.core.hexagonal.personas.persona.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.CalculateDeudaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.FindCuotasDeudaPersonaUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaChequeraSerie;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaCuotaDeudaPersona;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaDeudaChequera;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.out.PersonaDeudaGateway;

import java.util.List;

@Component
@RequiredArgsConstructor
public class PersonaDeudaGatewayAdapter implements PersonaDeudaGateway {

    private final CalculateDeudaUseCase calculateDeudaUseCase;
    private final FindCuotasDeudaPersonaUseCase findCuotasDeudaPersonaUseCase;

    @Override
    public PersonaDeudaChequera calcularDeuda(PersonaChequeraSerie serie, boolean extended) {
        var serieDeuda = new CalculateDeudaUseCase.SerieDeuda(serie.getPersonaId(), serie.getDocumentoId(),
                serie.getFacultadId(), serie.getTipoChequeraId(), serie.getChequeraSerieId(), serie.getLectivoId(),
                serie.getAlternativaId(), serie.getChequeraId());
        var deuda = extended ? calculateDeudaUseCase.calculateDeudaExtended(serieDeuda)
                : calculateDeudaUseCase.calculateDeuda(serieDeuda);
        if (deuda == null) {
            return null;
        }
        return PersonaDeudaChequera.builder()
                .personaId(deuda.getPersonaId())
                .documentoId(deuda.getDocumentoId())
                .facultadId(deuda.getFacultadId())
                .facultad(deuda.getFacultad())
                .tipochequeraId(deuda.getTipochequeraId())
                .tipochequera(deuda.getTipochequera())
                .chequeraserieId(deuda.getChequeraserieId())
                .lectivoId(deuda.getLectivoId())
                .lectivo(deuda.getLectivo())
                .alternativaId(deuda.getAlternativaId())
                .total(deuda.getTotal())
                .deuda(deuda.getDeuda())
                .cuotas(deuda.getCuotas())
                .chequeraId(deuda.getChequeraId())
                .vencimiento1(deuda.getVencimiento1())
                .importe1(deuda.getImporte1())
                .build();
    }

    @Override
    public List<PersonaCuotaDeudaPersona> findCuotasDeuda(Integer facultadId, Integer tipoChequeraId,
                                                          List<Long> chequeraSerieIds) {
        return findCuotasDeudaPersonaUseCase
                .findByFacultadIdAndTipoChequeraIdAndChequeraSerieIds(facultadId, tipoChequeraId, chequeraSerieIds)
                .stream()
                .map(cuota -> PersonaCuotaDeudaPersona.builder()
                        .chequeraCuotaId(cuota.getChequeraCuotaId())
                        .facultadId(cuota.getFacultadId())
                        .tipoChequeraId(cuota.getTipoChequeraId())
                        .chequeraSerieId(cuota.getChequeraSerieId())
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
                        .build())
                .toList();
    }

}
