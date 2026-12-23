package um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.domain.model.TipoPagoFechaAcreditacion;
import um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.domain.ports.in.TipoPagoFechaAcreditacionUseCase;
import um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.domain.ports.out.TipoPagoFechaRepository;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class TipoPagoFechaAcreditacionService implements TipoPagoFechaAcreditacionUseCase {

    private final TipoPagoFechaRepository repository;

    public List<TipoPagoFechaAcreditacion> findAllByFechaAcreditacion(OffsetDateTime fechaAcreditacion) {
        return repository.findAcreditacionesByFecha(fechaAcreditacion);
    }
}
