package um.tesoreria.core.hexagonal.umhub.consulta.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.model.ConsultaDeuda;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.model.ConsultaDeudaChequera;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.model.ConsultaDeudaTipo;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.model.ConsultaPersona;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.model.ConsultaVencimiento;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.model.TipoDocumentoConsulta;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.ports.in.GetConsultaDeudaUseCase;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.ports.in.GetConsultaPersonaUseCase;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.ports.out.ConsultaDeudaGateway;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Deuda agregada por numero de documento: recorre todos los tipos registrados bajo el
 * numero (mismo titular, resuelto por GetConsultaPersonaUseCase) y fusiona los
 * resultados del caso de uso existente de personas.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class GetConsultaDeudaUseCaseImpl implements GetConsultaDeudaUseCase {

    private final GetConsultaPersonaUseCase getConsultaPersonaUseCase;
    private final ConsultaDeudaGateway deudaGateway;

    @Override
    public Optional<ConsultaDeuda> findByNumeroDocumento(BigDecimal numeroDocumento, boolean extended) {
        Optional<ConsultaPersona> persona = getConsultaPersonaUseCase.findByNumeroDocumento(numeroDocumento);
        if (persona.isEmpty()) {
            return Optional.empty();
        }

        int cuotas = 0;
        BigDecimal deudaTotal = BigDecimal.ZERO;
        List<ConsultaDeudaChequera> deudas = new ArrayList<>();
        List<ConsultaVencimiento> vencimientos = new ArrayList<>();

        for (TipoDocumentoConsulta tipo : persona.get().getDocumentos()) {
            ConsultaDeudaTipo deudaTipo = deudaGateway.getDeuda(numeroDocumento, tipo.getDocumentoId(), extended);
            if (deudaTipo == null) {
                continue;
            }
            if (deudaTipo.getCuotas() != null) {
                cuotas += deudaTipo.getCuotas();
            }
            if (deudaTipo.getDeuda() != null) {
                deudaTotal = deudaTotal.add(deudaTipo.getDeuda());
            }
            if (deudaTipo.getDeudas() != null) {
                deudas.addAll(deudaTipo.getDeudas());
            }
            if (deudaTipo.getVencimientos() != null) {
                vencimientos.addAll(deudaTipo.getVencimientos());
            }
        }

        return Optional.of(ConsultaDeuda.builder()
                .numeroDocumento(numeroDocumento)
                .cuotas(cuotas)
                .deuda(deudaTotal.setScale(2, RoundingMode.HALF_UP))
                .deudas(deudas)
                .vencimientos(vencimientos)
                .build());
    }
}
