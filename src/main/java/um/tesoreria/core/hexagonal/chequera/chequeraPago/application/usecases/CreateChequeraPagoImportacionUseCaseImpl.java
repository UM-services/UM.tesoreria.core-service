package um.tesoreria.core.hexagonal.chequera.chequeraPago.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPago;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.CreateChequeraPagoImportacionUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.CreateChequeraPagoUseCase;

@Component
@RequiredArgsConstructor
public class CreateChequeraPagoImportacionUseCaseImpl implements CreateChequeraPagoImportacionUseCase {

    private final CreateChequeraPagoUseCase createChequeraPagoUseCase;

    @Override
    public Long createChequeraPago(Request request) {
        ChequeraPago created = createChequeraPagoUseCase.createChequeraPago(ChequeraPago.builder()
                .facultadId(request.facultadId())
                .tipoChequeraId(request.tipoChequeraId())
                .chequeraSerieId(request.chequeraSerieId())
                .productoId(request.productoId())
                .alternativaId(request.alternativaId())
                .cuotaId(request.cuotaId())
                .orden(request.orden())
                .mes(request.mes())
                .anho(request.anho())
                .fecha(request.fecha())
                .acreditacion(request.acreditacion())
                .importe(request.importe())
                .path(request.path())
                .archivo(request.archivo())
                .observaciones(request.observaciones())
                .archivoBancoId(request.archivoBancoId())
                .archivoBancoIdAcreditacion(request.archivoBancoIdAcreditacion())
                .verificador(request.verificador())
                .tipoPagoId(request.tipoPagoId())
                .build());
        return created.getChequeraPagoId();
    }
}
