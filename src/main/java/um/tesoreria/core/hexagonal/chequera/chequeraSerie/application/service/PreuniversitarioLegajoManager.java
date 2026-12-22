package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.LegajoPreuniversitario;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.PreuniversitarioChequeraGateway;

@Component
@Slf4j
@RequiredArgsConstructor
class PreuniversitarioLegajoManager {

    private final PreuniversitarioChequeraGateway gateway;

    LegajoPreuniversitario findOrCreate(PreuniversitarioChequeraContext context) {
        return gateway.ensureLegajo(context.facultadId(), context.personaId(), context.documentoId(),
                context.lectivoId(), context.geograficaId());
    }
}
