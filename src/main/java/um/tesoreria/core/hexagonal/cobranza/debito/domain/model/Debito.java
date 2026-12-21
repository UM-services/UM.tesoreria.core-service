package um.tesoreria.core.hexagonal.cobranza.debito.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Debito {

    private Long debitoId;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private Long chequeraId;
    private Integer productoId;
    private Integer alternativaId;
    private Integer cuotaId;
    private OffsetDateTime fechaVencimiento;
    private OffsetDateTime fechaBaja;
    private Integer debitoTipoId;
    private String cbu;
    private String numeroTarjeta;
    @Builder.Default
    private String observaciones = "";
    private OffsetDateTime fechaEnvio;
    @Builder.Default
    private Byte rechazado = 0;
    @Builder.Default
    private String motivoRechazo = "";
    private Long archivoBancoId;
    private LocalDateTime created;
    private LocalDateTime updated;

    public String chequeraKey() {
        return this.facultadId + "." + this.tipoChequeraId + "." + this.chequeraSerieId;
    }

    public String cuotaKey() {
        return this.chequeraKey() + "." + this.productoId + "." + this.alternativaId + "." + this.cuotaId;
    }
}
