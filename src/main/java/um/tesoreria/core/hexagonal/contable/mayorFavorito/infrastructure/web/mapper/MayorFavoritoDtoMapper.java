package um.tesoreria.core.hexagonal.contable.mayorFavorito.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.domain.model.MayorFavorito;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.infrastructure.web.dto.MayorFavoritoResponse;

@Component
public class MayorFavoritoDtoMapper {

    public MayorFavoritoResponse toResponse(MayorFavorito favorito) {
        return new MayorFavoritoResponse(favorito.getFavoritoId(), favorito.getNombre(), favorito.getCuentas());
    }
}