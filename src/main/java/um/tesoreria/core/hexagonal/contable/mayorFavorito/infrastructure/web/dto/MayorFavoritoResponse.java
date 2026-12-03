package um.tesoreria.core.hexagonal.contable.mayorFavorito.infrastructure.web.dto;

import java.util.List;

public record MayorFavoritoResponse(Long favoritoId, String nombre, List<Long> cuentas) {
}