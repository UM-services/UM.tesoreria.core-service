package um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.usecases;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaInconsistencia;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.FindAllInconsistenciasUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Component
public class FindAllInconsistenciasUseCaseImpl implements FindAllInconsistenciasUseCase {

    private static final BigDecimal MULTIPLICADOR = new BigDecimal(49);

    private final ChequeraCuotaRepository repository;

    public FindAllInconsistenciasUseCaseImpl(ChequeraCuotaRepository repository) {
        this.repository = repository;
    }

    /**
     * Evalúa las reglas legacy sobre una proyección liviana y sólo carga las entidades completas
     * de las cuotas afectadas, evitando el N+1 de las asociaciones EAGER.
     */
    @Override
    public List<ChequeraCuota> findAllInconsistencias(OffsetDateTime desde, OffsetDateTime hasta, Boolean reduced) {
        List<Long> chequeraCuotaIds = findAllInconsistenciasResumen(desde, hasta).stream()
                .filter(this::esInconsistente)
                .map(ChequeraCuotaInconsistencia::chequeraCuotaId)
                .toList();
        return repository.findAllById(chequeraCuotaIds);
    }

    @Override
    public List<ChequeraCuotaInconsistencia> findAllInconsistenciasResumen(OffsetDateTime desde, OffsetDateTime hasta) {
        return repository.findAllInconsistenciasResumen(desde, hasta);
    }

    @Override
    public List<ChequeraCuota> findAllById(List<Long> chequeraCuotaIds) {
        return repository.findAllById(chequeraCuotaIds);
    }

    private boolean esInconsistente(ChequeraCuotaInconsistencia cuota) {
        return vencimientosInvalidos(cuota) || importesInvalidos(cuota) || multiplicadoresInvalidos(cuota);
    }

    private boolean vencimientosInvalidos(ChequeraCuotaInconsistencia cuota) {
        return (cuota.vencimiento1() != null && cuota.vencimiento2() != null
                && cuota.vencimiento1().isAfter(cuota.vencimiento2()))
                || (cuota.vencimiento2() != null && cuota.vencimiento3() != null
                && cuota.vencimiento2().isAfter(cuota.vencimiento3()));
    }

    private boolean importesInvalidos(ChequeraCuotaInconsistencia cuota) {
        return (cuota.importe1() != null && cuota.importe2() != null
                && cuota.importe1().compareTo(cuota.importe2()) > 0)
                || (cuota.importe2() != null && cuota.importe3() != null
                && cuota.importe2().compareTo(cuota.importe3()) > 0);
    }

    private boolean multiplicadoresInvalidos(ChequeraCuotaInconsistencia cuota) {
        return excedeOriginal(cuota.importe1Original(), cuota.importe1())
                || excedeOriginal(cuota.importe2Original(), cuota.importe2())
                || excedeOriginal(cuota.importe3Original(), cuota.importe3());
    }

    private boolean excedeOriginal(BigDecimal original, BigDecimal importe) {
        return original != null && importe != null
                && original.multiply(MULTIPLICADOR).compareTo(importe) < 0;
    }

}
