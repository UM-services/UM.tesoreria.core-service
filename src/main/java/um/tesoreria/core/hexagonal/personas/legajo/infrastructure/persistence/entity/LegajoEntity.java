/**
 *
 */
package um.tesoreria.core.hexagonal.personas.legajo.infrastructure.persistence.entity;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.OneToOne;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.*;
import um.tesoreria.core.hexagonal.academico.carrera.domain.model.Carrera;
import um.tesoreria.core.hexagonal.academico.carrera.infrastructure.persistence.entity.CarreraEntity;
import um.tesoreria.core.model.Auditable;
import um.tesoreria.core.util.Jsonifyable;

/**
 * @author daniel
 *
 */
@Getter
@Setter
@Entity
@Table(
		name = "aluleg",
		uniqueConstraints = {
				@UniqueConstraint(columnNames = { "ale_fac_id", "ale_per_id", "ale_doc_id" }) })
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LegajoEntity extends Auditable implements Jsonifyable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ale_id")
	private Long legajoId;

	@Column(name = "ale_per_id")
	private BigDecimal personaId;

	@Column(name = "ale_doc_id")
	private Integer documentoId;

	@Column(name = "ale_fac_id")
	private Integer facultadId;

	@Column(name = "ale_leg_id")
	@Builder.Default
	private Long numeroLegajo = 0L;

	@Column(name = "ale_fecha")
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
	private OffsetDateTime fecha;

	@Column(name = "ale_lec_id")
	private Integer lectivoId;

	@Column(name = "ale_pla_id")
	private Integer planId;

	@Column(name = "ale_car_id")
	private Integer carreraId;

	@Column(name = "ale_carrera")
	@Builder.Default
	private Byte tieneCarrera = 0;

	@Column(name = "ale_geo_id")
	private Integer geograficaId;

	@Column(name = "ale_contrasenia")
	private String contrasenha;

	@Builder.Default
	private Byte intercambio = 0;

	@OneToOne(optional = true)
	@JoinColumns({
			@JoinColumn(name = "ale_fac_id", referencedColumnName = "car_fac_id", insertable = false, updatable = false),
			@JoinColumn(name = "ale_pla_id", referencedColumnName = "car_pla_id", insertable = false, updatable = false),
			@JoinColumn(name = "ale_car_id", referencedColumnName = "car_id", insertable = false, updatable = false) })
	private CarreraEntity carrera;


	public Carrera toCarreraDomain() {
		if (this.carrera == null) return null;
		return Carrera.builder()
				.uniqueId(this.carrera.getUniqueId())
				.facultadId(this.carrera.getFacultadId())
				.planId(this.carrera.getPlanId())
				.carreraId(this.carrera.getCarreraId())
				.nombre(this.carrera.getNombre())
				.iniciales(this.carrera.getIniciales())
				.titulo(this.carrera.getTitulo())
				.trabajofinal(this.carrera.getTrabajofinal())
				.resolucion(this.carrera.getResolucion())
				.chequeraunica(this.carrera.getChequeraunica())
				.bloqueId(this.carrera.getBloqueId())
				.obligatorias(this.carrera.getObligatorias())
				.optativas(this.carrera.getOptativas())
				.vigente(this.carrera.getVigente())
				.build();
	}

	public void setCarreraDomain(Carrera domain) {
		if (domain == null) {
			this.carrera = null;
			return;
		}
		CarreraEntity entity = new CarreraEntity();
		entity.setUniqueId(domain.getUniqueId());
		entity.setFacultadId(domain.getFacultadId());
		entity.setPlanId(domain.getPlanId());
		entity.setCarreraId(domain.getCarreraId());
		entity.setNombre(domain.getNombre());
		entity.setIniciales(domain.getIniciales());
		entity.setTitulo(domain.getTitulo());
		entity.setTrabajofinal(domain.getTrabajofinal());
		entity.setResolucion(domain.getResolucion());
		entity.setChequeraunica(domain.getChequeraunica());
		entity.setBloqueId(domain.getBloqueId());
		entity.setObligatorias(domain.getObligatorias());
		entity.setOptativas(domain.getOptativas());
		entity.setVigente(domain.getVigente());
		this.carrera = entity;
	}

}
