package um.tesoreria.core.hexagonal.extern.facultad.modelo.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InscripcionFacultad {

    private Integer facultadId;
    private BigDecimal personaId;
    private Integer documentoId;
    private Integer lectivoId;
    private Long inscripcionId;
    private OffsetDateTime fecha;
    private String chequera = "";
    private String matricula = "";
    private long factura = 0L;
    private int curso = 0;
    private Integer planId;
    private Integer carreraId;
    private Integer geograficaId;
    private byte asentado = 0;
    private byte provisoria = 0;
    private int cohorte = 0;
    private byte remota = 0;
    private byte imprimir = 0;
    private int edad = 0;
    private String observaciones = "";
    private int offsetpago = 0;
    private int libre = 0;
    private Integer divisionId;
    private byte debematricula = 0;

    public String getPersonaKey() {
        return String.valueOf(personaId) + "." + documentoId;
    }

    public String getCarreraKey() {
        return String.valueOf(facultadId) + "." + planId + "." + carreraId;
    }

    public String getPlanKey() {
        return String.valueOf(facultadId) + "." + planId;
    }

    public String getLegajoKey() {
        return String.valueOf(facultadId) + "." + personaId + "." + documentoId;
    }

}
