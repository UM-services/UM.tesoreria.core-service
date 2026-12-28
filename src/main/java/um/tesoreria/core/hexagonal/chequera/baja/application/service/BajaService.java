package um.tesoreria.core.hexagonal.chequera.baja.application.service;

import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import um.tesoreria.core.hexagonal.chequera.baja.application.exception.BajaException;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.Baja;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.BajaReporte;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.DatosBaja;
import um.tesoreria.core.hexagonal.chequera.baja.domain.ports.in.BajaConsultaUseCase;
import um.tesoreria.core.hexagonal.chequera.baja.domain.ports.out.BajaRepository;

/**
 * @author daniel
 *
 */
@Service
public class BajaService implements BajaConsultaUseCase {

	private final BajaRepository repository;

	public BajaService(BajaRepository repository) {
		this.repository = repository;
	}

	public List<Baja> findAllByChequeraIdIn(List<Long> chequeraIds) {
		return repository.findAllByChequeraIdIn(chequeraIds);
	}

	@Override
	public List<BajaResumen> findAllResumenByChequeraIdIn(List<Long> chequeraIds) {
		return repository.findAllByChequeraIdIn(chequeraIds).stream()
				.map(b -> new BajaResumen(b.getBajaId(), b.getChequeraId(), b.getFecha())).toList();
	}

	public List<Baja> findAllByLectivoAndGeografica(Integer lectivoId, Integer geograficaId) {
		return repository.findAllByLectivoIdAndChequeraSerieGeograficaId(lectivoId, geograficaId);
	}

	public List<BajaReporte> findReporteByLectivoAndGeografica(Integer lectivoId, Integer geograficaId) {
		return repository.findReporteByLectivoIdAndChequeraSerieGeograficaId(lectivoId, geograficaId);
	}

	public Baja findByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
		return repository.findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId,
				chequeraSerieId)
				.orElseThrow(() -> new BajaException(facultadId, tipoChequeraId, chequeraSerieId));
	}

	@Override
	public Optional<DatosBaja> findDatosByUnique(Integer facultadId, Integer tipoChequeraId,
												   Long chequeraSerieId) {
		return repository.findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId,
						chequeraSerieId)
				.map(baja -> new DatosBaja(baja.getFacultadId(), baja.getTipoChequeraId(),
						baja.getChequeraSerieId(), baja.getLectivoId(), baja.getPersonaId(),
						baja.getDocumentoId(), baja.getFecha(), baja.getObservaciones()));
	}

	public Baja add(Baja baja) {
		return repository.save(baja);
	}

	public Baja update(Baja newBaja, Long bajaId) {
		return repository.findById(bajaId).map(baja -> {
			Baja actualizada = Baja.builder()
					.bajaId(newBaja.getBajaId())
					.facultadId(newBaja.getFacultadId())
					.tipoChequeraId(newBaja.getTipoChequeraId())
					.chequeraSerieId(newBaja.getChequeraSerieId())
					.chequeraId(newBaja.getChequeraId())
					.lectivoId(newBaja.getLectivoId())
					.personaId(newBaja.getPersonaId())
					.documentoId(newBaja.getDocumentoId())
					.fecha(newBaja.getFecha())
					.observaciones(newBaja.getObservaciones())
					.egresado(newBaja.getEgresado())
					.created(newBaja.getCreated())
					.updated(newBaja.getUpdated())
					.build();
			return repository.save(actualizada);
		}).orElseThrow(() -> new BajaException(bajaId));
	}

	@Transactional
	public void deleteByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
		repository.deleteByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId, chequeraSerieId);
	}

}
