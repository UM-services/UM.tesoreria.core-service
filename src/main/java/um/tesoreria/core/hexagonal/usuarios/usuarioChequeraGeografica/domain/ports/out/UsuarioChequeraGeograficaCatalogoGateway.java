package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.domain.ports.out;

import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.domain.model.GeograficaResumen;

import java.util.List;
import java.util.Optional;

public interface UsuarioChequeraGeograficaCatalogoGateway {
    boolean existsUsuario(Long userId);

    Optional<GeograficaResumen> findGeografica(Integer geograficaId);

    List<GeograficaResumen> findAllGeograficas();
}
