package um.tesoreria.core.hexagonal.chequera.proceso.infrastructure.web.dto;

import java.time.OffsetDateTime;

public record ProcesoResponse(Long procesoId,
                              Integer lectivoId,
                              Integer facultadId,
                              Integer geograficaId,
                              Integer claseChequeraId,
                              String origen,
                              boolean soloNoEnviadas,
                              boolean codigoBarras,
                              String estado,
                              Long jobEmisionId,
                              Long jobDebitosId,
                              Long jobMailingId,
                              int totalBorradores,
                              int emitidasOk,
                              int emitidasOmitidas,
                              int emitidasError,
                              int debitosOk,
                              int debitosError,
                              int enviadasOk,
                              int enviadasOmitidas,
                              int enviadasError,
                              Long usuarioId,
                              String usuarioLogin,
                              OffsetDateTime iniciado,
                              OffsetDateTime finalizado,
                              String mensaje) {
}
