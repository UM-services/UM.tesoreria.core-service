package um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.in;

import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoPeriodo;

import java.util.List;

public interface ContratoPeriodoUseCase {
    List<ContratoPeriodo> findAllByContrato(Long contratoId);
    List<ContratoPeriodo> findAllByContratoFactura(Long contratoFacturaId);
    List<ContratoPeriodo> findAllPendienteByContrato(Long contratoId);
    List<ContratoPeriodo> findAllMarcadoByContrato(Long contratoId);
    List<ContratoPeriodo> findAllByPeriodo(Integer anho, Integer mes);
    ContratoPeriodo findByContratoPeriodoId(Long contratoPeriodoId);
    ContratoPeriodo findByPeriodo(Long contratoId, Integer anho, Integer mes);
    ContratoPeriodo add(ContratoPeriodo contratoPeriodo);
    ContratoPeriodo update(ContratoPeriodo newcontratoperiodo, Long contratoperiodoId);
    List<ContratoPeriodo> saveAll(List<ContratoPeriodo> periodos);
    void deleteByContratoPeriodoId(Long contratoPeriodoId);
}
