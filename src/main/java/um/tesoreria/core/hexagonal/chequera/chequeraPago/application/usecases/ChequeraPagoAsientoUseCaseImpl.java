package um.tesoreria.core.hexagonal.chequera.chequeraPago.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoAsiento;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.ChequeraPagoAsientoUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.out.ChequeraPagoAsientoRepository;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ChequeraPagoAsientoUseCaseImpl implements ChequeraPagoAsientoUseCase {

    private final ChequeraPagoAsientoRepository repository;

    @Override
    public List<ChequeraPagoAsiento> findAllByTipoPagoIdAndFecha(Integer tipoPagoId, OffsetDateTime fecha) {
        return repository.findAllByTipoPagoIdAndFecha(tipoPagoId, fecha);
    }

    @Override
    public void deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(Integer facultadId, Integer tipoChequeraId,
                                                                        Long chequeraSerieId) {
        repository.deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId, chequeraSerieId);
    }

    @Override
    public void deleteAllByFechaAndTipoPago(OffsetDateTime fecha, Integer tipoPagoId) {
        LocalDate dia = fecha.withOffsetSameInstant(ZoneOffset.UTC).toLocalDate();
        OffsetDateTime desde = dia.atStartOfDay().atOffset(ZoneOffset.UTC);
        OffsetDateTime hasta = dia.plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC);
        repository.deleteAllByTipoPagoIdAndFechaGreaterThanEqualAndFechaLessThan(tipoPagoId, desde, hasta);
        repository.flush();
    }

    @Override
    public List<ChequeraPagoAsiento> saveAll(List<ChequeraPagoAsiento> asientos) {
        return repository.saveAll(asientos);
    }

    @Override
    public void flush() {
        repository.flush();
    }


    @Override
    public void saveAllLineas(List<Linea> lineas) {
        if (lineas == null || lineas.isEmpty()) {
            return;
        }
        repository.saveAll(lineas.stream().map(linea -> ChequeraPagoAsiento.builder()
                .chequeraPagoId(linea.chequeraPagoId())
                .chequeraPagoReemplazoId(linea.chequeraPagoReemplazoId())
                .tipoPagoId(linea.tipoPagoId())
                .fecha(linea.fecha())
                .facultadId(linea.facultadId())
                .tipoChequeraId(linea.tipoChequeraId())
                .chequeraSerieId(linea.chequeraSerieId())
                .productoId(linea.productoId())
                .alternativaId(linea.alternativaId())
                .cuotaId(linea.cuotaId())
                .orden(linea.orden())
                .item(linea.item())
                .cuenta(linea.cuenta())
                .debita(linea.debita())
                .importe(linea.importe())
                .build()).toList());
    }
}
