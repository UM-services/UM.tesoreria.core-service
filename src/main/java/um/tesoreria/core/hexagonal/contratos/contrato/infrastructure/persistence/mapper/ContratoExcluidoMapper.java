package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoExcluido;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.entity.ContratoExcluidoEntity;

@Component
public class ContratoExcluidoMapper {
    public ContratoExcluido toDomain(ContratoExcluidoEntity e) {
        if (e == null) return null;
        return ContratoExcluido.builder().personakey(e.getPersonakey()).personaId(e.getPersonaId())
                .documentoId(e.getDocumentoId()).apellidonombre(e.getApellidonombre())
                .total(e.getTotal()).build();
    }
}
