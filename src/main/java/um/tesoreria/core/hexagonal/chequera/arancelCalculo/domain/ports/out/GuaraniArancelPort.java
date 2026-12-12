package um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.ArancelInput;

public interface GuaraniArancelPort {
    ArancelInput getInput(String documento, Integer anioAcademico, Integer responsableAcademicaId,
                          Integer ubicacionId, Integer planVersion);
}
