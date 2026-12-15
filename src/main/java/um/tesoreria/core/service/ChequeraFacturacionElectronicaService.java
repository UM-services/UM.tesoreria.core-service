package um.tesoreria.core.service;

import tools.jackson.databind.DeserializationFeature;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;
import lombok.extern.slf4j.Slf4j;
import um.tesoreria.core.exception.ChequeraFacturacionElectronicaException;
import um.tesoreria.core.kotlin.model.ChequeraFacturacionElectronica;
import um.tesoreria.core.repository.ChequeraFacturacionElectronicaRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Slf4j
public class ChequeraFacturacionElectronicaService {

    private final ChequeraFacturacionElectronicaRepository repository;

    public ChequeraFacturacionElectronicaService(ChequeraFacturacionElectronicaRepository repository) {
        this.repository = repository;
    }

    public Optional<ChequeraFacturacionElectronica> findOptionalByChequeraId(Long chequeraId) {
        return repository.findByChequeraId(chequeraId);
    }

    public ChequeraFacturacionElectronica findByChequeraId(Long chequeraId) {
        var chequeraFacturacionElectronica = repository.findByChequeraId(chequeraId).orElseThrow(() -> new ChequeraFacturacionElectronicaException(chequeraId, true));
        try {
            log.debug("ChequeraFacturacionElectronica -> {}", JsonMapper.builder().disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES).findAndAddModules().build().writerWithDefaultPrettyPrinter().writeValueAsString(chequeraFacturacionElectronica));
        } catch (JacksonException e) {
            log.debug("ChequeraFacturacionElectronica -> {}", e.getMessage());
        }
        return chequeraFacturacionElectronica;
    }

    public ChequeraFacturacionElectronica add(ChequeraFacturacionElectronica chequeraFacturacionElectronica) {
        return repository.save(chequeraFacturacionElectronica);
    }

    public ChequeraFacturacionElectronica update(ChequeraFacturacionElectronica newChequeraFacturacionElectronica, Long chequeraFacturacionElectronicaId) {
        return repository.findByChequeraFacturacionElectronicaId(chequeraFacturacionElectronicaId).map(chequeraFacturacionElectronica -> {
            chequeraFacturacionElectronica = new ChequeraFacturacionElectronica(chequeraFacturacionElectronicaId, newChequeraFacturacionElectronica.getChequeraId(), newChequeraFacturacionElectronica.getCuit(), newChequeraFacturacionElectronica.getRazonSocial(), newChequeraFacturacionElectronica.getDomicilio(), newChequeraFacturacionElectronica.getEmail(), newChequeraFacturacionElectronica.getCondicionIva());
            chequeraFacturacionElectronica = repository.save(chequeraFacturacionElectronica);
            return chequeraFacturacionElectronica;
        }).orElseThrow(() -> new ChequeraFacturacionElectronicaException(chequeraFacturacionElectronicaId));
    }

    @Transactional
    public void deleteByChequeraFacturacionElectronicaId(Long chequeraFacturacionElectronicaId) {
        repository.deleteByChequeraFacturacionElectronicaId(chequeraFacturacionElectronicaId);
    }
}
