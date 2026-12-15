package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out;

public interface ValidadorEmailPort {

    boolean esValido(String email);
}
