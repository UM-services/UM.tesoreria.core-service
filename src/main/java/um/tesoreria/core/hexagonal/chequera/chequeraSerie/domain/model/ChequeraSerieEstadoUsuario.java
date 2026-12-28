package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Proyección plana del estado de una chequera para la consulta paginada por usuario.
 * Contiene sólo escalares y los nombres resueltos por join, sin entidades ni asociaciones JPA.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChequeraSerieEstadoUsuario {

    private Long chequeraId;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private BigDecimal personaId;
    private Integer documentoId;
    private Integer lectivoId;
    private Integer geograficaId;
    private Integer alternativaId;
    private BigDecimal becaPorcentaje;
    private Byte hpum;
    private Byte asentado;
    private Byte enviado;
    private Byte retenida;
    private String facultadNombre;
    private String tipoChequeraNombre;
    private String personaApellido;
    private String personaNombre;

}
