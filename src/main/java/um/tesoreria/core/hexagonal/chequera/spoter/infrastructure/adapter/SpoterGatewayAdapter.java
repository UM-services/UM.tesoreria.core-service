package um.tesoreria.core.hexagonal.chequera.spoter.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.curso.domain.ports.in.GetCursoByIdUseCase;
import um.tesoreria.core.hexagonal.build.domain.ports.in.GetLastBuildUseCase;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.domain.ports.in.GetCarreraChequeraByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.in.SpoterChequeraAlternativaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.SpoterChequeraCuotaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.SpoterChequeraSerieUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraTotal.domain.ports.in.SpoterChequeraTotalUseCase;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.domain.ports.in.GetLectivoAlternativaByTipoUseCase;
import um.tesoreria.core.hexagonal.chequera.lectivoCuota.domain.ports.in.GetLectivoCuotasByTipoUseCase;
import um.tesoreria.core.hexagonal.chequera.spoter.domain.model.SpoterAlternativaData;
import um.tesoreria.core.hexagonal.chequera.spoter.domain.model.SpoterCarreraChequeraData;
import um.tesoreria.core.hexagonal.chequera.spoter.domain.model.SpoterChequeraSerieData;
import um.tesoreria.core.hexagonal.chequera.spoter.domain.model.SpoterCuotaData;
import um.tesoreria.core.hexagonal.chequera.spoter.domain.model.SpoterLectivoCuotaData;
import um.tesoreria.core.hexagonal.chequera.spoter.domain.model.SpoterTotalData;
import um.tesoreria.core.hexagonal.chequera.spoter.domain.ports.out.SpoterGateway;
import um.tesoreria.core.hexagonal.contable.lectivoTotal.domain.ports.in.LectivoTotalUseCase;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in.SincronizacionDomicilioUseCase;
import um.tesoreria.core.hexagonal.personas.legajo.domain.ports.in.SyncLegajoUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.SpoterPersonaUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class SpoterGatewayAdapter implements SpoterGateway {

    private final GetCarreraChequeraByUniqueUseCase getCarreraChequeraByUniqueUseCase;
    private final GetCursoByIdUseCase getCursoByIdUseCase;
    private final SpoterPersonaUseCase spoterPersonaUseCase;
    private final SincronizacionDomicilioUseCase sincronizacionDomicilioUseCase;
    private final SyncLegajoUseCase syncLegajoUseCase;
    private final SpoterChequeraSerieUseCase spoterChequeraSerieUseCase;
    private final GetLastBuildUseCase getLastBuildUseCase;
    private final LectivoTotalUseCase lectivoTotalUseCase;
    private final SpoterChequeraTotalUseCase spoterChequeraTotalUseCase;
    private final GetLectivoAlternativaByTipoUseCase getLectivoAlternativaByTipoUseCase;
    private final SpoterChequeraAlternativaUseCase spoterChequeraAlternativaUseCase;
    private final GetLectivoCuotasByTipoUseCase getLectivoCuotasByTipoUseCase;
    private final SpoterChequeraCuotaUseCase spoterChequeraCuotaUseCase;

    @Override
    public boolean existsCurso(Integer cursoId) {
        return getCursoByIdUseCase.getCursoById(cursoId).isPresent();
    }

    @Override
    public Optional<SpoterCarreraChequeraData> findCarreraChequera(Integer facultadId, Integer lectivoId,
                                                                   Integer planId, Integer carreraId,
                                                                   Integer claseChequeraId, Integer curso,
                                                                   Integer geograficaId) {
        return getCarreraChequeraByUniqueUseCase.getCarreraChequeraByUnique(facultadId, lectivoId, planId,
                        carreraId, claseChequeraId, curso, geograficaId)
                .map(c -> new SpoterCarreraChequeraData(c.getFacultadId(), c.getTipoChequeraId()));
    }

    @Override
    public void ensurePersona(BigDecimal personaId, Integer documentoId, String apellido, String nombre) {
        spoterPersonaUseCase.ensurePersona(personaId, documentoId, apellido, nombre);
    }

    @Override
    public void ensureDomicilio(BigDecimal personaId, Integer documentoId, String celular, Integer facultadId,
                                String emailPersonal) {
        sincronizacionDomicilioUseCase.ensureSpoterDomicilio(personaId, documentoId, celular, facultadId,
                emailPersonal);
    }

    @Override
    public void ensureLegajo(Integer facultadId, BigDecimal personaId, Integer documentoId, Integer lectivoId,
                             Integer planId, Integer carreraId, Integer geograficaId) {
        syncLegajoUseCase.ensureSpoterLegajo(facultadId, personaId, documentoId, lectivoId, planId, carreraId,
                geograficaId);
    }

    @Override
    public long findLastChequeraSerieIdForControl(Integer facultadId, Integer tipoChequeraId) {
        return spoterChequeraSerieUseCase.findLastChequeraSerieIdForControl(facultadId, tipoChequeraId);
    }

    @Override
    public void addChequeraSerieControl(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        spoterChequeraSerieUseCase.addControl(facultadId, tipoChequeraId, chequeraSerieId);
    }

    @Override
    public Long findLastBuild() {
        return getLastBuildUseCase.getLastBuild().map(b -> b.getBuild())
                .orElseThrow(() -> new IllegalStateException("Cannot find Build"));
    }

    @Override
    public SpoterChequeraSerieData createChequeraSerie(Integer facultadId, Integer tipoChequeraId,
                                                       Long chequeraSerieId, BigDecimal personaId,
                                                       Integer documentoId, Integer lectivoId, Integer cursoId,
                                                       Integer geograficaId, Long build, OffsetDateTime fecha) {
        var r = spoterChequeraSerieUseCase.createSpoterSerie(facultadId, tipoChequeraId, chequeraSerieId,
                personaId, documentoId, lectivoId, cursoId, geograficaId, build, fecha);
        return new SpoterChequeraSerieData(r.chequeraId(), r.facultadId(), r.tipoChequeraId(),
                r.chequeraSerieId(), r.personaId(), r.documentoId(), r.lectivoId(), r.arancelTipoId(),
                r.cursoId(), r.asentado(), r.geograficaId(), r.fecha(), r.cuotasPagadas(),
                r.observaciones(), r.alternativaId(), r.algoPagado(), r.tipoImpresionId(),
                r.flagPayperTic(), r.usuarioId(), r.enviado(), r.retenida(), r.version(), r.hpum(),
                r.becaPorcentaje(), r.becaResolucion(), r.becaFecha(), r.becaUserId());
    }

    @Override
    public List<SpoterTotalData> findLectivoTotales(Integer facultadId, Integer lectivoId,
                                                    Integer tipoChequeraId) {
        return lectivoTotalUseCase.findAllByTipo(facultadId, lectivoId, tipoChequeraId).stream()
                .map(t -> new SpoterTotalData(t.getProductoId(), t.getTotal())).toList();
    }

    @Override
    public void saveChequeraTotals(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                   List<SpoterTotalData> items) {
        spoterChequeraTotalUseCase.saveAll(facultadId, tipoChequeraId, chequeraSerieId, items.stream()
                .map(i -> new SpoterChequeraTotalUseCase.TotalData(i.productoId(), i.total(), BigDecimal.ZERO))
                .toList());
    }

    @Override
    public List<SpoterAlternativaData> findLectivoAlternativas(Integer facultadId, Integer lectivoId,
                                                                Integer tipoChequeraId, Integer alternativaId) {
        return getLectivoAlternativaByTipoUseCase.getLectivoAlternativaByTipo(facultadId, lectivoId,
                        tipoChequeraId, alternativaId).stream()
                .map(a -> new SpoterAlternativaData(a.getProductoId(), a.getAlternativaId(),
                        a.getTitulo(), a.getCuotas())).toList();
    }

    @Override
    public void saveChequeraAlternativas(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                         List<SpoterAlternativaData> items) {
        spoterChequeraAlternativaUseCase.saveAll(facultadId, tipoChequeraId, chequeraSerieId, items.stream()
                .map(i -> new SpoterChequeraAlternativaUseCase.AlternativaData(i.productoId(),
                        i.alternativaId(), i.titulo(), i.cuotas())).toList());
    }

    @Override
    public List<SpoterLectivoCuotaData> findLectivoCuotas(Integer facultadId, Integer lectivoId,
                                                           Integer tipoChequeraId, Integer alternativaId) {
        return getLectivoCuotasByTipoUseCase.getLectivoCuotasByTipo(facultadId, lectivoId, tipoChequeraId,
                        alternativaId).stream()
                .map(c -> new SpoterLectivoCuotaData(c.getProductoId(), c.getAlternativaId(), c.getCuotaId(),
                        c.getMes(), c.getAnho(), c.getVencimiento1(), c.getImporte1(), c.getVencimiento2(),
                        c.getImporte2(), c.getVencimiento3(), c.getImporte3())).toList();
    }

    @Override
    public void saveChequeraCuotas(List<SpoterCuotaData> cuotas) {
        spoterChequeraCuotaUseCase.saveAll(cuotas.stream().map(c -> new SpoterChequeraCuotaUseCase.CuotaData(
                c.chequeraId(), c.facultadId(), c.tipoChequeraId(), c.chequeraSerieId(), c.productoId(),
                c.alternativaId(), c.cuotaId(), c.mes(), c.anho(), c.arancelTipoId(), c.vencimiento1(),
                c.importe1(), c.vencimiento2(), c.importe2(), c.vencimiento3(), c.importe3())).toList());
    }
}
