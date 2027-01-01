package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.arancelPorcentaje.domain.ports.in.FindByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.in.CuotaReferenciaUseCase;
import um.tesoreria.core.hexagonal.chequera.lectivoCuota.domain.ports.in.FindLectivoCuotaByFechaUseCase;
import um.tesoreria.core.hexagonal.chequera.lectivoCuota.domain.ports.in.FindLectivoCuotaByUniqueKeyUseCase;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaLectivoCuota;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaReferencia;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaSeleccion;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out.PoliticaArancelariaCalculoGateway;
import um.tesoreria.core.hexagonal.lectivo.domain.ports.in.GetLastLectivoUseCase;
import um.tesoreria.core.hexagonal.lectivo.domain.ports.in.GetLectivoByFechaUseCase;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PoliticaArancelariaCalculoGatewayAdapter implements PoliticaArancelariaCalculoGateway {

    private final FindByUniqueUseCase findArancelPorcentajeByUniqueUseCase;
    private final CuotaReferenciaUseCase cuotaReferenciaUseCase;
    private final FindLectivoCuotaByFechaUseCase findLectivoCuotaByFechaUseCase;
    private final FindLectivoCuotaByUniqueKeyUseCase findLectivoCuotaByUniqueKeyUseCase;
    private final GetLectivoByFechaUseCase getLectivoByFechaUseCase;
    private final GetLastLectivoUseCase getLastLectivoUseCase;

    @Override
    public Optional<BigDecimal> findPorcentaje(Integer arancelTipoId, Integer productoId) {
        if (arancelTipoId == null || productoId == null) {
            return Optional.empty();
        }
        try {
            BigDecimal porcentaje = findArancelPorcentajeByUniqueUseCase
                    .findByUnique(arancelTipoId, productoId).getPorcentaje();
            return Optional.of(porcentaje == null ? BigDecimal.valueOf(100) : porcentaje);
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    @Override
    public PoliticaArancelariaReferencia resolver(PoliticaArancelariaSeleccion seleccion, LocalDate hoy,
                                                  Integer lectivoCorriente) {
        if (seleccion == null) {
            return PoliticaArancelariaReferencia.sinReferencia();
        }
        var referencia = cuotaReferenciaUseCase.resolver(new CuotaReferenciaUseCase.Seleccion(
                seleccion.personaId(), seleccion.documentoId(), seleccion.facultadId(),
                seleccion.tipoChequeraId(), seleccion.alternativaId(), seleccion.chequeraSerieId(),
                seleccion.productoId(), seleccion.cuotaId(), seleccion.arancelTipoId(),
                seleccion.arancelTipoSerieId(), seleccion.becaPorcentaje()), hoy, lectivoCorriente);
        if (referencia == null) {
            return PoliticaArancelariaReferencia.sinReferencia();
        }
        return new PoliticaArancelariaReferencia(referencia.chequeraCuotaId(), referencia.key(),
                referencia.regla(), referencia.origen(), referencia.valor());
    }

    @Override
    public void invalidarReferencias() {
        cuotaReferenciaUseCase.invalidar();
    }

    @Override
    public Optional<PoliticaArancelariaLectivoCuota> findLectivoCuotaPorFecha(Integer facultadId, Integer lectivoId,
                                                                              Integer tipoChequeraId, Integer productoId,
                                                                              Integer alternativaId, OffsetDateTime fecha) {
        return findLectivoCuotaByFechaUseCase.findCuotaByFecha(facultadId, lectivoId, tipoChequeraId,
                productoId, alternativaId, fecha).map(this::toLocal);
    }

    @Override
    public Optional<PoliticaArancelariaLectivoCuota> findLectivoCuotaByUniqueKey(Integer facultadId,
                                                                                 Integer lectivoId,
                                                                                 Integer tipoChequeraId,
                                                                                 Integer productoId,
                                                                                 Integer alternativaId,
                                                                                 Integer cuotaId) {
        return findLectivoCuotaByUniqueKeyUseCase.findByUniqueKey(facultadId, lectivoId, tipoChequeraId,
                productoId, alternativaId, cuotaId).map(this::toLocal);
    }

    @Override
    public Integer findLectivoIdByFecha(OffsetDateTime fecha) {
        return getLectivoByFechaUseCase.getLectivoByFecha(fecha)
                .map(lectivo -> lectivo.getLectivoId())
                .orElseThrow(() -> new IllegalStateException("Cannot find Lectivo " + fecha));
    }

    @Override
    public Optional<Integer> findLastLectivoId() {
        return getLastLectivoUseCase.getLastLectivo().map(lectivo -> lectivo.getLectivoId());
    }

    private PoliticaArancelariaLectivoCuota toLocal(
            um.tesoreria.core.hexagonal.chequera.lectivoCuota.domain.model.LectivoCuota cuota) {
        return PoliticaArancelariaLectivoCuota.builder()
                .lectivoCuotaId(cuota.getLectivoCuotaId())
                .facultadId(cuota.getFacultadId())
                .lectivoId(cuota.getLectivoId())
                .tipoChequeraId(cuota.getTipoChequeraId())
                .productoId(cuota.getProductoId())
                .alternativaId(cuota.getAlternativaId())
                .cuotaId(cuota.getCuotaId())
                .mes(cuota.getMes())
                .anho(cuota.getAnho())
                .vencimiento1(cuota.getVencimiento1())
                .importe1(cuota.getImporte1())
                .vencimiento2(cuota.getVencimiento2())
                .importe2(cuota.getImporte2())
                .vencimiento3(cuota.getVencimiento3())
                .importe3(cuota.getImporte3())
                .tramoId(cuota.getTramoId())
                .build();
    }
}
