package um.tesoreria.core.hexagonal.extern.guarani.cursada.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.extern.guarani.cursada.domain.model.InscripcionMateriasGuarani;
import um.tesoreria.core.hexagonal.extern.guarani.cursada.domain.ports.in.FindInscripcionesGuaraniUseCase;
import um.tesoreria.core.hexagonal.extern.guarani.cursada.domain.ports.out.FindInscripcionesGuaraniPort;

import java.util.List;

@Component
@RequiredArgsConstructor
public class FindInscripcionesGuaraniUseCaseImpl implements FindInscripcionesGuaraniUseCase {

    private final FindInscripcionesGuaraniPort findInscripcionesGuaraniPort;

    @Override
    public List<InscripcionMateriasGuarani> findByDocumentoAndAnioAcademico(
            String nroDocumento, Integer anioAcademico, Integer responsableAcademica) {
        return findInscripcionesGuaraniPort.findByDocumentoAndAnioAcademico(
                nroDocumento, anioAcademico, responsableAcademica);
    }
}
