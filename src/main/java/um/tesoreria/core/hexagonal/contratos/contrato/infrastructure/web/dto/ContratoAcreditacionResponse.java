package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoAcreditacion;

public record ContratoAcreditacionResponse(
        OffsetDateTime referencia,
        Integer envio,
        Integer anho,
        Integer mes,
        List<Aceptado> aceptados,
        List<Rechazo> rechazos,
        BigDecimal total,
        int cantidad) {

    public record Aceptado(Long uniqueId, BigDecimal personaId, Integer documentoId, String apellidoNombre,
                           long numBeneficiario, String cuil, String cbu, BigDecimal importe,
                           String cbuPersistido) {
    }

    public record Rechazo(Long uniqueId, BigDecimal personaId, Integer documentoId, String apellidoNombre,
                          String motivo) {
    }

    public static ContratoAcreditacionResponse of(ContratoAcreditacion a) {
        return new ContratoAcreditacionResponse(a.referencia(), a.envio(), a.anho(), a.mes(),
                a.aceptados().stream().map(x -> new Aceptado(x.uniqueId(), x.personaId(), x.documentoId(),
                        x.apellidoNombre(), x.numBeneficiario(), x.cuil(), x.cbu(), x.importe(),
                        x.cbuPersistido())).toList(),
                a.rechazos().stream().map(x -> new Rechazo(x.uniqueId(), x.personaId(), x.documentoId(),
                        x.apellidoNombre(), x.motivo())).toList(),
                a.total(), a.cantidad());
    }
}
