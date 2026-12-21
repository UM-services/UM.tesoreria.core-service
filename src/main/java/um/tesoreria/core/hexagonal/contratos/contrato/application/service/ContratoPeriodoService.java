package um.tesoreria.core.hexagonal.contratos.contrato.application.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.contratos.contrato.application.exception.ContratoPeriodoException;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoPeriodo;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.in.ContratoPeriodoUseCase;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.out.ContratoPeriodoRepository;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContratoPeriodoService implements ContratoPeriodoUseCase {

    private final ContratoPeriodoRepository repository;

    @Override
    public List<ContratoPeriodo> findAllByContrato(Long contratoId) {
        return repository.findAllByContratoId(contratoId).stream()
                .sorted(Comparator.comparing(ContratoPeriodo::getAnho,
                                Comparator.nullsFirst(Comparator.reverseOrder()))
                        .thenComparing(ContratoPeriodo::getMes,
                                Comparator.nullsFirst(Comparator.reverseOrder())))
                .toList();
    }

    @Override
    public List<ContratoPeriodo> findAllByContratoFactura(Long contratoFacturaId) {
        return repository.findAllByContratoFacturaId(contratoFacturaId);
    }

    @Override
    public List<ContratoPeriodo> findAllPendienteByContrato(Long contratoId) {
        return repository.findAllByContratoIdAndContratoFacturaIdIsNullAndContratoChequeIdIsNull(contratoId);
    }

    @Override
    public List<ContratoPeriodo> findAllMarcadoByContrato(Long contratoId) {
        return repository.findAllByContratoIdAndMarcaTemporal(contratoId, (byte) 1);
    }

    @Override
    public List<ContratoPeriodo> findAllByPeriodo(Integer anho, Integer mes) {
        return repository.findAllByAnhoAndMes(anho, mes);
    }

    @Override
    public ContratoPeriodo findByContratoPeriodoId(Long contratoPeriodoId) {
        return repository.findByContratoPeriodoId(contratoPeriodoId)
                .orElseThrow(() -> new ContratoPeriodoException(contratoPeriodoId));
    }

    @Override
    public ContratoPeriodo findByPeriodo(Long contratoId, Integer anho, Integer mes) {
        return repository.findByContratoIdAndAnhoAndMes(contratoId, anho, mes)
                .orElseThrow(() -> new ContratoPeriodoException(contratoId, anho, mes));
    }

    @Override
    public ContratoPeriodo add(ContratoPeriodo contratoPeriodo) {
        return repository.save(contratoPeriodo);
    }

    @Override
    public ContratoPeriodo update(ContratoPeriodo newcontratoperiodo, Long contratoperiodoId) {
        return repository.findByContratoPeriodoId(contratoperiodoId).map(contratoperiodo -> {
            ContratoPeriodo actualizado = ContratoPeriodo.builder()
                    .contratoPeriodoId(contratoperiodoId).contratoId(newcontratoperiodo.getContratoId())
                    .anho(newcontratoperiodo.getAnho()).mes(newcontratoperiodo.getMes())
                    .contratoFacturaId(newcontratoperiodo.getContratoFacturaId())
                    .contratoChequeId(newcontratoperiodo.getContratoChequeId())
                    .importe(newcontratoperiodo.getImporte())
                    .marcaTemporal(newcontratoperiodo.getMarcaTemporal())
                    .created(contratoperiodo.getCreated()).updated(contratoperiodo.getUpdated()).build();
            return repository.save(actualizado);
        }).orElseThrow(() -> new ContratoPeriodoException(contratoperiodoId));
    }

    @Override
    public List<ContratoPeriodo> saveAll(List<ContratoPeriodo> periodos) {
        return repository.saveAll(periodos);
    }

    @Override
    @Transactional
    public void deleteByContratoPeriodoId(Long contratoPeriodoId) {
        repository.deleteByContratoPeriodoId(contratoPeriodoId);
    }
}
