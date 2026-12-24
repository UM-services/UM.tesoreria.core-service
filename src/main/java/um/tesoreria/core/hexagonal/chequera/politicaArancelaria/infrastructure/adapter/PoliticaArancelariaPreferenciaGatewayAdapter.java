package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaConsistencia;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaEstadoConsistencia;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out.PoliticaArancelariaPreferenciaGateway;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.in.VerificarConsistenciaCuotaUseCase;

@Component
@RequiredArgsConstructor
public class PoliticaArancelariaPreferenciaGatewayAdapter implements PoliticaArancelariaPreferenciaGateway {

    private final VerificarConsistenciaCuotaUseCase verificarConsistenciaCuotaUseCase;

    @Override
    public PoliticaArancelariaConsistencia verificar(Long chequeraCuotaId, boolean dryRun) {
        var resultado = verificarConsistenciaCuotaUseCase.verificar(chequeraCuotaId, dryRun, false);
        return PoliticaArancelariaConsistencia.builder()
                .chequeraCuotaId(resultado.getChequeraCuotaId())
                .cuotaKey(resultado.getCuotaKey())
                .mercadoPagoContextId(resultado.getMercadoPagoContextId())
                .preferenceId(resultado.getPreferenceId())
                .initPoint(resultado.getInitPoint())
                .consistente(resultado.isConsistente())
                .actualizado(resultado.isActualizado())
                .dryRun(resultado.isDryRun())
                .contextosActivos(resultado.getContextosActivos())
                .estado(resultado.getEstado() == null ? null
                        : PoliticaArancelariaEstadoConsistencia.valueOf(resultado.getEstado().name()))
                .fechaVencimientoAntes(resultado.getFechaVencimientoAntes())
                .fechaVencimientoDespues(resultado.getFechaVencimientoDespues())
                .importeAntes(resultado.getImporteAntes())
                .importeDespues(resultado.getImporteDespues())
                .error(resultado.getError())
                .build();
    }
}
