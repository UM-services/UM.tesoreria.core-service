package um.tesoreria.core.hexagonal.usuarios.usuario.infrastructure.persistence.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.usuarios.usuario.infrastructure.persistence.entity.UsuarioEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Repository
public class JpaUsuarioRepositoryCustomImpl implements JpaUsuarioRepositoryCustom {

    private final EntityManager entityManager;

    public JpaUsuarioRepositoryCustomImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public List<UsuarioEntity> findUsuariosBySearch(String texto) {
        return search(texto, true);
    }

    @Override
    public List<UsuarioEntity> findAllBySearch(String texto) {
        return search(texto, false);
    }

    private List<UsuarioEntity> search(String texto, boolean soloActivos) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<UsuarioEntity> query = cb.createQuery(UsuarioEntity.class);
        Root<UsuarioEntity> usuario = query.from(UsuarioEntity.class);

        List<Predicate> predicates = new ArrayList<>();
        if (soloActivos) {
            predicates.add(cb.equal(usuario.get("activo"), (byte) 1));
        }
        if (texto != null) {
            String patron = "%" + texto.toLowerCase(Locale.ROOT) + "%";
            predicates.add(cb.or(
                    cb.like(cb.lower(usuario.get("login")), patron),
                    cb.like(cb.lower(usuario.get("nombre")), patron)));
        }
        query.select(usuario).where(predicates.toArray(Predicate[]::new));
        return entityManager.createQuery(query).getResultList();
    }

}
