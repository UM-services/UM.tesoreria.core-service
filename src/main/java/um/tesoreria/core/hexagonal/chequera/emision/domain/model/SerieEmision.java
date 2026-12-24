package um.tesoreria.core.hexagonal.chequera.emision.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Copia local de una serie de chequera usada por la emisión. No contiene asociaciones JPA ni
 * referencias a modelos de otros slices: los nombres se resuelven en el adaptador.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SerieEmision {

    private Long chequeraId;
    private Integer facultadId;
    private String facultadNombre;
    private Integer tipoChequeraId;
    private String tipoChequeraNombre;
    private Long chequeraSerieId;
    private Integer claseChequeraId;
    private Integer geograficaId;
    private String geograficaNombre;
    private Integer arancelTipoId;
    private String arancelTipoDescripcion;
    private Integer alternativaId;
    private Integer cursoId;
    private BigDecimal becaPorcentaje;
    private String becaResolucion;
    private OffsetDateTime becaFecha;
    private Long becaUserId;
    private OffsetDateTime fecha;
    private OffsetDateTime ultimoEnvio;
    private Byte enviado;
    private Byte retenida;
    private boolean pagada;
    private boolean deBaja;
    private OffsetDateTime bajaFecha;
    private String bajaObservaciones;

    private BigDecimal personaId;
    private Integer documentoId;
    private Integer lectivoId;
    private Byte hpum;
    private Integer cuotasPagadas;
    private Byte algoPagado;
    private Integer tipoImpresionId;
    private String usuarioId;
    private Byte asentado;
    private String observaciones;
    private Byte flagPayperTic;
    private Long version;
}
