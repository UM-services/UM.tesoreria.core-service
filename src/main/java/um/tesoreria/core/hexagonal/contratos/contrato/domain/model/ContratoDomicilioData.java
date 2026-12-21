package um.tesoreria.core.hexagonal.contratos.contrato.domain.model;

public record ContratoDomicilioData(String calle, String puerta, String piso, String dpto, String codigoPostal,
                                    String telefono, Integer provinciaId) {
}
