package um.tesoreria.core.hexagonal.chequera.baja.domain.model;

public record CuotaProcesoBaja(Long chequeraCuotaId, Integer facultadId, Integer tipoChequeraId,
                               Long chequeraSerieId, Integer productoId, Integer alternativaId,
                               Integer cuotaId, Integer mes, Integer anho) {
}
