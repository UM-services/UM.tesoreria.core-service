package um.tesoreria.core.hexagonal.umhub.consulta.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.model.ConsultaDomicilio;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.model.ConsultaDomicilioDatos;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.model.ConsultaPersona;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.model.ConsultaPersonaDatos;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.model.TipoDocumentoConsulta;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.ports.in.GetConsultaPersonaUseCase;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.ports.out.ConsultaPersonaGateway;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.ports.out.UbicacionNombrePort;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Resuelve la identidad de una persona a partir del numero de documento (sin tipo).
 * Regla de colision: un mismo numero puede estar registrado bajo varios tipos
 * (LE/LC comparten numero con DNI). Se toma como primaria la fila de menor
 * documentoId; si otras filas del numero tienen nombre o apellido distintos
 * (colision fortuita entre personas diferentes) se excluyen y solo se expone la primaria.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class GetConsultaPersonaUseCaseImpl implements GetConsultaPersonaUseCase {

    private final ConsultaPersonaGateway consultaPersonaGateway;
    private final UbicacionNombrePort ubicacionNombrePort;

    @Override
    public Optional<ConsultaPersona> findByNumeroDocumento(BigDecimal numeroDocumento) {
        List<ConsultaPersonaDatos> filas = consultaPersonaGateway.findByNumeroDocumento(numeroDocumento);
        if (filas.isEmpty()) {
            return Optional.empty();
        }

        ConsultaPersonaDatos primaria = filas.getFirst();
        List<ConsultaPersonaDatos> mismoTitular = filas.stream()
                .filter(fila -> mismaIdentidad(primaria, fila))
                .toList();
        if (mismoTitular.size() < filas.size()) {
            log.warn("Numero de documento {} tiene filas con titulares divergentes: "
                    + "se expone solo la identidad primaria (documentoId {})",
                    numeroDocumento, primaria.getDocumentoId());
        }

        return Optional.of(ConsultaPersona.builder()
                .numeroDocumento(primaria.getPersonaId())
                .nombre(primaria.getNombre())
                .apellido(primaria.getApellido())
                .sexo(primaria.getSexo())
                .numeroPrefijo(primaria.getNumeroPrefijo())
                .numeroPosfijo(primaria.getNumeroPosfijo())
                .documentos(mismoTitular.stream()
                        .map(fila -> TipoDocumentoConsulta.builder()
                                .documentoId(fila.getDocumentoId())
                                .nombre(resolverNombreDocumento(fila.getDocumentoId()))
                                .build())
                        .toList())
                .domicilio(consultaPersonaGateway.findDomicilioByPersonaId(numeroDocumento)
                        .map(this::toConsultaDomicilio)
                        .orElse(null))
                .build());
    }

    private boolean mismaIdentidad(ConsultaPersonaDatos a, ConsultaPersonaDatos b) {
        return normalizado(a.getApellido()).equals(normalizado(b.getApellido()))
                && normalizado(a.getNombre()).equals(normalizado(b.getNombre()));
    }

    private String normalizado(String valor) {
        return valor == null ? "" : valor.trim().toLowerCase();
    }

    private String resolverNombreDocumento(Integer documentoId) {
        try {
            return consultaPersonaGateway.findDocumentoNombre(documentoId);
        } catch (RuntimeException e) {
            log.debug("No se pudo resolver el nombre del tipo de documento {}", documentoId);
            return null;
        }
    }

    private ConsultaDomicilio toConsultaDomicilio(ConsultaDomicilioDatos domicilio) {
        return ConsultaDomicilio.builder()
                .calle(domicilio.getCalle())
                .puerta(domicilio.getPuerta())
                .piso(domicilio.getPiso())
                .dpto(domicilio.getDpto())
                .codigoPostal(domicilio.getCodigoPostal())
                .provinciaId(domicilio.getProvinciaId())
                .provinciaNombre(resolverNombreProvincia(domicilio))
                .localidadId(domicilio.getLocalidadId())
                .localidadNombre(resolverNombreLocalidad(domicilio))
                .telefono(domicilio.getTelefono())
                .movil(domicilio.getMovil())
                .emailPersonal(domicilio.getEmailPersonal())
                .emailInstitucional(domicilio.getEmailInstitucional())
                .build();
    }

    private String resolverNombreProvincia(ConsultaDomicilioDatos domicilio) {
        if (domicilio.getFacultadId() == null || domicilio.getProvinciaId() == null) {
            return null;
        }
        try {
            return ubicacionNombrePort.findProvinciaNombre(domicilio.getFacultadId(), domicilio.getProvinciaId())
                    .orElse(null);
        } catch (RuntimeException e) {
            log.debug("No se pudo resolver la provincia facultad={} provincia={}",
                    domicilio.getFacultadId(), domicilio.getProvinciaId());
            return null;
        }
    }

    private String resolverNombreLocalidad(ConsultaDomicilioDatos domicilio) {
        if (domicilio.getFacultadId() == null || domicilio.getProvinciaId() == null
                || domicilio.getLocalidadId() == null) {
            return null;
        }
        try {
            return ubicacionNombrePort
                    .findLocalidadNombre(domicilio.getFacultadId(), domicilio.getProvinciaId(),
                            domicilio.getLocalidadId())
                    .orElse(null);
        } catch (RuntimeException e) {
            log.debug("No se pudo resolver la localidad facultad={} provincia={} localidad={}",
                    domicilio.getFacultadId(), domicilio.getProvinciaId(), domicilio.getLocalidadId());
            return null;
        }
    }
}
