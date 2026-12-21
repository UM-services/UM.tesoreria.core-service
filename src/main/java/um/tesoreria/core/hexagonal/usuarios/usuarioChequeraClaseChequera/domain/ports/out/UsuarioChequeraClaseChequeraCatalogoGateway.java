package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.domain.ports.out;

import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.domain.model.ClaseChequeraResumen;

import java.util.List;
import java.util.Optional;

public interface UsuarioChequeraClaseChequeraCatalogoGateway {
    boolean existsUsuario(Long userId);

    Optional<ClaseChequeraResumen> findClaseChequera(Integer claseChequeraId);

    List<ClaseChequeraResumen> findAllClasesChequera();
}
