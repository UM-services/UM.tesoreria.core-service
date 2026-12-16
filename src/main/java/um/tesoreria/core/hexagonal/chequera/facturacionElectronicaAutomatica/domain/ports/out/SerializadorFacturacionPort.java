package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.ports.out;

public interface SerializadorFacturacionPort {

    String serializar(Object valor);
}
