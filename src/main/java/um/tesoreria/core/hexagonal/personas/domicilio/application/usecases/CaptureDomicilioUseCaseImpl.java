package um.tesoreria.core.hexagonal.personas.domicilio.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.model.Domicilio;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in.CaptureDomicilioUseCase;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.out.DomicilioExternoGateway;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.out.DomicilioFacultadGateway;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.out.DomicilioRepository;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.out.UbicacionDomicilioPort;

import java.math.BigDecimal;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class CaptureDomicilioUseCaseImpl implements CaptureDomicilioUseCase {

    private static final Integer DEFAULT_PROVINCIA_ID = 1;
    private static final Integer DEFAULT_LOCALIDAD_ID = 1;

    private final DomicilioRepository repository;
    private final DomicilioFacultadGateway facultadGateway;
    private final DomicilioExternoGateway externoGateway;
    private final UbicacionDomicilioPort ubicacionDomicilioPort;

    @Override
    public Integer capture(BigDecimal personaId, Integer documentoId) {
        log.info("CAPTURE[usecase] -> inicio personaId={}, documentoId={}", personaId, documentoId);
        for (var facultad : facultadGateway.findFacultades()) {
            log.info("CAPTURE[usecase] -> facultadId={}, apiserver={}", facultad.facultadId(), facultad.apiserver());
            if (facultad.apiserver() == null || facultad.apiserver().isEmpty()) {
                log.warn("CAPTURE[usecase] -> facultadId={} sin apiserver, se omite", facultad.facultadId());
                continue;
            }

            Domicilio domicilio = null;
            try {
                Optional<Domicilio> entity = externoGateway.findByUnique(
                        facultad.facultadId(), personaId, documentoId);
                log.info("CAPTURE[usecase] -> dato EXTERNO leído (facultadId={}): {}",
                        facultad.facultadId(),
                        entity.isEmpty() ? "NULL (body vacío)" : entity.get());
                domicilio = entity.orElse(null);
                if (domicilio == null) {
                    // El legacy fallaba al mapear un body vacío y continuaba con la siguiente facultad.
                    log.warn("CAPTURE[usecase] -> facultadId={} devolvió body vacío, se continúa",
                            facultad.facultadId());
                    continue;
                }
                log.info("CAPTURE[usecase] -> EXTERNO mapeado a dominio: {}", domicilio);
            } catch (Exception e) {
                log.error("CAPTURE[usecase] -> FALLO lectura externa facultadId={}, personaId={}, documentoId={}",
                        facultad.facultadId(), personaId, documentoId, e);
                continue;
            }

            if (!esCapturable(domicilio)) {
                log.warn("CAPTURE[usecase] -> facultadId={} devolvió datos sin correos (vacíos), se continúa con la siguiente facultad",
                        facultad.facultadId());
                continue;
            }

            Domicilio finalDomicilio = domicilio;
            repository.findByUnique(personaId, documentoId).ifPresentOrElse(existing -> {
                log.info("CAPTURE[usecase] -> LOCAL EXISTENTE (domicilioId={}) se actualizará con el dato externo: {}",
                        existing.getDomicilioId(), existing);
                finalDomicilio.setDomicilioId(existing.getDomicilioId());
                finalDomicilio.setPersonaId(existing.getPersonaId());
                finalDomicilio.setDocumentoId(existing.getDocumentoId());
            }, () -> log.info("CAPTURE[usecase] -> sin registro local, se dará de ALTA"));

            if (domicilio.getProvinciaId() == null || domicilio.getProvinciaId() == 0) {
                log.warn("CAPTURE[usecase] -> provinciaId vacío en dato externo, se aplica default {}", DEFAULT_PROVINCIA_ID);
                domicilio.setProvinciaId(DEFAULT_PROVINCIA_ID);
            }
            if (domicilio.getLocalidadId() == null || domicilio.getLocalidadId() == 0) {
                log.warn("CAPTURE[usecase] -> localidadId vacío en dato externo, se aplican defaults provinciaId={}, localidadId={}",
                        DEFAULT_PROVINCIA_ID, DEFAULT_LOCALIDAD_ID);
                domicilio.setProvinciaId(DEFAULT_PROVINCIA_ID);
                domicilio.setLocalidadId(DEFAULT_LOCALIDAD_ID);
            }

            domicilio.setFacultadId(facultad.facultadId());
            log.info("CAPTURE[usecase] -> a persistir ({}): {}",
                    domicilio.getDomicilioId() == null ? "INSERT" : "MERGE/UPDATE",
                    domicilio);
            sincronizeProvinciaAndLocalidad(domicilio);

            repository.create(domicilio);
            log.info("CAPTURE[usecase] -> capturado por facultadId={}", facultad.facultadId());
            return facultad.facultadId();
        }
        log.warn("CAPTURE[usecase] -> ninguna facultad devolvió datos capturables (con correos), retorno 0");
        return 0;
    }

    private boolean esCapturable(Domicilio domicilio) {
        boolean conEmailPersonal = domicilio.getEmailPersonal() != null && !domicilio.getEmailPersonal().isBlank();
        boolean conEmailInstitucional = domicilio.getEmailInstitucional() != null && !domicilio.getEmailInstitucional().isBlank();
        return conEmailPersonal || conEmailInstitucional;
    }

    private void sincronizeProvinciaAndLocalidad(Domicilio domicilio) {
        if (domicilio.getProvinciaId() == null) {
            log.warn("CAPTURE[usecase] -> sincronizeProvinciaAndLocalidad omitido: provinciaId null");
            return;
        }
        ubicacionDomicilioPort.sincronizarProvinciaYLocalidad(
                domicilio.getFacultadId(), domicilio.getProvinciaId(), domicilio.getLocalidadId());
    }
}
