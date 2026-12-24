package um.tesoreria.core.hexagonal.cobranza.debito.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.cobranza.debito.application.exception.DebitoException;
import um.tesoreria.core.hexagonal.cobranza.debito.domain.model.Debito;
import um.tesoreria.core.hexagonal.cobranza.debito.domain.ports.in.ChequeraDebitoUseCase;
import um.tesoreria.core.hexagonal.cobranza.debito.domain.ports.out.DebitoRepository;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class DebitoService implements ChequeraDebitoUseCase {

    private final DebitoRepository repository;

    public List<Debito> findAllByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                          Integer debitoTipoId) {
        return repository.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndDebitoTipoId(
                facultadId, tipoChequeraId, chequeraSerieId, debitoTipoId);
    }

    public List<Debito> findAllByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return repository.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(
                facultadId, tipoChequeraId, chequeraSerieId);
    }

    public List<Debito> findAllByFechaEnvio(OffsetDateTime fechaEnvio, Boolean soloSantander,
                                            Boolean soloOtrosBancos, Integer debitoTipoId) {
        if (Boolean.TRUE.equals(soloSantander)) {
            return repository.findAllByFechaEnvioAndCbuLikeAndDebitoTipoId(fechaEnvio, "072%", debitoTipoId);
        }
        if (Boolean.TRUE.equals(soloOtrosBancos)) {
            return repository.findAllByFechaEnvioAndCbuNotLikeAndDebitoTipoId(fechaEnvio, "072%", debitoTipoId);
        }
        return repository.findAllByFechaEnvioAndDebitoTipoId(fechaEnvio, debitoTipoId);
    }

    public List<Debito> findAllNoIncluidos(OffsetDateTime fecha, Integer debitoTipoId) {
        return repository.findAllByFechaVencimientoBetweenAndFechaBajaAndFechaEnvioAndDebitoTipoId(
                OffsetDateTime.now(), fecha, null, null, debitoTipoId);
    }

    public List<Debito> findAllNoEnviadosAltas(OffsetDateTime desde, OffsetDateTime hasta, Integer debitoTipoId) {
        return repository.findAllByFechaVencimientoBetweenAndFechaBajaAndFechaEnvioAndDebitoTipoId(
                desde, hasta, null, null, debitoTipoId);
    }

    public List<Debito> findAllByEnviados(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                          Integer productoId, Integer alternativaId, Integer debitoTipoId) {
        return repository
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndFechaEnvioNotNullAndDebitoTipoId(
                        facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId, debitoTipoId);
    }

    public List<Debito> findAllPendientesChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                                  OffsetDateTime fechaVencimiento) {
        return repository
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndFechaVencimientoGreaterThanEqualAndFechaBajaIsNullAndFechaEnvioIsNull(
                        facultadId, tipoChequeraId, chequeraSerieId, fechaVencimiento);
    }

    public List<Debito> findAllPendientes(OffsetDateTime desde, OffsetDateTime hasta, Boolean soloSantander,
                                          Boolean soloOtrosBancos, Integer debitoTipoId) {
        if (Boolean.TRUE.equals(soloSantander)) {
            return repository
                    .findAllByFechaVencimientoBetweenAndFechaEnvioIsNullAndFechaBajaIsNullAndCbuLikeAndDebitoTipoId(
                            desde, hasta, "072%", debitoTipoId);
        }
        if (Boolean.TRUE.equals(soloOtrosBancos)) {
            return repository
                    .findAllByFechaVencimientoBetweenAndFechaEnvioIsNullAndFechaBajaIsNullAndCbuNotLikeAndDebitoTipoId(
                            desde, hasta, "072%", debitoTipoId);
        }
        return repository.findAllByFechaVencimientoBetweenAndFechaBajaAndFechaEnvioAndDebitoTipoId(
                desde, hasta, null, null, debitoTipoId);
    }

    @Override
    public List<Debito> findAllByAlternativa(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                             Integer alternativaId, Integer debitoTipoId) {
        return repository
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdAndDebitoTipoId(
                        facultadId, tipoChequeraId, chequeraSerieId, alternativaId, debitoTipoId);
    }

    @Override
    public java.util.Optional<Debito> findOptionalLastByChequera(Integer facultadId, Integer tipoChequeraId,
                                                                 Long chequeraSerieId, Integer alternativaId) {
        return repository
                .findTopByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdOrderByFechaVencimientoDesc(
                        facultadId, tipoChequeraId, chequeraSerieId, alternativaId);
    }

    @Override
    public Debito addDebito(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Long chequeraId,
                            Integer productoId, Integer alternativaId, Integer cuotaId, OffsetDateTime fechaVencimiento,
                            Integer debitoTipoId, String cbu, String numeroTarjeta, String observaciones) {
        return repository.save(new Debito(null, facultadId, tipoChequeraId, chequeraSerieId, chequeraId, productoId,
                alternativaId, cuotaId, fechaVencimiento, null, debitoTipoId, cbu, numeroTarjeta, observaciones,
                null, (byte) 0, "", null, null, null));
    }

    @Override
    public void actualizarVencimientos(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                       List<CambioVencimiento> cambios) {
        if (cambios == null || cambios.isEmpty()) {
            return;
        }
        List<Debito> debitos = repository.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(
                facultadId, tipoChequeraId, chequeraSerieId);
        List<Debito> aGuardar = new java.util.ArrayList<>();
        for (Debito debito : debitos) {
            cambios.stream()
                    .filter(cambio -> java.util.Objects.equals(cambio.productoId(), debito.getProductoId())
                            && java.util.Objects.equals(cambio.alternativaId(), debito.getAlternativaId())
                            && java.util.Objects.equals(cambio.cuotaId(), debito.getCuotaId()))
                    .findFirst()
                    .ifPresent(cambio -> {
                        debito.setFechaVencimiento(cambio.fechaVencimiento());
                        aGuardar.add(debito);
                    });
        }
        if (!aGuardar.isEmpty()) {
            repository.saveAll(aGuardar);
        }
    }

    @Override
    public List<Debito> findAllByCbu(String cbu, Integer debitoTipoId) {
        return repository.findAllByCbuAndDebitoTipoId(cbu, debitoTipoId);
    }

    @Override
    public List<Debito> findAllByVisa(String numeroTarjeta, Integer debitoTipoId) {
        return repository.findAllByNumeroTarjetaAndDebitoTipoId(numeroTarjeta, debitoTipoId);
    }

    public List<Debito> findAllAsociados(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                         Integer productoId, Integer alternativaId, Integer cuotaId) {
        return repository
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndCuotaId(
                        facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId, cuotaId);
    }

    public Debito findByCuota(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId,
                              Integer alternativaId, Integer cuotaId, Integer debitoTipoId) {
        return repository
                .findByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndCuotaIdAndDebitoTipoId(
                        facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId, cuotaId,
                        debitoTipoId)
                .orElseThrow(() -> new DebitoException(facultadId, tipoChequeraId, chequeraSerieId, productoId,
                        alternativaId, cuotaId, debitoTipoId));
    }

    public Debito findLastByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                     Integer alternativaId) {
        return repository
                .findTopByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdOrderByFechaVencimientoDesc(
                        facultadId, tipoChequeraId, chequeraSerieId, alternativaId)
                .orElseThrow(() -> new DebitoException(facultadId, tipoChequeraId, chequeraSerieId, alternativaId));
    }

    public Debito findLastActiveByCbu(String cbu1, String cbu2) {
        return repository
                .findTop1ByCbuStartingWithAndCbuEndingWithAndFechaBajaIsNullOrderByDebitoIdDesc(cbu1, cbu2)
                .orElseThrow(() -> new DebitoException(cbu1, cbu2));
    }

    public Debito findByDebitoId(Long debitoId) {
        return repository.findByDebitoId(debitoId).orElseThrow(() -> new DebitoException(debitoId));
    }

    @Override
    public java.util.Optional<Debito> findOptionalByDebitoId(Long debitoId) {
        return repository.findByDebitoId(debitoId);
    }

    @Override
    public java.util.Optional<Debito> findOptionalByCuota(Integer facultadId, Integer tipoChequeraId,
                                                           Long chequeraSerieId, Integer productoId,
                                                           Integer alternativaId, Integer cuotaId,
                                                           Integer debitoTipoId) {
        return repository
                .findByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndCuotaIdAndDebitoTipoId(
                        facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId, cuotaId,
                        debitoTipoId);
    }

    public Debito add(Debito debito) {
        return repository.save(debito);
    }

    public Debito save(Debito debito) {
        return repository.save(debito);
    }

    public Debito update(Debito newDebito, Long debitoId) {
        Debito existing = findByDebitoId(debitoId);
        Debito debito = new Debito(debitoId, newDebito.getFacultadId(), newDebito.getTipoChequeraId(),
                newDebito.getChequeraSerieId(), newDebito.getChequeraId(), newDebito.getProductoId(),
                newDebito.getAlternativaId(), newDebito.getCuotaId(), newDebito.getFechaVencimiento(),
                newDebito.getFechaBaja(), newDebito.getDebitoTipoId(), newDebito.getCbu(),
                newDebito.getNumeroTarjeta(), newDebito.getObservaciones(), newDebito.getFechaEnvio(),
                newDebito.getRechazado(), newDebito.getMotivoRechazo(), newDebito.getArchivoBancoId(),
                existing.getCreated(), existing.getUpdated());
        return repository.save(debito);
    }

    @Transactional
    public List<Debito> saveAll(List<Debito> debitos) {
        return repository.saveAll(debitos);
    }

    @Override
    public List<Debito> findAllByArchivoBancoIds(Collection<Long> archivoBancoIds) {
        return repository.findAllByArchivoBancoIdIn(archivoBancoIds);
    }

    @Override
    public void marcarArchivoBanco(Long debitoId, Long archivoBancoId) {
        Debito debito = repository.findByDebitoId(debitoId)
                .orElseThrow(() -> new IllegalArgumentException("No existe el débito " + debitoId));
        debito.setArchivoBancoId(archivoBancoId);
        repository.save(debito);
    }

    @Override
    public void marcarRechazado(Long debitoId, String motivoRechazo, Long archivoBancoId) {
        Debito debito = repository.findByDebitoId(debitoId)
                .orElseThrow(() -> new IllegalArgumentException("No existe el débito " + debitoId));
        debito.setRechazado((byte) 1);
        debito.setMotivoRechazo(motivoRechazo);
        debito.setArchivoBancoId(archivoBancoId);
        repository.save(debito);
    }
}
