/**
 * 
 */
package um.tesoreria.core.service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import um.tesoreria.core.exception.ContratoFacturaException;
import um.tesoreria.core.hexagonal.contratos.contrato.application.service.ContratoService;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.Contrato;
import um.tesoreria.core.model.ContratoFactura;
import um.tesoreria.core.model.view.ContratoEnvioResumen;
import um.tesoreria.core.repository.ContratoEnvioRepositoryCustom;
import um.tesoreria.core.repository.ContratoFacturaRepository;

/**
 * @author daniel
 *
 */
@Service
@RequiredArgsConstructor
public class ContratoFacturaService {

	private final ContratoFacturaRepository repository;
	private final ContratoEnvioRepositoryCustom envioRepository;
	private final ContratoService contratoservice;

	public List<ContratoFactura> findAllPendienteByFacultad(Integer facultadId, Integer geograficaId) {
		return repository.findAllByPendienteAndContratoIdIn((byte) 1,
				contratoservice.getContratosByFacultad(facultadId, geograficaId).stream()
						.map(Contrato::getContratoId).collect(Collectors.toList()));
	}

	public List<ContratoFactura> findAllPendienteByPersona(BigDecimal personaId, Integer documentoId) {
		return repository.findAllByPendienteAndContratoIdIn((byte) 1,
				contratoservice.getContratosByPersona(personaId, documentoId).stream()
						.map(Contrato::getContratoId).collect(Collectors.toList()));
	}

	public List<ContratoFactura> findAllExcluidoByPersona(BigDecimal personaId, Integer documentoId) {
		return repository.findAllByExcluidoAndContratoIdIn((byte) 1,
				contratoservice.getContratosByPersona(personaId, documentoId).stream()
						.map(Contrato::getContratoId).collect(Collectors.toList()));
	}

	public List<ContratoFactura> findAllByContrato(Long contratoId) {
		return repository.findAllByContratoIdOrderByFechaDesc(contratoId);
	}

	public List<ContratoFactura> findAllPendiente() {
		return repository.findAllByPendiente((byte) 1);
	}

	public List<ContratoEnvioResumen> findAllEnvios(OffsetDateTime desde, OffsetDateTime hasta) {
		return envioRepository.findResumen(desde, hasta);
	}

	public List<ContratoFactura> findAllByEnvio(OffsetDateTime fecha, Integer envio) {
		return repository.findAllByAcreditacionAndEnvio(fecha, envio);
	}

	public ContratoFactura findByContratofacturaId(Long contratofacturaId) {
		return repository.findByContratofacturaId(contratofacturaId)
				.orElseThrow(() -> new ContratoFacturaException(contratofacturaId));
	}

	public ContratoFactura findLastByPersona(BigDecimal personaId, Integer documentoId) {
		List<Contrato> contratos = contratoservice.getContratosByPersona(personaId, documentoId);
		List<Long> contratoIds = contratos.stream().map(Contrato::getContratoId)
				.collect(Collectors.toList());
		return repository.findFirstByContratoIdInAndCbuNotOrderByFechaDesc(contratoIds, "")
				.orElseThrow(() -> new ContratoFacturaException(personaId, documentoId));
	}

	public ContratoFactura add(ContratoFactura contratofactura) {
		contratofactura = repository.save(contratofactura);
		return contratofactura;
	}

	public ContratoFactura update(ContratoFactura newcontratofactura, Long contratofacturaId) {
		return repository.findByContratofacturaId(contratofacturaId).map(contratofactura -> {
			contratofactura = new ContratoFactura(contratofacturaId, newcontratofactura.getContratoId(),
					newcontratofactura.getComprobanteId(), newcontratofactura.getPrefijo(),
					newcontratofactura.getNumerocomprobante(), newcontratofactura.getFecha(),
					newcontratofactura.getImporte(), newcontratofactura.getPendiente(),
					newcontratofactura.getExcluido(), newcontratofactura.getAcreditacion(),
					newcontratofactura.getEnvio(), newcontratofactura.getCbu());
			contratofactura = repository.save(contratofactura);
			return contratofactura;
		}).orElseThrow(() -> new ContratoFacturaException(contratofacturaId));
	}

	public List<ContratoFactura> saveAll(List<ContratoFactura> facturas) {
		facturas = repository.saveAll(facturas);
		return facturas;
	}

	@Transactional
	public void deleteByContratofacturaId(Long contratofacturaId) {
		repository.deleteByContratofacturaId(contratofacturaId);

	}

}
