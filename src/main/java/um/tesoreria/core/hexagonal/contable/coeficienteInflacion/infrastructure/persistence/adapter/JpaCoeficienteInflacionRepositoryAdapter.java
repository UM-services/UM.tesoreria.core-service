package um.tesoreria.core.hexagonal.contable.coeficienteInflacion.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.model.CoeficienteInflacion;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.ports.out.CoeficienteInflacionRepository;

import java.util.Optional;

/**
 * Persiste con la entidad y el repositorio del CRUD legacy ({@code um.tesoreria.core.model.CoeficienteInflacion}):
 * Hibernate no admite dos entidades sobre la misma tabla (falla al armar el esquema), y mientras el VB6 use el
 * CRUD legacy la tabla es una sola. Cuando se retire el legacy, esta entidad pasa al slice.
 */
@Component
@RequiredArgsConstructor
public class JpaCoeficienteInflacionRepositoryAdapter implements CoeficienteInflacionRepository {

    private final um.tesoreria.core.repository.CoeficienteInflacionRepository repository;

    @Override
    @Transactional(readOnly = true)
    public Optional<CoeficienteInflacion> findByUnique(Integer anho, Integer mes) {
        return repository.findByUnique(anho, mes).map(this::toDomain);
    }

    @Override
    @Transactional
    public CoeficienteInflacion save(CoeficienteInflacion coeficienteInflacion) {
        um.tesoreria.core.model.CoeficienteInflacion entity = coeficienteInflacion.getCoeficienteinflacionId() == null
                ? new um.tesoreria.core.model.CoeficienteInflacion()
                : repository.findById(coeficienteInflacion.getCoeficienteinflacionId())
                .orElseGet(um.tesoreria.core.model.CoeficienteInflacion::new);
        entity.setAnho(coeficienteInflacion.getAnho());
        entity.setMes(coeficienteInflacion.getMes());
        entity.setCoeficiente(coeficienteInflacion.getCoeficiente());
        return toDomain(repository.saveAndFlush(entity));
    }

    private CoeficienteInflacion toDomain(um.tesoreria.core.model.CoeficienteInflacion entity) {
        return CoeficienteInflacion.builder()
                .coeficienteinflacionId(entity.getCoeficienteinflacionId())
                .anho(entity.getAnho())
                .mes(entity.getMes())
                .coeficiente(entity.getCoeficiente())
                .build();
    }
}