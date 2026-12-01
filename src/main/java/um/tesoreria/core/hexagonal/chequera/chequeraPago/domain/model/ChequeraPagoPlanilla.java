package um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Fila plana de la planilla de pagos. Evita serializar el grafo completo de
 * chequera/cuota/serie/persona/domicilio para reportes de volumen.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChequeraPagoPlanilla {

    private Long chequeraPagoId;
    private Integer facultadId;
    private String facultadNombre;
    private Integer tipoChequeraId;
    private String tipoChequeraNombre;
    private Long chequeraSerieId;
    private Integer lectivoId;
    private String lectivoNombre;
    private Integer geograficaId;
    private String geograficaNombre;
    private BigDecimal personaId;
    private Integer documentoId;
    private String apellido;
    private String nombre;
    private Integer mes;
    private Integer anho;
    private OffsetDateTime fecha;
    private BigDecimal importe;
    private String tipoPagoNombre;
    private String emailInstitucional;
    private String emailPersonal;

}
