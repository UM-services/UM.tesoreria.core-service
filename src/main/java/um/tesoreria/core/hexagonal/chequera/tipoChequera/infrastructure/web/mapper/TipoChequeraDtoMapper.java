package um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequera;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraSearch;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.web.dto.TipoChequeraRequest;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.web.dto.TipoChequeraResponse;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.web.dto.TipoChequeraSearchResponse;

@Component
public class TipoChequeraDtoMapper {

    public TipoChequera toDomain(TipoChequeraRequest request) {
        if (request == null) return null;
        return TipoChequera.builder()
                .tipoChequeraId(request.getTipoChequeraId())
                .nombre(request.getNombre())
                .prefijo(request.getPrefijo())
                .geograficaId(request.getGeograficaId())
                .claseChequeraId(request.getClaseChequeraId())
                .imprimir(request.getImprimir())
                .contado(request.getContado())
                .multiple(request.getMultiple())
                .emailCopia(request.getEmailCopia())
                .build();
    }

    public TipoChequeraResponse toResponse(TipoChequera domain) {
        if (domain == null) return null;
        return TipoChequeraResponse.builder()
                .tipoChequeraId(domain.getTipoChequeraId())
                .nombre(domain.getNombre())
                .prefijo(domain.getPrefijo())
                .geograficaId(domain.getGeograficaId())
                .claseChequeraId(domain.getClaseChequeraId())
                .imprimir(domain.getImprimir())
                .contado(domain.getContado())
                .multiple(domain.getMultiple())
                .emailCopia(domain.getEmailCopia())
                .geografica(domain.getGeografica())
                .claseChequera(domain.getClaseChequera())
                .build();
    }

    public TipoChequeraSearchResponse toSearchResponse(TipoChequeraSearch domain) {
        if (domain == null) return null;
        return TipoChequeraSearchResponse.builder()
                .tipoChequeraId(domain.getTipoChequeraId())
                .nombre(domain.getNombre())
                .prefijo(domain.getPrefijo())
                .geograficaId(domain.getGeograficaId())
                .claseChequeraId(domain.getClaseChequeraId())
                .imprimir(domain.getImprimir())
                .contado(domain.getContado())
                .multiple(domain.getMultiple())
                .emailCopia(domain.getEmailCopia())
                .search(domain.getSearch())
                .created(domain.getCreated())
                .updated(domain.getUpdated())
                .build();
    }
}
