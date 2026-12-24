package um.tesoreria.core.hexagonal.guarani.alumnoGuarani.domain.ports.out;

import um.tesoreria.core.hexagonal.guarani.alumnoGuarani.domain.model.PreuniversitarioChequera;

import java.math.BigDecimal;

public interface PreuniversitarioGateway {

    PreuniversitarioChequera crearChequera(Integer propuesta, Integer responsableAcademica, Integer ubicacion,
                                           BigDecimal personaId, Integer documentoId);

    String enviarChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId);

}
