package um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.out;

import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoPeriodo;

import java.util.List;
import java.util.Optional;

public interface ContratoPeriodoRepository {
    List<ContratoPeriodo> findAllByContratoId(Long contratoId);
    List<ContratoPeriodo> findAllByContratoFacturaId(Long contratoFacturaId);
    List<ContratoPeriodo> findAllByContratoIdAndContratoFacturaIdIsNullAndContratoChequeIdIsNull(Long contratoId);
    List<ContratoPeriodo> findAllByContratoIdAndMarcaTemporal(Long contratoId, Byte marcaTemporal);
    List<ContratoPeriodo> findAllByAnhoAndMes(Integer anho, Integer mes);
    Optional<ContratoPeriodo> findByContratoIdAndAnhoAndMes(Long contratoId, Integer anho, Integer mes);
    Optional<ContratoPeriodo> findByContratoPeriodoId(Long contratoPeriodoId);
    ContratoPeriodo save(ContratoPeriodo periodo);
    List<ContratoPeriodo> saveAll(List<ContratoPeriodo> periodos);
    void deleteByContratoPeriodoId(Long contratoPeriodoId);
}
