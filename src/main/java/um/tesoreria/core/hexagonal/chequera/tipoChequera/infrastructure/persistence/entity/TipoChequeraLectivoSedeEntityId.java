package um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.entity;

import lombok.Data;

import java.io.Serializable;

@Data
public class TipoChequeraLectivoSedeEntityId implements Serializable {
    private static final long serialVersionUID = 1L;
    private Integer tipoChequeraId;
    private Integer facultadId;
    private Integer lectivoId;
    private Integer geograficaId;
}
