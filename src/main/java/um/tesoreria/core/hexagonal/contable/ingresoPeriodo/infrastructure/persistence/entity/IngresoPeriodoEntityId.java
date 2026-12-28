package um.tesoreria.core.hexagonal.contable.ingresoPeriodo.infrastructure.persistence.entity;

import lombok.Data;

import java.io.Serializable;

@Data
public class IngresoPeriodoEntityId implements Serializable {
    private static final long serialVersionUID = 1L;
    private Integer facultadId;
    private Integer geograficaId;
    private Integer tipopagoId;
    private Integer mes;
    private Integer anho;
}
