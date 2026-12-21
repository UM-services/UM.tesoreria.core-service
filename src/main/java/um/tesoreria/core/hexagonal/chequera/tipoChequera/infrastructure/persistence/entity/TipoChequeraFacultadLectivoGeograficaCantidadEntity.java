package um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;
import org.springframework.data.annotation.Immutable;

@Data
@Entity
@Table(name = "vw_tipo_chequera_facultad_lectivo_geografica_cantidad")
@Immutable
@NoArgsConstructor
@AllArgsConstructor
public class TipoChequeraFacultadLectivoGeograficaCantidadEntity {

    @Id
    private String uniqueId;
    private Integer facultadId;
    private Integer lectivoId;
    private Integer geograficaId;
    private Integer tipoChequeraId;
    private String nombre = "";
    private int cantidad = 0;

}
