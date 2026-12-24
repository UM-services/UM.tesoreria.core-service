package um.tesoreria.core.hexagonal.chequera.emision.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.baja.domain.ports.in.BajaConsultaUseCase;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.BajaEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionBajaGateway;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class EmisionBajaGatewayAdapter implements EmisionBajaGateway {

    private final BajaConsultaUseCase bajaConsultaUseCase;

    @Override
    public Optional<BajaEmision> findDatosByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return bajaConsultaUseCase.findDatosByUnique(facultadId, tipoChequeraId, chequeraSerieId)
                .map(datos -> new BajaEmision(datos.fecha(), datos.observaciones()));
    }

    @Override
    public Set<Long> chequeraIdsConBaja(List<Long> chequeraIds) {
        return bajaConsultaUseCase.findAllResumenByChequeraIdIn(chequeraIds).stream()
                .map(resumen -> resumen.chequeraId())
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }
}
