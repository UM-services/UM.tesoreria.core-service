package um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.domain.model.TipoPagoFechaAcreditacion;
import um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.domain.model.TipoPagoFechaPago;
import um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.domain.ports.out.TipoPagoFechaRepository;
import um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.infrastructure.persistence.mapper.TipoPagoFechaMapper;
import um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.infrastructure.persistence.repository.JpaTipoPagoFechaAcreditacionRepository;
import um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.infrastructure.persistence.repository.JpaTipoPagoFechaPagoRepository;

import java.time.OffsetDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class TipoPagoFechaRepositoryAdapter implements TipoPagoFechaRepository {

    private final JpaTipoPagoFechaAcreditacionRepository acreditacionRepository;
    private final JpaTipoPagoFechaPagoRepository pagoRepository;
    private final TipoPagoFechaMapper mapper;

    @Override
    public List<TipoPagoFechaAcreditacion> findAcreditacionesByFecha(OffsetDateTime fechaAcreditacion) {
        return acreditacionRepository.findAllByFechaAcreditacion(fechaAcreditacion).stream()
                .map(mapper::toDomain).toList();
    }

    @Override
    public List<TipoPagoFechaPago> findPagosByFecha(OffsetDateTime fechaPago) {
        return pagoRepository.findAllByFechaPago(fechaPago).stream()
                .map(mapper::toDomain).toList();
    }
}
