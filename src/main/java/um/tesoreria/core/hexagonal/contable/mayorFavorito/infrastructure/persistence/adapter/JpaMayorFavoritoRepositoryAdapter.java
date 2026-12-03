package um.tesoreria.core.hexagonal.contable.mayorFavorito.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.domain.model.MayorFavorito;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.domain.ports.out.MayorFavoritoRepository;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.infrastructure.persistence.entity.MayorFavoritoEntity;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.infrastructure.persistence.repository.JpaMayorFavoritoRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaMayorFavoritoRepositoryAdapter implements MayorFavoritoRepository {

    private final JpaMayorFavoritoRepository repository;

    @Override
    @Transactional(readOnly = true)
    public List<MayorFavorito> findByUsuarioId(Long usuarioId) {
        return repository.findByUsuarioIdOrderByNombreAsc(usuarioId).stream().map(this::toDomain).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<MayorFavorito> findByIdAndUsuarioId(Long favoritoId, Long usuarioId) {
        return repository.findByFavoritoIdAndUsuarioId(favoritoId, usuarioId).map(this::toDomain);
    }

    @Override
    public boolean existsByUsuarioIdAndNombre(Long usuarioId, String nombre) {
        return repository.existsByUsuarioIdAndNombreIgnoreCase(usuarioId, nombre);
    }

    @Override
    @Transactional
    public MayorFavorito save(MayorFavorito favorito) {
        return toDomain(repository.saveAndFlush(toEntity(favorito)));
    }

    @Override
    @Transactional
    public void deleteById(Long favoritoId) {
        repository.deleteById(favoritoId);
    }

    private MayorFavoritoEntity toEntity(MayorFavorito favorito) {
        return MayorFavoritoEntity.builder()
                .favoritoId(favorito.getFavoritoId())
                .usuarioId(favorito.getUsuarioId())
                .nombre(favorito.getNombre())
                .cuentas(new ArrayList<>(favorito.getCuentas()))
                .build();
    }

    private MayorFavorito toDomain(MayorFavoritoEntity entity) {
        return MayorFavorito.builder()
                .favoritoId(entity.getFavoritoId())
                .usuarioId(entity.getUsuarioId())
                .nombre(entity.getNombre())
                .cuentas(new ArrayList<>(entity.getCuentas()))
                .build();
    }
}