package um.tesoreria.core.hexagonal.guarani.alumnoGuarani.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.guarani.alumnoGuarani.domain.model.AlumnoGuarani;
import um.tesoreria.core.hexagonal.guarani.alumnoGuarani.domain.model.PreuniversitarioSolicitud;
import um.tesoreria.core.hexagonal.guarani.alumnoGuarani.domain.ports.in.CreatePreuniversitarioUseCase;
import um.tesoreria.core.hexagonal.guarani.alumnoGuarani.domain.ports.out.PreuniversitarioGateway;

@Component
@Slf4j
@RequiredArgsConstructor
public class CreatePreuniversitarioUseCaseImpl implements CreatePreuniversitarioUseCase {

    private final PreuniversitarioGateway gateway;

    @Override
    public AlumnoGuarani createPreuniversitario(PreuniversitarioSolicitud solicitud) {
        log.debug("\n\nProcessing CreatePreuniversitarioUseCaseImpl.createPreuniversitario\n\n");
        AlumnoGuarani alumno = solicitud.alumnoGuarani();
        log.debug("\n\nGeneración de chequera\n\n");
        var chequeraSerie = gateway.crearChequera(alumno.getPropuesta(), solicitud.responsableAcademica(),
                alumno.getUbicacion(), solicitud.personaId(), solicitud.documentoId());
        if (chequeraSerie == null) {
            log.info("\n\nChequera serie nula\n\n");
            return alumno;
        }
        // si la chequera ya existía no la envío
        if (!Boolean.TRUE.equals(chequeraSerie.justCreated())) {
            return alumno;
        }

        log.debug("\n\nEnvío de chequera\n\n");
        var result = gateway.enviarChequera(chequeraSerie.facultadId(), chequeraSerie.tipoChequeraId(),
                chequeraSerie.chequeraSerieId(), chequeraSerie.alternativaId());
        log.info("\n\nResult -> {}", result);
        return alumno;
    }

}
