package um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TipoChequeraLectivoSede {
    private Integer tipoChequeraId;
    private Integer facultadId;
    private Integer lectivoId;
    private Integer geograficaId;
    private String nombre;
    private String prefijo;
    private Integer claseChequeraId;
    private Byte imprimir;
    private Byte contado;
    private String sede;
}
