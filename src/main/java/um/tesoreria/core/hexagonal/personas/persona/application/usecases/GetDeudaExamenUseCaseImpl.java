package um.tesoreria.core.hexagonal.personas.persona.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.DeudaExamen;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaChequeraSerie;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaEstadoTesoreria;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetDeudaExamenUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.out.PersonaChequeraGateway;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.out.PersonaCuotaGateway;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.out.PersonaReferenciaGateway;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class GetDeudaExamenUseCaseImpl implements GetDeudaExamenUseCase {

    private static final Integer PRODUCTO_MATRICULA = 2;
    private static final Integer PRODUCTO_ARANCEL = 3;

    private final PersonaChequeraGateway chequeraGateway;
    private final PersonaCuotaGateway cuotaGateway;
    private final PersonaReferenciaGateway referenciaGateway;

    @Override
    public DeudaExamen getDeudaExamenByFacultadAndPersona(Integer facultadId, BigDecimal personaId,
                                                         Integer documentoId, OffsetDateTime fechaExamen) {
        log.debug("Processing GetDeudaExamenUseCaseImpl.getDeudaExamenByFacultadAndPersona");
        var lectivo = referenciaGateway.findLectivoByFecha(OffsetDateTime.now());
        PersonaEstadoTesoreria tesoreriaEstado = referenciaGateway
                .findTesoreriaEstado(facultadId, personaId, documentoId)
                .orElseGet(() -> PersonaEstadoTesoreria.builder()
                        .tesoreriaEstadoId(0L)
                        .fechaTope(OffsetDateTime.now().plusHours(-7))
                        .build());
        log.debug("Tesoreria estado: id={}", tesoreriaEstado.getTesoreriaEstadoId());
        List<PersonaChequeraSerie> chequeras = chequeraGateway
                .findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoId(personaId, documentoId, facultadId,
                        lectivo.getLectivoId());
        if (chequeras.isEmpty()
                && referenciaGateway.esCarreraChequeraUnica(facultadId, personaId, documentoId)) {
            chequeras = chequeraGateway.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdLessThanEqual(
                    personaId, documentoId, facultadId, lectivo.getLectivoId());
        }
        if (chequeras.isEmpty()) {
            return DeudaExamen.builder()
                    .autorizadoRendir(false)
                    .matriculaPagada(false)
                    .cuotasAdeudadas(1000)
                    .importeAdeudado(new BigDecimal("100000000"))
                    .habilitadoTesoreria(false)
                    .build();
        }
        var setup = referenciaGateway.findLastSetupOrFail();
        var cuotasAdeudadas = 0;
        var matriculaPagada = true;
        var habilitadoTesoreria = false;
        var importeAdeudado = BigDecimal.ZERO;
        for (var chequera : chequeras) {
            var cuotasNoPagadas = cuotaGateway.findAllDebidasByProducto(chequera.getFacultadId(),
                    chequera.getTipoChequeraId(), chequera.getChequeraSerieId(), chequera.getAlternativaId(),
                    PRODUCTO_ARANCEL, fechaExamen);
            cuotasAdeudadas += cuotasNoPagadas.size();
            var matriculasNoPagadas = cuotaGateway.findAllDebidasByProducto(chequera.getFacultadId(),
                    chequera.getTipoChequeraId(), chequera.getChequeraSerieId(), chequera.getAlternativaId(),
                    PRODUCTO_MATRICULA, fechaExamen);
            if (!matriculasNoPagadas.isEmpty()) {
                matriculaPagada = false;
            }
            importeAdeudado = cuotasNoPagadas.stream()
                    .map(c -> c.getImporte1() != null ? c.getImporte1() : BigDecimal.ZERO)
                    .reduce(importeAdeudado, BigDecimal::add);

            importeAdeudado = matriculasNoPagadas.stream()
                    .map(m -> m.getImporte1() != null ? m.getImporte1() : BigDecimal.ZERO)
                    .reduce(importeAdeudado, BigDecimal::add);
        }
        var autorizadoRendir = false;
        if (matriculaPagada) {
            if (cuotasAdeudadas <= setup.getCuotasPermitidas()) {
                autorizadoRendir = true;
            }
        }

        if (tesoreriaEstado.getTesoreriaEstadoId() != null
                && tesoreriaEstado.getTesoreriaEstadoId() > 0
                && tesoreriaEstado.getManual() != null
                && tesoreriaEstado.getManual() == 1
                && tesoreriaEstado.getFechaTope() != null
                && !tesoreriaEstado.getFechaTope().toLocalDate().isBefore(fechaExamen.toLocalDate())) {
            autorizadoRendir = true;
            matriculaPagada = true;
            habilitadoTesoreria = true;
        }

        return DeudaExamen.builder()
                .autorizadoRendir(autorizadoRendir)
                .matriculaPagada(matriculaPagada)
                .cuotasAdeudadas(cuotasAdeudadas)
                .importeAdeudado(importeAdeudado)
                .habilitadoTesoreria(habilitadoTesoreria)
                .build();
    }

}
