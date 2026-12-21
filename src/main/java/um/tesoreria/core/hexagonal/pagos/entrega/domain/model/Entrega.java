package um.tesoreria.core.hexagonal.pagos.entrega.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Entrega {
    private Long entregaId;
    private OffsetDateTime fecha;
    private Integer ubicacionId;
    @Builder.Default
    private String recibe = "";
    @Builder.Default
    private String observacion = "";
    private OffsetDateTime fechaContable;
    @Builder.Default
    private Integer ordenContable = 0;
    @Builder.Default
    private Byte anulada = 0;
    @Builder.Default
    private String tipo = "";
    private Long trackId;

    public Long entregaId() { return entregaId; }
    public OffsetDateTime fecha() { return fecha; }
    public Integer ubicacionId() { return ubicacionId; }
    public String recibe() { return recibe; }
    public String observacion() { return observacion; }
    public OffsetDateTime fechaContable() { return fechaContable; }
    public Integer ordenContable() { return ordenContable; }
    public Byte anulada() { return anulada; }
    public String tipo() { return tipo; }
    public Long trackId() { return trackId; }
}
