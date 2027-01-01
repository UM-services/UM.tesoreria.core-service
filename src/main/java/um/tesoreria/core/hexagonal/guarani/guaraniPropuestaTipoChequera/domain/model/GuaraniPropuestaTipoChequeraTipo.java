package um.tesoreria.core.hexagonal.guarani.guaraniPropuestaTipoChequera.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GuaraniPropuestaTipoChequeraTipo {

    private Integer tipoChequeraId;
    private String nombre;
    private String prefijo;
    private Integer geograficaId;
    private Integer claseChequeraId;
    private Byte imprimir;
    private Byte contado;
    private Byte multiple;
    private String emailCopia;
    private GuaraniPropuestaTipoChequeraGeografica geografica;
    private GuaraniPropuestaTipoChequeraClase claseChequera;

}
