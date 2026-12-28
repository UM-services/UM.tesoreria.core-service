package um.tesoreria.core.hexagonal.dependencias.dependencia.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import um.tesoreria.core.hexagonal.dependencias.dependencia.domain.model.DependenciaCuenta;
import um.tesoreria.core.hexagonal.dependencias.dependencia.domain.model.DependenciaFacultad;
import um.tesoreria.core.hexagonal.dependencias.dependencia.domain.model.DependenciaGeografica;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DependenciaResponse {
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
}
