package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.CreateChequeraSerieUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.CrearChequeraSerieReemplazoUseCase;

@Component
@RequiredArgsConstructor
public class CrearChequeraSerieReemplazoUseCaseImpl implements CrearChequeraSerieReemplazoUseCase {

    private final CreateChequeraSerieUseCase createChequeraSerieUseCase;

    @Override
    public Long crear(Solicitud solicitud) {
        ChequeraSerie guardada = createChequeraSerieUseCase.create(ChequeraSerie.builder()
                .facultadId(solicitud.facultadId())
                .tipoChequeraId(solicitud.tipoChequeraId())
                .chequeraSerieId(solicitud.chequeraSerieId())
                .personaId(solicitud.personaId())
                .documentoId(solicitud.documentoId())
                .lectivoId(solicitud.lectivoId())
                .arancelTipoId(solicitud.arancelTipoId())
                .cursoId(solicitud.cursoId())
                .asentado(solicitud.asentado())
                .geograficaId(solicitud.geograficaId())
                .fecha(solicitud.fecha())
                .cuotasPagadas(solicitud.cuotasPagadas())
                .observaciones(solicitud.observaciones())
                .alternativaId(solicitud.alternativaId())
                .algoPagado(solicitud.algoPagado())
                .tipoImpresionId(solicitud.tipoImpresionId())
                .usuarioId(solicitud.usuarioId())
                .build());
        return guardada.getChequeraId();
    }
}
