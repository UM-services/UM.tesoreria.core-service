package um.tesoreria.core.hexagonal.chequera.carreraChequera.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.carreraChequera.domain.model.CarreraChequera;
import java.util.List;
import java.util.Optional;

public interface CarreraChequeraRepository {

    List<CarreraChequera> findAllByFacultadIdAndLectivoIdAndGeograficaIdAndClaseChequeraIdAndCurso(Integer facultadId,
            Integer lectivoId, Integer geograficaId, Integer claseChequeraId, Integer curso);
    Optional<CarreraChequera> findByCarreraChequeraId(Long carreraChequeraId);
    Optional<CarreraChequera> findByFacultadIdAndLectivoIdAndPlanIdAndCarreraIdAndClaseChequeraIdAndCursoAndGeograficaId(
            Integer facultadId, Integer lectivoId, Integer planId, Integer carreraId, Integer claseChequeraId,
            Integer curso, Integer geograficaId);
    CarreraChequera save(CarreraChequera carreraChequera);

}
