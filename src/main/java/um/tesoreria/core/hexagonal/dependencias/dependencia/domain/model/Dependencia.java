package um.tesoreria.core.hexagonal.dependencias.dependencia.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Dependencia {
    private Integer dependenciaId;
    private String nombre;
    private String acronimo;
    private Integer facultadId;
    private Integer geograficaId;
    private BigDecimal cuentaHonorariosPagar;
    private OffsetDateTime fechaAuditoria;
    private String usuarioAuditoria;
    private DependenciaFacultad facultad;
    private DependenciaGeografica geografica;
    private DependenciaCuenta cuenta;

    public String getSedeKey() {
        return this.facultadId.toString() + "." + this.geograficaId;
    }
}
