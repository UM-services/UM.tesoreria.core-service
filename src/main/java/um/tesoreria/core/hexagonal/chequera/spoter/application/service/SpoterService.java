package um.tesoreria.core.hexagonal.chequera.spoter.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.spoter.domain.model.SpoterAlternativaData;
import um.tesoreria.core.hexagonal.chequera.spoter.domain.model.SpoterChequeraSerieData;
import um.tesoreria.core.hexagonal.chequera.spoter.domain.model.SpoterTotalData;
import um.tesoreria.core.hexagonal.chequera.spoter.domain.model.SpoterCuotaData;
import um.tesoreria.core.hexagonal.chequera.spoter.domain.ports.in.SpoterUseCase;
import um.tesoreria.core.hexagonal.chequera.spoter.domain.ports.out.SpoterGateway;
import um.tesoreria.core.util.Tool;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class SpoterService implements SpoterUseCase {

    private final SpoterGateway gateway;

    @Override
    @Transactional
    public Optional<SpoterChequeraSerieData> makeChequeraSpoter(BigDecimal personaId, Integer documentoId,
                                                                String apellido, String nombre, Integer facultadId,
                                                                Integer geograficaId, Integer lectivoId,
                                                                Integer planId, Integer carreraId,
                                                                String emailPersonal, String celular,
                                                                Integer cursoId) {
        try {
            if (!gateway.existsCurso(cursoId)) {
                return Optional.empty();
            }
            var carreraChequera = gateway.findCarreraChequera(facultadId, lectivoId, planId, carreraId, 1,
                    cursoId, geograficaId);
            if (carreraChequera.isEmpty()) {
                return Optional.empty();
            }
            var carrera = carreraChequera.get();
            gateway.ensurePersona(personaId, documentoId, apellido, nombre);
            gateway.ensureDomicilio(personaId, documentoId, celular, facultadId, emailPersonal);
            long lastControl = gateway.findLastChequeraSerieIdForControl(carrera.facultadId(),
                    carrera.tipoChequeraId());
            long chequeraSerieId = 1L + lastControl;
            gateway.ensureLegajo(facultadId, personaId, documentoId, lectivoId, planId, carreraId,
                    geograficaId);
            gateway.addChequeraSerieControl(carrera.facultadId(), carrera.tipoChequeraId(), chequeraSerieId);
            Long build = gateway.findLastBuild();
            SpoterChequeraSerieData serie = gateway.createChequeraSerie(carrera.facultadId(),
                    carrera.tipoChequeraId(), chequeraSerieId, personaId, documentoId, lectivoId, cursoId,
                    geograficaId, build, Tool.dateAbsoluteArgentina());

            List<SpoterTotalData> totals = gateway.findLectivoTotales(serie.facultadId(), serie.lectivoId(),
                    serie.tipoChequeraId());
            gateway.saveChequeraTotals(serie.facultadId(), serie.tipoChequeraId(), serie.chequeraSerieId(),
                    totals.stream().map(t -> new SpoterTotalData(t.productoId(), t.total())).toList());

            var lectivoAlternativas = gateway.findLectivoAlternativas(serie.facultadId(), serie.lectivoId(),
                    serie.tipoChequeraId(), serie.alternativaId());
            List<SpoterAlternativaData> alternativas = new ArrayList<>();
            for (var alt : lectivoAlternativas) {
                alternativas.add(new SpoterAlternativaData(alt.productoId(), alt.alternativaId(),
                        Objects.requireNonNull(alt.titulo()), Objects.requireNonNull(alt.cuotas())));
            }
            gateway.saveChequeraAlternativas(serie.facultadId(), serie.tipoChequeraId(),
                    serie.chequeraSerieId(), alternativas);

            List<SpoterCuotaData> cuotas = new ArrayList<>();
            int offset = 0;
            for (var lc : gateway.findLectivoCuotas(serie.facultadId(), serie.lectivoId(),
                    serie.tipoChequeraId(), serie.alternativaId())) {
                OffsetDateTime vencimiento1 = lc.vencimiento1();
                OffsetDateTime vencimiento2 = lc.vencimiento2();
                OffsetDateTime vencimiento3 = lc.vencimiento3();
                if (OffsetDateTime.now().isAfter(vencimiento1)) {
                    vencimiento1 = Tool.dateAbsoluteArgentina().plusDays(7 + 30L * offset);
                    vencimiento2 = Tool.dateAbsoluteArgentina().plusDays(20 + 30L * offset);
                    vencimiento3 = Tool.dateAbsoluteArgentina().plusDays(40 + 30L * offset);
                    offset++;
                }
                cuotas.add(new SpoterCuotaData(serie.chequeraId(), serie.facultadId(), serie.tipoChequeraId(),
                        serie.chequeraSerieId(), lc.productoId(), lc.alternativaId(), lc.cuotaId(),
                        lc.mes(), lc.anho(), serie.arancelTipoId(), vencimiento1, lc.importe1(),
                        vencimiento2, lc.importe2(), vencimiento3, lc.importe3()));
            }
            gateway.saveChequeraCuotas(cuotas);
            return Optional.of(serie);
        } catch (RuntimeException e) {
            log.debug("No se pudo generar chequera Spoter: {}", e.getMessage());
            return Optional.empty();
        }
    }
}
