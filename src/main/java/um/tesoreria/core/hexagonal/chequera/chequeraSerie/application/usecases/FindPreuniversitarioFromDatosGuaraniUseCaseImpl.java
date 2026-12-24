package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.usecases;

import java.math.BigDecimal;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.FindPreuniversitarioFromDatosGuaraniUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieSpecialQueriesUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.PreuniversitarioChequeraGateway;

@Component
@RequiredArgsConstructor
@Slf4j
public class FindPreuniversitarioFromDatosGuaraniUseCaseImpl
        implements FindPreuniversitarioFromDatosGuaraniUseCase {

    private final PreuniversitarioChequeraGateway gateway;
    private final GetChequeraSerieSpecialQueriesUseCase getChequeraSerieUseCase;

    @Override
    public Optional<ChequeraSerie> find(BigDecimal nroDocumento, Integer tipoDocumento, Integer ubicacion,
                                        Integer responsableAcademica, Integer lectivoId) {
        log.debug("FindPreuniversitarioFromDatosGuarani.start nroDocumento={}, tipoDocumento={}, ubicacion={}, "
                        + "responsableAcademica={}, lectivoId={}",
                nroDocumento, tipoDocumento, ubicacion, responsableAcademica, lectivoId);

        try {
            log.debug("Buscando documento para tipoDocumento={}", tipoDocumento);
            var documentoId = gateway.findDocumentoIdByGuaraniTipoDocumento(tipoDocumento);
            if (documentoId.isEmpty()) {
                log.warn("No se encontró documento para tipoDocumento={}", tipoDocumento);
                return Optional.empty();
            }
            log.debug("Documento encontrado documentoId={}", documentoId.get());

            log.debug("Buscando ubicación para ubicacion={}", ubicacion);
            var geograficaId = gateway.findGeograficaIdByUbicacion(ubicacion);
            if (geograficaId.isEmpty()) {
                log.warn("No se encontró ubicación para ubicacion={}", ubicacion);
                return Optional.empty();
            }
            log.debug("Ubicación encontrada ubicacion={}, geograficaId={}", ubicacion, geograficaId.get());

            log.debug("Buscando facultad para responsableAcademica={}", responsableAcademica);
            var facultadId = gateway.findFacultadIdByGuaraniResponsableAcademica(responsableAcademica);
            if (facultadId.isEmpty()) {
                log.warn("No se encontró facultad para responsableAcademica={}", responsableAcademica);
                return Optional.empty();
            }
            log.debug("Facultad encontrada facultadId={}", facultadId.get());

            log.debug("Buscando chequera preuniversitaria con nroDocumento={}, documentoId={}, facultadId={}, "
                            + "lectivoId={}, geograficaId={}",
                    nroDocumento, documentoId.get(), facultadId.get(), lectivoId, geograficaId.get());
            var resultado = getChequeraSerieUseCase
                    .findPreuniversitarioByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(
                            nroDocumento,
                            documentoId.get(),
                            facultadId.get(),
                            lectivoId,
                            geograficaId.get());

            if (resultado.isPresent()) {
                log.debug("Chequera preuniversitaria encontrada");
            } else {
                log.warn("No se encontró chequera preuniversitaria para los parámetros indicados");
            }
            return resultado;
        } catch (RuntimeException exception) {
            log.error("Error en FindPreuniversitarioFromDatosGuarani.find con nroDocumento={}, tipoDocumento={}, "
                            + "ubicacion={}, responsableAcademica={}, lectivoId={}",
                    nroDocumento, tipoDocumento, ubicacion, responsableAcademica, lectivoId, exception);
            throw exception;
        }
    }
}
