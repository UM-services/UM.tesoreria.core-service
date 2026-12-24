package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoPeriodo;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.entity.ContratoPeriodoEntity;

@Component
@RequiredArgsConstructor
public class ContratoPeriodoMapper {
    private final ContratoMapper contratoMapper;
    private final ContratoEnricher contratoEnricher;

    public ContratoPeriodo toDomain(ContratoPeriodoEntity e) {
        if (e == null) return null;
        return ContratoPeriodo.builder()
                .contratoPeriodoId(e.getContratoPeriodoId()).contratoId(e.getContratoId())
                .anho(e.getAnho()).mes(e.getMes()).contratoFacturaId(e.getContratoFacturaId())
                .contratoChequeId(e.getContratoChequeId()).importe(e.getImporte())
                .marcaTemporal(e.getMarcaTemporal())
                .contrato(contratoEnricher.enrich(contratoMapper.toDomainModel(e.getContrato())))
                .created(e.getCreated()).updated(e.getUpdated()).build();
    }

    public ContratoPeriodoEntity toEntity(ContratoPeriodo d) {
        if (d == null) return null;
        return ContratoPeriodoEntity.builder()
                .contratoPeriodoId(d.getContratoPeriodoId()).contratoId(d.getContratoId())
                .anho(d.getAnho()).mes(d.getMes()).contratoFacturaId(d.getContratoFacturaId())
                .contratoChequeId(d.getContratoChequeId()).importe(d.getImporte())
                .marcaTemporal(d.getMarcaTemporal()).build();
    }
}
