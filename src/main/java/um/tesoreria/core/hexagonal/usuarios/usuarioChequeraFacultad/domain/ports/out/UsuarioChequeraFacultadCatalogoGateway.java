package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.ports.out;

import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.model.FacultadResumen;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.model.UsuarioResumen;

import java.util.List;
import java.util.Optional;

public interface UsuarioChequeraFacultadCatalogoGateway {
    Optional<UsuarioResumen> findUsuario(Long userId);

    Optional<FacultadResumen> findFacultad(Integer facultadId);

    List<FacultadResumen> findAllFacultades();
}
