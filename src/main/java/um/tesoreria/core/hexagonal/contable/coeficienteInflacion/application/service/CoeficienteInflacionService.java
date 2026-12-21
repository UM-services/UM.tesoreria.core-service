package um.tesoreria.core.hexagonal.contable.coeficienteInflacion.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.application.exception.CoeficienteInflacionException;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.model.CoeficienteInflacion;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.ports.in.CoeficienteInflacionUseCase;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.ports.out.CoeficienteInflacionRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CoeficienteInflacionService implements CoeficienteInflacionUseCase {

    private final CoeficienteInflacionRepository repository;

    @Override
    public List<CoeficienteInflacion> findAll() {
        return repository.findAll();
    }

    @Override
    public CoeficienteInflacion findByUnique(Integer anho, Integer mes) {
        return repository.findByAnhoAndMes(anho, mes)
                .orElseThrow(() -> new CoeficienteInflacionException(anho, mes));
    }

    @Override
    public CoeficienteInflacion add(CoeficienteInflacion coeficienteInflacion) {
        return repository.save(coeficienteInflacion);
    }

    @Override
    public CoeficienteInflacion update(CoeficienteInflacion newCoeficienteInflacion, Long coeficienteInflacionId) {
        return repository.findById(coeficienteInflacionId).map(coeficienteInflacion -> {
            CoeficienteInflacion updated = CoeficienteInflacion.builder()
                    .coeficienteinflacionId(coeficienteInflacionId)
                    .anho(newCoeficienteInflacion.getAnho())
                    .mes(newCoeficienteInflacion.getMes())
                    .coeficiente(newCoeficienteInflacion.getCoeficiente())
                    .build();
            return repository.save(updated);
        }).orElseThrow(() -> new CoeficienteInflacionException(coeficienteInflacionId));
    }

}
