package um.tesoreria.core.hexagonal.extern.facultad.modelo.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TituloEntregaFacultad {

    private BigDecimal personaId;
    private Integer documentoId;
    private Integer facultadId;
    private Integer planId;
    private Integer carreraId;
    private Long tituloentregaId;
    private OffsetDateTime inicio;
    private OffsetDateTime entrega;
    private Long folio;
    private Integer libro;
    private String ministerio;
    private String formula;
    private String titulogrado;
    private String titulotrabajo;
    private BigDecimal personaIdasesor;
    private Integer documentoIdasesor;
    private OffsetDateTime fechaultima;
    private String materiaIdultima;
    private String libroultima;
    private Long folioultima;
    private Integer geograficaId;

}
