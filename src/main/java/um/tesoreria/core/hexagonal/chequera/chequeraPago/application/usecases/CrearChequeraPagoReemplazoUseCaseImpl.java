package um.tesoreria.core.hexagonal.chequera.chequeraPago.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPago;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.CreateChequeraPagoUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.CrearChequeraPagoReemplazoUseCase;

@Component
@RequiredArgsConstructor
public class CrearChequeraPagoReemplazoUseCaseImpl implements CrearChequeraPagoReemplazoUseCase {

    private final CreateChequeraPagoUseCase createChequeraPagoUseCase;

    @Override
    public void crear(Solicitud s) {
        createChequeraPagoUseCase.createChequeraPago(ChequeraPago.builder()
                .facultadId(s.facultadId())
                .tipoChequeraId(s.tipoChequeraId())
                .chequeraSerieId(s.chequeraSerieId())
                .productoId(s.productoId())
                .alternativaId(s.alternativaId())
                .cuotaId(s.cuotaId())
                .orden(s.orden())
                .mes(s.mes())
                .anho(s.anho())
                .fecha(s.fecha())
                .acreditacion(s.acreditacion())
                .importe(s.importe())
                .path(s.path())
                .archivo(s.archivo())
                .observaciones(s.observaciones())
                .archivoBancoId(s.archivoBancoId())
                .archivoBancoIdAcreditacion(s.archivoBancoIdAcreditacion())
                .verificador(s.verificador())
                .tipoPagoId(s.tipoPagoId())
                .build());
    }
}
