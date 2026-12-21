package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Read model de {@code vw_chequera_alta}. Sólo IDs y escalares; los nombres y datos de
 * composición se resuelven por puertos públicos del slice.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChequeraSerieAlta {
    private Long chequeraId;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private BigDecimal personaId;
    private Integer documentoId;
    private Integer lectivoId;
    private Integer arancelTipoId;
    private Integer cursoId;
    private Integer asentado;
    private Integer geograficaId;
    private OffsetDateTime fecha;
    private Integer cuotasPagadas;
    private String observaciones;
    private Integer alternativaId;
    private Byte algoPagado;
    private Integer tipoImpresionId;
    private Byte flagPayperTic;
    private String usuarioId;
    private Byte enviado;

    private String facultadNombre;
    private String tipoChequeraNombre;
    private String personaApellido;
    private String personaNombre;
    private String domicilioEmailPersonal;
    private String domicilioEmailInstitucional;
    private String lectivoNombre;
    private String arancelTipoDescripcion;
    private String geograficaNombre;

    public String getPersonaApellidoNombre() {
        String ap = personaApellido == null ? "" : personaApellido;
        String no = personaNombre == null ? "" : personaNombre;
        return (ap + ", " + no).replaceAll("^,\\s*", "").trim();
    }
}
