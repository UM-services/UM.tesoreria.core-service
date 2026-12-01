package um.tesoreria.core.hexagonal.chequera.envio.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record BandejaEnvioItemResponse(
        Long chequeraId,
        String numero,
        Integer facultadId,
        Integer tipoChequeraId,
        Long chequeraSerieId,
        Integer geograficaId,
        BigDecimal personaId,
        Integer documentoId,
        String personaNombre,
        String tipoChequera,
        String emailPersonal,
        String emailInstitucional,
        boolean emailPersonalValido,
        boolean emailInstitucionalValido,
        String estado,
        String motivo,
        OffsetDateTime fechaEnvio,
        String origen,
        int intentos,
        String ultimoError) {
}
