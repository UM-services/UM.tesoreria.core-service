package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out;

import java.util.function.Supplier;

public interface FacturacionElectronicaLoteAuditoriaPort {

    <T> T ejecutarEnLote(String scope, Supplier<T> accion);
}
