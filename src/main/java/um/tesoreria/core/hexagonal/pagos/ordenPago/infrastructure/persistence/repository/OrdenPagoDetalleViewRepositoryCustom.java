package um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.persistence.repository;

import um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.persistence.entity.OrdenPagoDetalleViewEntity;

import java.util.List;

public interface OrdenPagoDetalleViewRepositoryCustom {

    List<OrdenPagoDetalleViewEntity> findAllByStrings(List<String> conditions);

}
