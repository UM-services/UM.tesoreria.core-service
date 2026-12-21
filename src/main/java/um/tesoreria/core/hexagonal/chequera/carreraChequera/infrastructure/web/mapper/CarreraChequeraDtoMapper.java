package um.tesoreria.core.hexagonal.chequera.carreraChequera.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.domain.model.CarreraChequera;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.infrastructure.web.dto.CarreraChequeraRequest;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.infrastructure.web.dto.CarreraChequeraResponse;

@Component
public class CarreraChequeraDtoMapper {

    public CarreraChequera toDomain(CarreraChequeraRequest request) {
        if (request == null) return null;
        return CarreraChequera.builder()
                .facultadId(request.getFacultadId())
                .lectivoId(request.getLectivoId())
                .planId(request.getPlanId())
                .carreraId(request.getCarreraId())
                .claseChequeraId(request.getClaseChequeraId())
                .curso(request.getCurso())
                .geograficaId(request.getGeograficaId())
                .tipoChequeraId(request.getTipoChequeraId())
                .build();
    }

    public CarreraChequeraResponse toResponse(CarreraChequera domain) {
        if (domain == null) return null;
        return CarreraChequeraResponse.builder()
                .carreraChequeraId(domain.getCarreraChequeraId())
                .facultadId(domain.getFacultadId())
                .lectivoId(domain.getLectivoId())
                .planId(domain.getPlanId())
                .carreraId(domain.getCarreraId())
                .claseChequeraId(domain.getClaseChequeraId())
                .curso(domain.getCurso())
                .geograficaId(domain.getGeograficaId())
                .tipoChequeraId(domain.getTipoChequeraId())
                .build();
    }
}
