package um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DebitoChequeraEstado {

    private Integer productoId;
    private Integer alternativaId;
    private Integer cuotaId;
    private Integer debitoTipoId;
    private String cbu;
    private OffsetDateTime fechaVencimiento;
    private OffsetDateTime fechaEnvio;
    private Byte rechazado;
    private String motivoRechazo;
}
