package um.tesoreria.core.hexagonal.contable.mayorFavorito.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.application.exception.MayorFavoritoDuplicadoException;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.domain.model.MayorFavorito;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.domain.ports.in.CreateMayorFavoritoUseCase;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.domain.ports.out.MayorFavoritoRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class CreateMayorFavoritoUseCaseImpl implements CreateMayorFavoritoUseCase {

    /** Los números de cuenta del plan tienen 11 dígitos. */
    private static final long CUENTA_MINIMA = 10_000_000_000L;
    private static final long CUENTA_MAXIMA = 99_999_999_999L;

    private final MayorFavoritoRepository repository;

    @Override
    public MayorFavorito crear(Long usuarioId, String nombre, List<Long> cuentas) {
        if (usuarioId == null) {
            throw new IllegalArgumentException("Falta la identidad del usuario");
        }
        String nombreLimpio = nombre == null ? "" : nombre.trim();
        if (nombreLimpio.isEmpty()) {
            throw new IllegalArgumentException("El nombre del favorito es obligatorio");
        }
        if (nombreLimpio.length() > MayorFavorito.NOMBRE_MAXIMO) {
            throw new IllegalArgumentException(
                    "El nombre del favorito no puede superar los " + MayorFavorito.NOMBRE_MAXIMO + " caracteres");
        }
        List<Long> cuentasLimpias = depurar(cuentas);
        if (repository.existsByUsuarioIdAndNombre(usuarioId, nombreLimpio)) {
            throw new MayorFavoritoDuplicadoException(nombreLimpio);
        }
        return repository.save(MayorFavorito.builder()
                .usuarioId(usuarioId)
                .nombre(nombreLimpio)
                .cuentas(cuentasLimpias)
                .build());
    }

    /** Quita repetidas conservando el orden y exige cuentas de 11 dígitos. */
    private List<Long> depurar(List<Long> cuentas) {
        if (cuentas == null || cuentas.isEmpty()) {
            throw new IllegalArgumentException("El favorito necesita al menos una cuenta");
        }
        for (Long cuenta : cuentas) {
            if (cuenta == null || cuenta < CUENTA_MINIMA || cuenta > CUENTA_MAXIMA) {
                throw new IllegalArgumentException("Número de cuenta inválido: " + cuenta);
            }
        }
        return cuentas.stream().distinct().toList();
    }
}