package um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GeograficaImputacion {
    private Integer geograficaId;
    private String nombre;
    private Byte sinChequera;
}
