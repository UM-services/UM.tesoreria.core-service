package um.tesoreria.core.hexagonal.chequera.envio.auditoria.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.envio.application.exception.EnvioException;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.model.AuditoriaEnvio;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.model.AuditoriaEnvioFiltro;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.ports.in.ConsultarAuditoriaEnvioUseCase;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.ports.out.AuditoriaEnvioReader;

import java.util.List;

/** Auditoría de envíos por documento: delega la lectura y valida el filtro. */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuditoriaEnvioService implements ConsultarAuditoriaEnvioUseCase {

    private final AuditoriaEnvioReader reader;

    @Override
    @Transactional(readOnly = true)
    public List<AuditoriaEnvio> consultar(AuditoriaEnvioFiltro filtro) {
        log.debug("\n\nProcessing AuditoriaEnvioService.consultar {}\n\n", filtro);
        if (filtro == null || filtro.personaId() == null) {
            throw new EnvioException("ENVIO_FILTRO_INVALIDO", "El documento es obligatorio");
        }
        return reader.findAll(filtro);
    }

}
