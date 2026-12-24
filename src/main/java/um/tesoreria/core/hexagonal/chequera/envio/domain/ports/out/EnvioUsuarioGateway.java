package um.tesoreria.core.hexagonal.chequera.envio.domain.ports.out;

public interface EnvioUsuarioGateway {

    String findLoginByUserId(Long userId);

}
