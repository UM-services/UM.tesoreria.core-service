package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoPeriodo;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.dto.ContratoPeriodoRequest;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.dto.ContratoPeriodoResponse;

@Component
@RequiredArgsConstructor
public class ContratoPeriodoDtoMapper {
    private final ContratoDtoMapper contratoDtoMapper;

    public ContratoPeriodo toDomain(ContratoPeriodoRequest r) {
        if (r == null) return null;
        return ContratoPeriodo.builder().contratoId(r.getContratoId())
                .anho(r.getAnho() == null ? 0 : r.getAnho()).mes(r.getMes() == null ? 0 : r.getMes())
                .contratoFacturaId(r.getContratoFacturaId()).contratoChequeId(r.getContratoChequeId())
                .importe(r.getImporte() == null ? java.math.BigDecimal.ZERO : r.getImporte())
                .marcaTemporal(r.getMarcaTemporal()).build();
    }

    public ContratoPeriodoResponse toResponse(ContratoPeriodo d) {
        if (d == null) return null;
        return ContratoPeriodoResponse.builder().contratoPeriodoId(d.getContratoPeriodoId())
                .contratoId(d.getContratoId()).anho(d.getAnho()).mes(d.getMes())
                .contratoFacturaId(d.getContratoFacturaId()).contratoChequeId(d.getContratoChequeId())
                .importe(d.getImporte()).marcaTemporal(d.getMarcaTemporal())
                .contrato(contratoDtoMapper.toResponse(d.getContrato()))
                .created(d.getCreated()).updated(d.getUpdated()).build();
    }
}
