package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.in;

public interface EnviarReciboFacturacionElectronicaUseCase {

    String enviar(Long userId, Long facturacionElectronicaId);
}
