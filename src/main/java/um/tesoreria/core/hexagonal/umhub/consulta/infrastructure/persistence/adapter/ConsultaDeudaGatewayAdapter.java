package um.tesoreria.core.hexagonal.umhub.consulta.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetDeudaPersonaUseCase;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.model.ConsultaDeudaChequera;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.model.ConsultaDeudaTipo;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.model.ConsultaVencimiento;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.ports.out.ConsultaDeudaGateway;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class ConsultaDeudaGatewayAdapter implements ConsultaDeudaGateway {

    private final GetDeudaPersonaUseCase getDeudaPersonaUseCase;

    @Override
    public ConsultaDeudaTipo getDeuda(BigDecimal numeroDocumento, Integer documentoId, boolean extended) {
        var deuda = extended
                ? getDeudaPersonaUseCase.deudaByPersonaExtended(numeroDocumento, documentoId)
                : getDeudaPersonaUseCase.deudaByPersona(numeroDocumento, documentoId);
        if (deuda == null) {
            return null;
        }
        return ConsultaDeudaTipo.builder()
                .cuotas(deuda.getCuotas())
                .deuda(deuda.getDeuda())
                .deudas(deuda.getDeudas() == null ? null : deuda.getDeudas().stream()
                        .map(item -> ConsultaDeudaChequera.builder()
                                .personaId(item.getPersonaId())
                                .documentoId(item.getDocumentoId())
                                .facultadId(item.getFacultadId())
                                .facultad(item.getFacultad())
                                .tipochequeraId(item.getTipochequeraId())
                                .tipochequera(item.getTipochequera())
                                .chequeraserieId(item.getChequeraserieId())
                                .lectivoId(item.getLectivoId())
                                .lectivo(item.getLectivo())
                                .alternativaId(item.getAlternativaId())
                                .total(item.getTotal())
                                .deuda(item.getDeuda())
                                .cuotas(item.getCuotas())
                                .chequeraId(item.getChequeraId())
                                .vencimiento1(item.getVencimiento1())
                                .importe1(item.getImporte1())
                                .build())
                        .toList())
                .vencimientos(deuda.getVencimientos() == null ? null : deuda.getVencimientos().stream()
                        .map(item -> ConsultaVencimiento.builder()
                                .chequeraCuotaId(item.getChequeraCuotaId())
                                .mercadoPagoContextId(item.getMercadoPagoContextId())
                                .producto(item.getProducto())
                                .periodo(item.getPeriodo())
                                .vencimiento(item.getVencimiento())
                                .importe(item.getImporte())
                                .initPoint(item.getInitPoint())
                                .build())
                        .toList())
                .build();
    }

}
