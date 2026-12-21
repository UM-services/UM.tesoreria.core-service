package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception.ChequeraFacturacionElectronicaException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DelegacionFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.DelegacionFacturacionElectronicaRepository;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.entity.ChequeraFacturacionElectronicaEntity;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.mapper.ChequeraFacturacionElectronicaMapper;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.repository.JpaChequeraFacturacionElectronicaRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DelegacionFacturacionElectronicaAdapter implements DelegacionFacturacionElectronicaRepository {

    private final JpaChequeraFacturacionElectronicaRepository repository;
    private final ChequeraFacturacionElectronicaMapper mapper;

    @Override
    public Optional<DelegacionFacturacionElectronica> findByChequeraId(Long chequeraId) {
        return repository.findByChequeraId(chequeraId).map(mapper::toDomain);
    }

    @Override
    public DelegacionFacturacionElectronica save(DelegacionFacturacionElectronica delegacion) {
        ChequeraFacturacionElectronicaEntity entity;
        if (delegacion.getChequeraFacturacionElectronicaId() == null) {
            entity = new ChequeraFacturacionElectronicaEntity();
        } else {
            entity = repository.findByChequeraFacturacionElectronicaId(delegacion.getChequeraFacturacionElectronicaId())
                    .orElseThrow(() -> new ChequeraFacturacionElectronicaException(
                            delegacion.getChequeraFacturacionElectronicaId()));
        }
        entity.setChequeraFacturacionElectronicaId(delegacion.getChequeraFacturacionElectronicaId());
        entity.setChequeraId(delegacion.getChequeraId());
        entity.setCuit(valor(delegacion.getCuit()));
        entity.setRazonSocial(valor(delegacion.getRazonSocial()));
        entity.setDomicilio(valor(delegacion.getDomicilio()));
        entity.setEmail(valor(delegacion.getEmail()));
        entity.setCondicionIva(valor(delegacion.getCondicionIva()));
        return mapper.toDomain(repository.save(entity));
    }

    @Override
    public void deleteById(Long chequeraFacturacionElectronicaId) {
        repository.deleteByChequeraFacturacionElectronicaId(chequeraFacturacionElectronicaId);
    }

    private String valor(String value) {
        return value == null ? "" : value;
    }

}
