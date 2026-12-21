package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.repository;

import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.FacultadSedeChequera;

import java.util.List;

public interface JpaChequeraSerieRepositoryCustom {

    List<FacultadSedeChequera> findAllFacultadSedeByLectivo(Integer lectivoId);

}
