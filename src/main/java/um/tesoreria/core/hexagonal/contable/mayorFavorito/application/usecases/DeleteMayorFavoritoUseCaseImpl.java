package um.tesoreria.core.hexagonal.contable.mayorFavorito.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.application.exception.MayorFavoritoNoEncontradoException;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.domain.ports.in.DeleteMayorFavoritoUseCase;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.domain.ports.out.MayorFavoritoRepository;

@Component
@RequiredArgsConstructor
public class DeleteMayorFavoritoUseCaseImpl implements DeleteMayorFavoritoUseCase {

    private final MayorFavoritoRepository repository;

    @Override
    public void eliminar(Long usuarioId, Long favoritoId) {
        if (usuarioId == null) {
            throw new IllegalArgumentException("Falta la identidad del usuario");
        }
        repository.findByIdAndUsuarioId(favoritoId, usuarioId)
                .orElseThrow(() -> new MayorFavoritoNoEncontradoException(favoritoId));
        repository.deleteById(favoritoId);
    }
}