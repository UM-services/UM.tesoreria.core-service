package um.tesoreria.core.hexagonal.sheet.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.text.MessageFormat;

public final class SheetData {

    private SheetData() {
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class FacultadData {
        private Integer facultadId;
        private String nombre;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class GeograficaData {
        private Integer geograficaId;
        private String nombre;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class TipoPagoData {
        private Integer tipoPagoId;
        private String nombre;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class IngresoPeriodoData {
        private Integer facultadId;
        private Integer geograficaId;
        private Integer tipopagoId;
        private Integer cantidad;
        private BigDecimal total;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class LectivoData {
        private Integer lectivoId;
        private String nombre;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class CarreraKeyData {
        private String unified;
        private Integer facultadId;
        private Integer planId;
        private Integer carreraId;
        private String nombre;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class TipoChequeraData {
        private Integer tipoChequeraId;
        private String nombre;
        private Integer geograficaId;
        private String geograficaNombre;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ArancelTipoData {
        private Integer arancelTipoId;
        private String descripcion;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ChequeraSerieData {
        private Long chequeraId;
        private Integer facultadId;
        private Integer tipoChequeraId;
        private Long chequeraSerieId;
        private BigDecimal personaId;
        private Integer documentoId;
        private Integer lectivoId;
        private Integer arancelTipoId;
        private Integer cursoId;
        private Integer geograficaId;
        private OffsetDateTime fecha;
        private String arancelTipoDescripcion;
        private String facultadNombre;
        private String geograficaNombre;
        private String tipoChequeraNombre;

        public String getPersonaKey() {
            return this.personaId + "." + this.documentoId;
        }

        public String getFacultadKey() {
            return this.facultadId + "." + this.lectivoId + "." + this.geograficaId + "."
                    + this.getPersonaKey();
        }
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class DeudaChequeraData {
        private BigDecimal deuda;
        private Integer cuotas;
        private OffsetDateTime vencimiento1;
        private BigDecimal importe1;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class BajaData {
        private Long bajaId;
        private Long chequeraId;
        private OffsetDateTime fecha;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class LegajoKeyData {
        private String unified;
        private Long legajoId;
        private Integer facultadId;
        private Integer planId;
        private Integer carreraId;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class LegajoKeyFacultadData {
        private Long legajoId;
        private BigDecimal personaId;
        private Integer documentoId;
        private Integer facultadId;
        private Integer geograficaId;
        private Long numerolegajo;
        private Integer lectivoId;
        private OffsetDateTime fecha;
        private Integer planId;
        private Integer carreraId;
        private String contrasenha;
        private Byte intercambio;
        private String personakey;

        public String getLegajoKey() {
            return this.facultadId + "." + this.personakey;
        }
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class DomicilioKeyData {
        private String unified;
        private String emailPersonal;
        private String emailInstitucional;
        private String telefono;
        private String movil;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class PersonaKeyData {
        private String unified;
        private Long uniqueId;
        private BigDecimal personaId;
        private Integer documentoId;
        private String apellido;
        private String nombre;

        public String getApellidoNombre() {
            return this.apellido + ", " + this.nombre;
        }
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class BajaFacultadData {
        private OffsetDateTime fecha;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class LegajoSaveData {
        private Long legajoId;
        private BigDecimal personaId;
        private Integer documentoId;
        private Integer facultadId;
        private Long numeroLegajo;
        private OffsetDateTime fecha;
        private Integer lectivoId;
        private Integer planId;
        private Integer carreraId;
        private Integer geograficaId;
        private String contrasenha;
        private Byte intercambio;
        private Byte tieneCarrera;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class EjercicioData {
        private Integer ejercicioId;
        private String nombre;
        private LocalDate fechaInicio;
        private LocalDate fechaFinal;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ProveedorMovimientoData {
        private Long numeroComprobante;
        private OffsetDateTime fechaComprobante;
        private String nombreBeneficiario;
        private BigDecimal importe;
        private BigDecimal cancelado;
        private String concepto;
        private OffsetDateTime fechaAnulacion;
        private Integer geograficaId;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class PreunivMatricResumenData {
        private Integer facultadId;
        private Integer lectivoId;
        private Integer planId;
        private Integer carreraId;
        private Integer geograficaId;
        private Integer turnoId;
        private Integer cantidad;

        public String getKey() {
            return this.facultadId + "." + this.lectivoId + "." + this.planId + "." + this.carreraId
                    + "." + this.geograficaId + "." + this.turnoId;
        }
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class PreTurnoData {
        private Integer facultadId;
        private Integer lectivoId;
        private Integer geograficaId;
        private Integer turnoId;
        private String nombre;

        public String getKey() {
            return this.facultadId + "." + this.lectivoId + "." + this.geograficaId + "." + this.turnoId;
        }
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class PlanData {
        private String planKey;
        private String nombre;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class CarreraData {
        private String carreraKey;
        private String nombre;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ChequeraPreunivData {
        private Long chequeraId;
        private Integer facultadId;
        private Integer tipoChequeraId;
        private Long chequeraSerieId;
        private Integer lectivoId;
        private Integer geograficaId;
        private Integer arancelTipoId;
        private BigDecimal personaId;
        private Integer documentoId;
        private String personaKey;
        private String facultadNombre;
        private String geograficaNombre;
        private String personaApellido;
        private String personaNombre;

        public String getChequera() {
            return MessageFormat.format("{0}/{1}/{2}", this.facultadId, this.tipoChequeraId,
                    this.chequeraSerieId);
        }
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class PreunivCarreraData {
        private Long preinscripcionId;
        private Integer facultadId;
        private Integer lectivoId;
        private Integer geograficaId;
        private Integer turnoId;
        private BigDecimal personaId;
        private Integer documentoId;
        private Integer planId;
        private Integer carreraId;

        public String getUnified() {
            return this.personaId + "." + this.documentoId;
        }
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class PreunivResumenData {
        private Integer facultadId;
        private Integer lectivoId;
        private Integer planId;
        private Integer carreraId;
        private Integer geograficaId;
        private Integer turnoId;
        private Integer cantidad;

        public String getKey() {
            return this.facultadId + "." + this.lectivoId + "." + this.planId + "." + this.carreraId
                    + "." + this.geograficaId + "." + this.turnoId;
        }
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class PersonaKeyFacultadData {
        private Long uniqueId;
        private BigDecimal personaId;
        private Integer documentoId;
        private String apellido;
        private String nombre;
        private String sexo;
        private Integer profesionId;
        private String mascara;
        private String unified;

        public String apellidonombre() {
            return this.apellido + ", " + this.nombre;
        }
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class InscripcionFacultadData {
        private Integer facultadId;
        private BigDecimal personaId;
        private Integer documentoId;
        private Integer lectivoId;
        private OffsetDateTime fecha;
        private Integer curso;
        private Integer planId;
        private Integer carreraId;
        private Integer geograficaId;

        public String getPersonaKey() {
            return this.personaId + "." + this.documentoId;
        }
        public String getCarreraKey() {
            return this.facultadId + "." + this.planId + "." + this.carreraId;
        }
        public String getPlanKey() {
            return this.facultadId + "." + this.planId;
        }
        public String getLegajoKey() {
            return this.facultadId + "." + this.getPersonaKey();
        }
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class InscriptoCursoData {
        private Integer facultadId;
        private Integer planId;
        private Integer carreraId;
        private Integer curso;
        private Integer geograficaId;
        private Byte provisoria;
        private Integer cantidad;
        private Integer bajas;
        private Integer egresos;

        public String getCarreraKey() {
            return this.facultadId + "." + this.planId + "." + this.carreraId;
        }
        public String getPlanKey() {
            return this.facultadId + "." + this.planId;
        }
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class TipoPagoAcreditacionData {
        private Integer tipoPagoId;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class IngresoAsientoData {
        private OffsetDateTime fechaContable;
        private Integer ordenContable;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class CuentaMovimientoData {
        private Integer comprobanteId;
        private Byte debita;
        private BigDecimal importe;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class PersonaSuspendidoData {
        private Long personaSuspendidoId;
        private BigDecimal personaId;
        private Integer documentoId;

        public String personaKey() {
            return this.personaId + "." + this.documentoId;
        }
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ContratoPeriodoData {
        private BigDecimal personaId;
        private String apellidoNombre;
        private String cuit;
        private String facultadNombre;
        private String geograficaNombre;
        private OffsetDateTime desde;
        private OffsetDateTime hasta;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class FacturacionElectronicaData {
        private Long facturacionElectronicaId;
        private Long chequeraPagoId;
        private Integer comprobanteId;
        private OffsetDateTime fechaRecibo;
        private Long numeroComprobante;
        private String cuit;
        private String apellido;
        private String nombre;
        private String condicionIva;
        private BigDecimal importe;
        private String cae;
        private OffsetDateTime fechaVencimientoCae;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class EnvioFacturacionData {
        private Long facturacionElectronicaId;
        private String estado;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ChequeraPagoData {
        private Long chequeraPagoId;
        private Integer facultadId;
        private Integer tipoChequeraId;
        private Long chequeraSerieId;
        private OffsetDateTime fecha;
        private Integer mes;
        private Integer anho;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ComprobanteData {
        private String descripcion;
        private Integer puntoVenta;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ProveedorData {
        private Integer proveedorId;
        private String cuit;
        private String nombreFantasia;
        private String razonSocial;
        private String ordenCheque;
        private String domicilio;
        private String telefono;
        private String fax;
        private String celular;
        private String email;
        private String emailInterno;
        private BigDecimal numeroCuenta;
        private String cuentaNombre;
        private Byte habilitado;
        private String cbu;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class FacturaPendienteData {
        private String razonSocial;
        private String cuit;
        private String cbu;
        private OffsetDateTime fechaComprobante;
        private String comprobante;
        private Integer prefijo;
        private Long numeroComprobante;
        private BigDecimal importeFactura;
        private BigDecimal importePagado;
        private OffsetDateTime fechaVencimiento;
        private String observaciones;
    }
}
