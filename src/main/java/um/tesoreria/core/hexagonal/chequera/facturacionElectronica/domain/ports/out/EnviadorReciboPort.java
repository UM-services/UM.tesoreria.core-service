package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out;

public interface EnviadorReciboPort {

    String enviar(Long facturacionElectronicaId);
}
