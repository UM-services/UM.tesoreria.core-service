package um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.ArancelCalculo;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.CalcularArancelCommand;

public interface CalcularArancelUseCase {
    ArancelCalculo calcular(CalcularArancelCommand command);

    ArancelCalculo calcularAlumno(String documento, Integer anioAcademico, Integer responsableAcademicaId,
                                  Integer ubicacionId, Integer planVersion);
}
