package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.PreuniversitarioChequeraData;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.PreuniversitarioChequeraGateway;

import java.time.OffsetDateTime;
import java.util.Optional;

@Component
@Slf4j
@RequiredArgsConstructor
class PreuniversitarioDataResolver {

    private final PreuniversitarioChequeraGateway gateway;

    Optional<PreuniversitarioChequeraContext> resolve(PreuniversitarioChequeraData data) {
        int lectivoId = gateway.findLectivoIdActual(OffsetDateTime.now())
                .orElseThrow(() -> new IllegalStateException("No hay lectivo para la fecha actual"));
        Long build = gateway.findLastBuildVersion();

        int tipoChequeraId;
        try {
            tipoChequeraId = gateway.findTipoChequeraIdByPropuestaAndLectivo(data.propuesta(), lectivoId)
                    .orElseThrow(() -> new IllegalStateException("tipo de chequera no encontrado"));
        } catch (RuntimeException exception) {
            log.error("No se encontró el tipo de chequera: {}", exception.getMessage());
            return Optional.empty();
        }

        int facultadId;
        try {
            facultadId = gateway.findFacultadIdByGuaraniResponsableAcademica(data.responsableAcademica())
                    .orElseThrow(() -> new IllegalStateException("facultad no encontrada"));
        } catch (RuntimeException exception) {
            log.error("No se encontró la facultad: {}", exception.getMessage());
            return Optional.empty();
        }

        int geograficaId;
        try {
            geograficaId = gateway.findGeograficaIdByUbicacion(data.ubicacion())
                    .orElseThrow(() -> new IllegalStateException("geográfica no encontrada"));
        } catch (RuntimeException exception) {
            log.error("No se encontró la geográfica: {}", exception.getMessage());
            return Optional.empty();
        }

        return Optional.of(new PreuniversitarioChequeraContext(
                lectivoId,
                tipoChequeraId,
                facultadId,
                geograficaId,
                data.personaId(),
                data.documentoId(),
                build));
    }
}
