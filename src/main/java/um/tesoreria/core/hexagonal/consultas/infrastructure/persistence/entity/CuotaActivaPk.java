package um.tesoreria.core.hexagonal.consultas.infrastructure.persistence.entity;

import lombok.Data;

import java.io.Serializable;

@Data
public class CuotaActivaPk implements Serializable {

    private static final long serialVersionUID = 4590239810374412841L;

    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private Integer productoId;
    private Integer alternativaId;
    private Integer cuotaId;

}
