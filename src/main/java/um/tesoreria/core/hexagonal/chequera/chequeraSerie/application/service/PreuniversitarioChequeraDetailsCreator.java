package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.AlternativaChequeraInput;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.CuotaChequeraInput;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.CuotaLectivo;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.TotalChequeraInput;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraSerieGateway;
import um.tesoreria.core.util.Jsonifier;
import um.tesoreria.core.util.Tool;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
@Slf4j
@RequiredArgsConstructor
class PreuniversitarioChequeraDetailsCreator {

    private final ChequeraSerieGateway gateway;

    void create(ChequeraSerie chequeraSerie) {
        createTotals(chequeraSerie);
        createAlternatives(chequeraSerie);
        createCuotas(chequeraSerie);
    }

    private void createTotals(ChequeraSerie chequeraSerie) {
        List<TotalChequeraInput> totals = new ArrayList<>();
        for (var source : gateway.findLectivoTotales(chequeraSerie.getFacultadId(),
                chequeraSerie.getLectivoId(), chequeraSerie.getTipoChequeraId())) {
            totals.add(new TotalChequeraInput(chequeraSerie.getFacultadId(), chequeraSerie.getTipoChequeraId(),
                    chequeraSerie.getChequeraSerieId(), source.productoId(), source.total(), BigDecimal.ZERO));
        }
        gateway.saveChequeraTotales(totals);
        log.debug("ChequeraTotals -> {}", Jsonifier.builder(totals).build());
    }

    private void createAlternatives(ChequeraSerie chequeraSerie) {
        List<AlternativaChequeraInput> alternatives = new ArrayList<>();
        for (var source : gateway.findLectivoAlternativas(chequeraSerie.getFacultadId(),
                chequeraSerie.getLectivoId(), chequeraSerie.getTipoChequeraId())) {
            alternatives.add(new AlternativaChequeraInput(chequeraSerie.getFacultadId(),
                    chequeraSerie.getTipoChequeraId(), chequeraSerie.getChequeraSerieId(), source.productoId(),
                    source.alternativaId(), Objects.requireNonNull(source.titulo()),
                    Objects.requireNonNull(source.cuotas())));
        }
        gateway.saveChequeraAlternativas(alternatives);
        log.debug("ChequeraAlternativas -> {}", Jsonifier.builder(alternatives).build());
    }

    private void createCuotas(ChequeraSerie chequeraSerie) {
        List<CuotaChequeraInput> cuotas = new ArrayList<>();
        int offset = 0;
        for (CuotaLectivo source : gateway.findLectivoCuotas(chequeraSerie.getFacultadId(),
                chequeraSerie.getLectivoId(), chequeraSerie.getTipoChequeraId(), chequeraSerie.getAlternativaId())) {
            OffsetDateTime vencimiento1 = source.vencimiento1();
            OffsetDateTime vencimiento2 = source.vencimiento2();
            OffsetDateTime vencimiento3 = source.vencimiento3();
            if (OffsetDateTime.now().isAfter(vencimiento1)) {
                vencimiento1 = Tool.dateAbsoluteArgentina().plusDays(7 + 30L * offset);
                vencimiento2 = Tool.dateAbsoluteArgentina().plusDays(20 + 30L * offset);
                vencimiento3 = Tool.dateAbsoluteArgentina().plusDays(40 + 30L * offset);
                offset++;
            }
            CuotaChequeraInput cuota = new CuotaChequeraInput(chequeraSerie.getChequeraId(),
                    chequeraSerie.getFacultadId(), chequeraSerie.getTipoChequeraId(),
                    chequeraSerie.getChequeraSerieId(), source.productoId(), source.alternativaId(),
                    source.cuotaId(), source.mes(), source.anho(), chequeraSerie.getArancelTipoId(),
                    vencimiento1, source.importe1(), source.importe1(), vencimiento2, source.importe2(),
                    source.importe2(), vencimiento3, source.importe3(), source.importe3(), "", "",
                    (byte) 0, (byte) 0, (byte) 0, (byte) 0, 0);
            log.debug("chequera_cuota -> {}", cuota);
            cuotas.add(cuota);
        }
        gateway.saveChequeraCuotas(cuotas);
        log.debug("ChequeraCuotas -> {}", Jsonifier.builder(cuotas).build());
    }
}
