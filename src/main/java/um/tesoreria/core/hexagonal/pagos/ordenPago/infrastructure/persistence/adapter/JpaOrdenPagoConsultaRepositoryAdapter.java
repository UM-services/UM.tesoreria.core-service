package um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.exception.OrdenPagoException;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoDatos;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoFiltro;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoResumen;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out.OrdenPagoConsultaRepository;
import um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.persistence.entity.OrdenPagoConsultaEntity;
import um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.persistence.repository.JpaOrdenPagoConsultaRepository;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaOrdenPagoConsultaRepositoryAdapter implements OrdenPagoConsultaRepository {

    static final Integer COMPROBANTE_ORDEN_PAGO = 6;

    private final JpaOrdenPagoConsultaRepository repository;

    @Override
    public List<OrdenPagoResumen> search(OrdenPagoFiltro filtro) {
        List<Long> ids = repository.searchIds(
                filtro.ejercicioId(),
                filtro.geograficaId(),
                filtro.proveedorId(),
                inicioDelDia(filtro.desde()),
                inicioDelDiaSiguiente(filtro.hasta()),
                filtro.numeroValor(),
                patron(filtro.texto()));
        if (ids.isEmpty()) {
            return List.of();
        }
        Map<Long, Integer> posicion = new HashMap<>();
        for (int i = 0; i < ids.size(); i++) {
            posicion.put(ids.get(i), i);
        }
        return repository.findAllById(ids).stream()
                .sorted(Comparator.comparing(entity -> posicion.get(entity.getProveedorMovimientoId())))
                .map(JpaOrdenPagoConsultaRepositoryAdapter::toDomain)
                .toList();
    }

    @Override
    public Optional<OrdenPagoResumen> findOrdenPago(Long proveedorMovimientoId) {
        return repository.findByProveedorMovimientoIdAndComprobanteId(proveedorMovimientoId, COMPROBANTE_ORDEN_PAGO)
                .map(JpaOrdenPagoConsultaRepositoryAdapter::toDomain);
    }

    @Override
    public OrdenPagoResumen updateDatos(Long proveedorMovimientoId, OrdenPagoDatos datos) {
        OrdenPagoConsultaEntity entity = repository
                .findByProveedorMovimientoIdAndComprobanteId(proveedorMovimientoId, COMPROBANTE_ORDEN_PAGO)
                .orElseThrow(() -> new OrdenPagoException(proveedorMovimientoId));
        if (Objects.equals(entity.getNombreBeneficiario(), datos.nombreBeneficiario())
                && Objects.equals(entity.getConcepto(), datos.concepto())) {
            return toDomain(entity);
        }
        entity.setNombreBeneficiario(datos.nombreBeneficiario());
        entity.setConcepto(datos.concepto());
        return toDomain(repository.saveAndFlush(entity));
    }

    private static OffsetDateTime inicioDelDia(LocalDate fecha) {
        return fecha == null ? null : fecha.atStartOfDay().atOffset(ZoneOffset.UTC);
    }

    private static OffsetDateTime inicioDelDiaSiguiente(LocalDate fecha) {
        if (fecha == null || fecha.getYear() > 9998) {
            return null;
        }
        return fecha.plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC);
    }

    private static String patron(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        String escapado = texto.trim()
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escapado + "%";
    }

    static OrdenPagoResumen toDomain(OrdenPagoConsultaEntity entity) {
        return new OrdenPagoResumen(
                entity.getProveedorMovimientoId(),
                entity.getPrefijo(),
                entity.getNumeroComprobante(),
                entity.getProveedorId(),
                entity.getProveedor(),
                entity.getNombreBeneficiario(),
                entity.getConcepto(),
                entity.getFechaComprobante(),
                entity.getImporte(),
                entity.getFechaAnulacion(),
                entity.getGeograficaId());
    }
}
