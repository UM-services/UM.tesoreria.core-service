package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DelegacionFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.DelegacionFacturacionElectronicaRepository;
import um.tesoreria.core.kotlin.model.ChequeraFacturacionElectronica;
import um.tesoreria.core.service.ChequeraFacturacionElectronicaService;

import java.util.Optional;

/**
 * Adaptador de delegación fiscal sobre el servicio legacy de chequeraFacturacionElectronica.
 * Acoplamiento controlado con la capa de servicio existente (decisión D2 del plan).
 */
@Component
@RequiredArgsConstructor
public class DelegacionFacturacionElectronicaAdapter implements DelegacionFacturacionElectronicaRepository {

    private final ChequeraFacturacionElectronicaService legacyService;

    @Override
    public Optional<DelegacionFacturacionElectronica> findByChequeraId(Long chequeraId) {
        return legacyService.findOptionalByChequeraId(chequeraId).map(this::toDomain);
    }

    @Override
    public DelegacionFacturacionElectronica save(DelegacionFacturacionElectronica delegacion) {
        ChequeraFacturacionElectronica entity = new ChequeraFacturacionElectronica(
                delegacion.getChequeraFacturacionElectronicaId(),
                delegacion.getChequeraId(),
                valor(delegacion.getCuit()),
                valor(delegacion.getRazonSocial()),
                valor(delegacion.getDomicilio()),
                valor(delegacion.getEmail()),
                valor(delegacion.getCondicionIva()));
        ChequeraFacturacionElectronica guardada = delegacion.getChequeraFacturacionElectronicaId() == null
                ? legacyService.add(entity)
                : legacyService.update(entity, delegacion.getChequeraFacturacionElectronicaId());
        return toDomain(guardada);
    }

    @Override
    public void deleteById(Long chequeraFacturacionElectronicaId) {
        legacyService.deleteByChequeraFacturacionElectronicaId(chequeraFacturacionElectronicaId);
    }

    private DelegacionFacturacionElectronica toDomain(ChequeraFacturacionElectronica entity) {
        if (entity == null) {
            return null;
        }
        return DelegacionFacturacionElectronica.builder()
                .chequeraFacturacionElectronicaId(entity.getChequeraFacturacionElectronicaId())
                .chequeraId(entity.getChequeraId())
                .cuit(valor(entity.getCuit()))
                .razonSocial(valor(entity.getRazonSocial()))
                .domicilio(valor(entity.getDomicilio()))
                .email(valor(entity.getEmail()))
                .condicionIva(valor(entity.getCondicionIva()))
                .build();
    }

    private String valor(String value) {
        return value == null ? "" : value;
    }
}
