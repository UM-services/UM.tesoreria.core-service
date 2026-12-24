package um.tesoreria.core.hexagonal.mercadoPagoContext.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.MercadoPagoContext;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.in.ActualizarContextosMercadoPagoPoliticaUseCase;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.out.MercadoPagoContextRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class ActualizarContextosMercadoPagoPoliticaUseCaseImpl
        implements ActualizarContextosMercadoPagoPoliticaUseCase {

    private static final byte ACTIVO = 1;
    private static final byte PENDIENTE = 1;

    private final MercadoPagoContextRepository repository;

    @Override
    @Transactional
    public Set<Long> marcarActivosPendientes(List<Long> chequeraCuotaIds) {
        if (chequeraCuotaIds == null || chequeraCuotaIds.isEmpty()) {
            return Set.of();
        }
        var activos = repository.findAllByChequeraCuotaIdInAndActivo(
                new ArrayList<>(chequeraCuotaIds), ACTIVO);
        Set<Long> conContexto = new HashSet<>();
        List<MercadoPagoContext> aGuardar = new ArrayList<>();
        for (var activo : activos) {
            conContexto.add(activo.getChequeraCuotaId());
            if (!Byte.valueOf(PENDIENTE).equals(activo.getChanged())) {
                activo.setChanged(PENDIENTE);
                aGuardar.add(activo);
            }
        }
        if (!aGuardar.isEmpty()) {
            repository.saveAll(aGuardar);
        }
        return conContexto;
    }

    @Override
    @Transactional
    public void guardarPendientes(List<Solicitud> solicitudes) {
        if (solicitudes == null || solicitudes.isEmpty()) {
            return;
        }
        List<MercadoPagoContext> contextos = solicitudes.stream()
                .map(solicitud -> MercadoPagoContext.builder()
                        .chequeraCuotaId(solicitud.chequeraCuotaId())
                        .fechaVencimiento(solicitud.fechaVencimiento())
                        .importe(solicitud.importe())
                        .changed(PENDIENTE)
                        .activo(ACTIVO)
                        .importePagado(BigDecimal.ZERO)
                        .build())
                .toList();
        repository.saveAll(contextos);
    }
}
