package um.tesoreria.core.hexagonal.extern.guarani.cursada.domain.ports.in;

import um.tesoreria.core.hexagonal.extern.guarani.cursada.domain.model.InscripcionMateriasGuarani;

import java.util.List;

public interface FindInscripcionesGuaraniUseCase {
    List<InscripcionMateriasGuarani> findByDocumentoAndAnioAcademico(
            String nroDocumento, Integer anioAcademico, Integer responsableAcademica);
}
