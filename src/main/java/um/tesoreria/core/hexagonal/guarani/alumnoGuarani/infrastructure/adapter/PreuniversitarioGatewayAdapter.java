package um.tesoreria.core.hexagonal.guarani.alumnoGuarani.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.ports.in.MailChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.CreatePreuniversitarioChequeraUseCase;
import um.tesoreria.core.hexagonal.guarani.alumnoGuarani.domain.model.PreuniversitarioChequera;
import um.tesoreria.core.hexagonal.guarani.alumnoGuarani.domain.ports.out.PreuniversitarioGateway;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class PreuniversitarioGatewayAdapter implements PreuniversitarioGateway {

    private final CreatePreuniversitarioChequeraUseCase createPreuniversitarioChequeraUseCase;
    private final MailChequeraUseCase mailChequeraUseCase;

    @Override
    public PreuniversitarioChequera crearChequera(Integer propuesta, Integer responsableAcademica, Integer ubicacion,
                                                  BigDecimal personaId, Integer documentoId) {
        var serie = createPreuniversitarioChequeraUseCase.create(new CreatePreuniversitarioChequeraUseCase.Request(
                propuesta, responsableAcademica, ubicacion, personaId, documentoId));
        if (serie == null) {
            return null;
        }
        return new PreuniversitarioChequera(serie.getJustCreated(), serie.getFacultadId(), serie.getTipoChequeraId(),
                serie.getChequeraSerieId(), serie.getAlternativaId());
    }

    @Override
    public String enviarChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                 Integer alternativaId) {
        return mailChequeraUseCase.sendChequera(facultadId, tipoChequeraId, chequeraSerieId, alternativaId,
                false, false, false);
    }

}
