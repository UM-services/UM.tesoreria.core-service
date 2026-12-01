/**
 * 
 */
package um.tesoreria.core.service.facade;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import um.tesoreria.core.exception.ContratoException;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.AjusteContrato;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.Contrato;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.persistence.entity.CursoCargoContratadoEntity;
import um.tesoreria.core.model.ContratoFactura;
import um.tesoreria.core.model.ContratoPeriodo;
import um.tesoreria.core.service.ContratoFacturaService;
import um.tesoreria.core.service.ContratoPeriodoService;
import um.tesoreria.core.hexagonal.contratos.contrato.application.service.ContratoService;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.application.service.CursoCargoContratadoService;
import um.tesoreria.core.util.Jsonifier;
import um.tesoreria.core.util.Periodo;
import um.tesoreria.core.util.Tool;
import lombok.extern.slf4j.Slf4j;

/**
 * @author daniel
 *
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ContratoToolService {

	private final ContratoFacturaService contratoFacturaService;
	private final ContratoPeriodoService contratoPeriodoService;
	private final ContratoService contratoService;
	private final CursoCargoContratadoService cursoCargoContratadoService;

	@Transactional
	public Boolean addFactura(ContratoFactura contratofactura) {
		contratoFacturaService.add(contratofactura);
		List<ContratoPeriodo> periodos = contratoPeriodoService
				.findAllMarcadoByContrato(contratofactura.getContratoId());
		for (ContratoPeriodo periodo : periodos) {
			periodo.setContratoFacturaId(contratofactura.getContratofacturaId());
			periodo.setMarcaTemporal((byte) 0);
		}
		contratoPeriodoService.saveAll(periodos);
		return true;
	}

	@Transactional
	public Boolean deleteFactura(Long contratofacturaId) {
		ContratoFactura factura = contratoFacturaService.findByContratofacturaId(contratofacturaId);
		if (factura.getPendiente() == 0) {
			return false;
		}
		for (ContratoPeriodo periodo : contratoPeriodoService.findAllByContratoFactura(contratofacturaId)) {
			periodo.setContratoFacturaId(null);
			contratoPeriodoService.update(periodo, periodo.getContratoPeriodoId());
		}
		contratoFacturaService.deleteByContratofacturaId(contratofacturaId);

		return true;
	}

	@Transactional
	public Boolean deleteContrato(Long contratoId) {
        log.debug("Processing ContratoToolService.deleteContrato(contratoId); {}", contratoId);
		for (ContratoPeriodo periodo : contratoPeriodoService.findAllPendienteByContrato(contratoId)) {
			log.debug("ContratoPeriodo -> {}", periodo.jsonify());
			contratoPeriodoService.deleteByContratoPeriodoId(periodo.getContratoPeriodoId());
		}
		contratoService.deleteContrato(contratoId);
		return true;
	}

	@Transactional
	public Boolean depuraContrato(Long contratoId) {
        log.debug("Processing ContratoToolService.depuraContrato");
		Contrato contrato = contratoService.getContratoById(contratoId)
				.orElseThrow(() -> new ContratoException(contratoId));
		long desde = contrato.getDesde().getYear() * 100L + contrato.getDesde().getMonthValue();
		long hasta = contrato.getHasta().getYear() * 100L + contrato.getHasta().getMonthValue();
		for (ContratoPeriodo periodo : contratoPeriodoService.findAllPendienteByContrato(contratoId)) {
            log.debug("ContratoPeriodo -> {}", periodo.jsonify());
			long periodo_ciclo = periodo.getAnho() * 100L + periodo.getMes();
			if (periodo_ciclo < desde) {
                log.debug("Eliminando ContratoPeriodo -> {}", periodo.getContratoPeriodoId());
				contratoPeriodoService.deleteByContratoPeriodoId(periodo.getContratoPeriodoId());
                // Agregar eliminación de cursos para este período
                log.debug("Eliminando CursoCargoContratado -> {}", periodo.getContratoId());
                cursoCargoContratadoService.deleteByContratoAndPeriodo(contratoId, periodo.getAnho(), periodo.getMes());
			}
			if (periodo_ciclo > hasta) {
                log.debug("Eliminando ContratoPeriodo -> {}", periodo.getContratoPeriodoId());
				contratoPeriodoService.deleteByContratoPeriodoId(periodo.getContratoPeriodoId());
                // Agregar eliminación de cursos para este período
                log.debug("Eliminando CursoCargoContratado -> {}", periodo.getContratoId());
                cursoCargoContratadoService.deleteByContratoAndPeriodo(contratoId, periodo.getAnho(), periodo.getMes());
			}
		}
		return true;
	}

	@Transactional
	public Boolean saveContrato(Contrato contrato) {
		if (contrato.getCanonMensualSinAjuste() == null
				|| contrato.getCanonMensualSinAjuste().compareTo(BigDecimal.ZERO) == 0) {
			contrato.setCanonMensualSinAjuste(contrato.getCanonMensual());
		}
		contrato.setCanonMensualLetras(Tool.number2Text(contrato.getCanonMensual()));
		contrato.setCanonTotal(contrato.getCanonMensual()
				.multiply(new BigDecimal(contrato.getMeses()).setScale(2, RoundingMode.HALF_UP)));
		contrato.setCanonTotalLetras(Tool.number2Text(contrato.getCanonTotal()));
		contrato.setPrimerVencimiento(
				Tool.lastDayOfMonth(contrato.getDesde().getYear(), contrato.getDesde().getMonthValue()));
		contrato.setMesesLetras(Tool.number2TextEntero(new BigDecimal(contrato.getMeses())));
		// Agrega o actualiza el contrato
		if (contrato.getContratoId() == null) {
			contrato = contratoService.createContrato(contrato);
		} else {
			var contratoId = contrato.getContratoId();
			contrato = contratoService.updateContrato(contratoId, contrato)
					.orElseThrow(() -> new ContratoException(contratoId));
		}
		// Carga los períodos ya registrados
		Map<String, ContratoPeriodo> periodoKeys = contratoPeriodoService.findAllByContrato(contrato.getContratoId())
				.stream().collect(Collectors.toMap(ContratoPeriodo::periodoKey, periodo -> periodo));
		// Busca los períodos incluídos
		Long desde = contrato.getDesde().getYear() * 100L + contrato.getDesde().getMonthValue();
		Long hasta = contrato.getHasta().getYear() * 100L + contrato.getHasta().getMonthValue();
		List<ContratoPeriodo> periodos = new ArrayList<ContratoPeriodo>();
		for (Periodo mes : Periodo.makePeriodos(desde, hasta)) {
			if (periodoKeys.containsKey(mes.periodoKey())) {
				ContratoPeriodo periodo = periodoKeys.get(mes.periodoKey());
				if (periodo.getContratoFacturaId() == null && periodo.getContratoChequeId() == null) {
					periodo.setImporte(contrato.getCanonMensual());
					periodos.add(periodo);
				}
			} else {
				periodos.add(new ContratoPeriodo(null, contrato.getContratoId(), mes.getAnho(), mes.getMes(), null,
						null, contrato.getCanonMensual(), (byte) 0, null));
			}
		}
		periodos = contratoPeriodoService.saveAll(periodos);
        log.debug("Periodos -> {}", Jsonifier.builder(periodos).build());
		// Depura contrato
		this.depuraContrato(contrato.getContratoId());
		return true;
	}

	@Transactional
	public Boolean resetMarcaTemporal(Long contratoId) {
		List<ContratoPeriodo> periodos = contratoPeriodoService.findAllMarcadoByContrato(contratoId);
		if (!periodos.isEmpty()) {
			for (ContratoPeriodo periodo : periodos) {
				periodo.setMarcaTemporal((byte) 0);
			}
			contratoPeriodoService.saveAll(periodos);
		}
		return true;
	}

	/**
	 * Proyecta el ajuste masivo (legacy {@code frmContratoAjustar.cmdVer}) sin persistir.
	 * Se replica la fórmula del legacy: {@code canonMensual = CLng(canonMensualSinAjuste * (1 + pct/100))}.
	 */
	public AjusteContrato previewAjuste(OffsetDateTime referencia, BigDecimal porcentaje) {
		List<Contrato> ajustables = contratoService.getContratosAjustables(referencia);
		return proyectarAjuste(referencia, porcentaje, ajustables);
	}

	/**
	 * Aplica el ajuste masivo (legacy {@code frmContratoAjustar.cmdAjustar}): sólo cambia el
	 * canon del contrato; los {@code contratoperiodo} ya generados no se recalculan.
	 */
	@Transactional
	public AjusteContrato aplicarAjuste(OffsetDateTime referencia, BigDecimal porcentaje) {
		List<Contrato> ajustables = contratoService.getContratosAjustables(referencia);
		AjusteContrato ajuste = proyectarAjuste(referencia, porcentaje, ajustables);
		List<Contrato> contratos = new ArrayList<>(ajustables.size());
		for (int i = 0; i < ajustables.size(); i++) {
			Contrato contrato = ajustables.get(i);
			contrato.setCanonMensual(ajuste.items().get(i).canonNuevo());
			contratos.add(contrato);
		}
		contratoService.saveAllContratos(contratos);
		return ajuste;
	}

	private AjusteContrato proyectarAjuste(OffsetDateTime referencia, BigDecimal porcentaje,
			List<Contrato> ajustables) {
		BigDecimal factor = BigDecimal.ONE.add(porcentaje.movePointLeft(2));
		List<AjusteContrato.Item> items = new ArrayList<>(ajustables.size());
		BigDecimal totalAntes = BigDecimal.ZERO;
		BigDecimal totalDespues = BigDecimal.ZERO;
		for (Contrato contrato : ajustables) {
			BigDecimal canonActual = oCero(contrato.getCanonMensual());
			BigDecimal canonSinAjuste = oCero(contrato.getCanonMensualSinAjuste());
			// CLng del legacy redondea al entero más cercano con redondeo bancario (HALF_EVEN).
			BigDecimal canonNuevo = canonSinAjuste.multiply(factor).setScale(0, RoundingMode.HALF_EVEN);
			totalAntes = totalAntes.add(canonActual);
			totalDespues = totalDespues.add(canonNuevo);
			items.add(new AjusteContrato.Item(contrato.getContratoId(), contrato.getPersonaId(),
					contrato.getDocumentoId(), contrato.getFacultadId(), contrato.getGeograficaId(),
					contrato.getDesde(), contrato.getHasta(), canonActual, canonSinAjuste, canonNuevo));
		}
		return new AjusteContrato(referencia, porcentaje, items, totalAntes, totalDespues);
	}

	private static BigDecimal oCero(BigDecimal valor) {
		return valor == null ? BigDecimal.ZERO : valor;
	}

	@Transactional
	public Boolean anulaEnvio(OffsetDateTime fecha, Integer envio) {
		List<ContratoFactura> facturas = contratoFacturaService.findAllByEnvio(fecha, envio);
		for (ContratoFactura factura : facturas) {
			factura.setPendiente((byte) 1);
			factura.setAcreditacion(null);
			factura.setEnvio(0);
		}
		facturas = contratoFacturaService.saveAll(facturas);
		return true;
	}

	@Transactional
	public Boolean saveCurso(Long cursoId, Long contratoId, Integer cargoTipoId, BigDecimal horasSemanales) {
		log.debug("Processing ContratoToolService.saveCurso");
		log.debug("ContratoToolService.saveCurso - Leyendo contrato -> {}",  contratoId);
        var contrato = contratoService.getContratoById(contratoId)
				.orElseThrow(() -> new ContratoException(contratoId));
        log.debug("Contrato -> {}",  contrato.jsonify());
		OffsetDateTime desde = contrato.getDesde().withOffsetSameInstant(ZoneOffset.UTC);
		OffsetDateTime hasta = contrato.getHasta().withOffsetSameInstant(ZoneOffset.UTC);
		// Armar periodos
		log.debug("ContratoToolService.saveCurso - Armando periodos");
		List<Periodo> periodos = Periodo.makePeriodos(desde.getYear() * 100L + desde.getMonthValue(),
				hasta.getYear() * 100L + hasta.getMonthValue());
        periodos.forEach(periodo -> log.debug("Periodo -> {}", periodo.jsonify()));
		// Recupera registrados
		log.debug("ContratoToolService.saveCurso - Leyendo cursos asignados");
		var cursoCargos = cursoCargoContratadoService.findAllByCursoIdAndContratoId(cursoId, contratoId);
        cursoCargos.forEach(cursoCargoContratadoEntity -> log.debug("CursoCargoContratado -> {}", cursoCargoContratadoEntity.jsonify()));
		Map<String, CursoCargoContratadoEntity> asignados = cursoCargos.stream()
				.collect(Collectors.toMap(CursoCargoContratadoEntity::getPeriodo, asignado -> asignado));
        log.debug("Asignados -> {}",  Jsonifier.builder(asignados).build());
		// Asociar periodos con cursos
		List<CursoCargoContratadoEntity> cargos = new ArrayList<CursoCargoContratadoEntity>();
		for (Periodo periodo : periodos) {
			CursoCargoContratadoEntity cargo = null;
			if (asignados.containsKey(periodo.getAnho() + "." + periodo.getMes())) {
				cargo = asignados.get(periodo.getAnho() + "." + periodo.getMes());
			} else {
				cargo = new CursoCargoContratadoEntity(null,
						cursoId,
						periodo.getAnho(),
						periodo.getMes(),
						contratoId,
                        contrato.getPersonaId(),
                        contrato.getDocumentoId(),
						cargoTipoId,
						horasSemanales,
						BigDecimal.ZERO,
						null,
						null,
						null,
						(byte) 0,
                        null);
			}
            log.debug("Cargo a grabar -> {}",  cargo.jsonify());
			cargos.add(cargo);
		}
		log.debug("ContratoToolService.saveCurso - Cursos a registrar");
        cargos.forEach(cursoCargoContratadoEntity -> log.debug("CursoCargoContratado -> {}", cursoCargoContratadoEntity.jsonify()));
		cargos = cursoCargoContratadoService.saveAll(cargos);
		log.debug("ContratoToolService.saveCurso - Cursos registrados");
        cargos.forEach(cursoCargoContratadoEntity -> log.debug("CursoCargoContratado -> {}", cursoCargoContratadoEntity.jsonify()));
		return true;
	}

	@Transactional
	public void generateCurso(Integer anho, Integer mes) {
		for (CursoCargoContratadoEntity cargo : cursoCargoContratadoService.findAllByPeriodo(anho, mes)) {
			this.saveCurso(cargo.getCursoId(), cargo.getContratoId(), cargo.getCargoTipoId(),
					cargo.getHorasSemanales());
		}
	}

	@Transactional
	public void deleteCurso(Long cursoCargoContratadoId) {
		CursoCargoContratadoEntity cursoCargoContratadoEntity = cursoCargoContratadoService
				.findByCursoCargo(cursoCargoContratadoId);
		Long cursoId = cursoCargoContratadoEntity.getCursoId();
		Long contratoId = cursoCargoContratadoEntity.getContratoId();
		cursoCargoContratadoService.deleteAllByCursoIdAndContratoId(cursoId, contratoId);
	}

}
