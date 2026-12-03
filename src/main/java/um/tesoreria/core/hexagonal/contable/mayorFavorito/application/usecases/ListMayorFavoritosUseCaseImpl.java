package um.tesoreria.core.hexagonal.contable.mayorFavorito.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.domain.model.MayorFavorito;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.domain.ports.in.ListMayorFavoritosUseCase;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.domain.ports.out.MayorFavoritoRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ListMayorFavoritosUseCaseImpl implements ListMayorFavoritosUseCase {

    private final MayorFavoritoRepository repository;

    @Override
    public List<MayorFavorito> listar(Long usuarioId) {
        if (usuarioId == null) {
            throw new IllegalArgumentException("Falta la identidad del usuario");
        }
        return repository.findByUsuarioId(usuarioId);
    }
}