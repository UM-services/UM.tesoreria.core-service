package um.tesoreria.core.hexagonal.chequera.envio.domain.ports.out;

/** Validación de alcance por sede que necesita el reenvío manual de chequeras. */
public interface EnvioSedeAccessGateway {

    String validarChequeraYObtenerLogin(Long userId, Integer facultadId, Integer tipoChequeraId,
                                        Long chequeraSerieId);

}
