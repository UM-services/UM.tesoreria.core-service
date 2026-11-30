/**
 *
 */
package um.tesoreria.core.service.facade;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import um.tesoreria.core.exception.ChequeraEliminadaException;
import um.tesoreria.core.exception.ChequeraSerieControlException;
import um.tesoreria.core.exception.DebitoException;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.application.service.ArancelTipoService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service.ChequeraCuotaService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.application.service.ChequeraPagoService;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPago;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraTotal.application.service.ChequeraTotalService;
import um.tesoreria.core.hexagonal.chequera.chequeraTotal.domain.model.ChequeraTotal;
import um.tesoreria.core.hexagonal.personas.domicilio.application.service.DomicilioService;
import um.tesoreria.core.hexagonal.dependencias.facultad.application.service.FacultadService;
import um.tesoreria.core.hexagonal.dependencias.geografica.application.service.GeograficaService;
import um.tesoreria.core.hexagonal.lectivo.application.service.LectivoService;
import um.tesoreria.core.hexagonal.mercadoPagoContext.application.service.MercadoPagoContextService;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.MercadoPagoContext;
import um.tesoreria.core.hexagonal.personas.persona.application.service.PersonaService;
import um.tesoreria.core.hexagonal.chequera.producto.application.service.ProductoService;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.application.service.TipoChequeraService;
import um.tesoreria.core.kotlin.model.*;
import um.tesoreria.core.kotlin.model.dto.*;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.DomicilioDto;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.PersonaDto;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.web.dto.ChequeraSerieDto;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.web.dto.PreuniversitarioData;
import um.tesoreria.core.model.ChequeraSerieControl;
import um.tesoreria.core.model.Debito;
import um.tesoreria.core.model.dto.ChequeraCuotaPagosDto;
import um.tesoreria.core.model.dto.ChequeraDetailDto;
import um.tesoreria.core.model.dto.ChequeraPagoDto;
import um.tesoreria.core.model.dto.MercadoPagoContextDto;
import um.tesoreria.core.util.Jsonifier;
import um.tesoreria.core.util.Tool;
import lombok.extern.slf4j.Slf4j;
import um.tesoreria.core.service.*;

/**
 * @author daniel
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ChequeraService {

    private final ChequeraEliminadaService chequeraEliminadaService;
    private final ChequeraPagoAsientoService chequeraPagoAsientoService;
    private final ChequeraPagoService chequeraPagoService;
    private final ChequeraCuotaService chequeraCuotaService;
    private final ChequeraAlternativaService chequeraAlternativaService;
    private final ChequeraTotalService chequeraTotalService;
    private final ChequeraSerieService chequeraSerieService;
    private final ChequeraSerieControlService chequeraSerieControlService;
    private final ChequeraImpresionCabeceraService chequeraImpresionCabeceraService;
    private final ChequeraImpresionDetalleService chequeraImpresionDetalleService;
    private final ChequeraImpresionProperties chequeraImpresionProperties;
    private final DebitoService debitoService;
    private final ModelMapper modelMapper;
    private final FacultadService facultadService;
    private final TipoChequeraService tipoChequeraService;
    private final PersonaService personaService;
    private final LectivoService lectivoService;
    private final ArancelTipoService arancelTipoService;
    private final GeograficaService geograficaService;
    private final ProductoService productoService;
    private final DomicilioService domicilioService;
    private final MercadoPagoContextService mercadoPagoContextService;

    @Transactional
    public void deleteByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, String usuarioId) {
        ChequeraSerie chequeraserie = chequeraSerieService.findByUnique(facultadId, tipoChequeraId, chequeraSerieId);
        deleteRowsByChequera(facultadId, tipoChequeraId, chequeraSerieId);

        // Marca chequera serie control como eliminada
        ChequeraSerieControl chequeraSerieControl = null;
        try {
            chequeraSerieControl = chequeraSerieControlService.findByUnique(facultadId, tipoChequeraId,
                    chequeraSerieId);
            chequeraSerieControl.setEliminada((byte) 1);
            chequeraSerieControlService.update(chequeraSerieControl, chequeraSerieControl.getChequeraSerieControlId());
        } catch (ChequeraSerieControlException e) {
            chequeraSerieControl = new ChequeraSerieControl(null, facultadId, tipoChequeraId, chequeraSerieId, (byte) 0,
                    null, null, null, (byte) 1);
            chequeraSerieControlService.add(chequeraSerieControl);
        }

        // Registra chequera eliminada
        try {
            chequeraEliminadaService.findByUnique(chequeraserie.getFacultadId(), chequeraserie.getTipoChequeraId(),
                    chequeraserie.getChequeraSerieId());
        } catch (ChequeraEliminadaException e) {
            chequeraEliminadaService.add(new ChequeraEliminada(null, chequeraserie.getFacultadId(),
                    chequeraserie.getTipoChequeraId(), chequeraserie.getChequeraId(), chequeraserie.getPersonaId(),
                    chequeraserie.getDocumentoId(), chequeraserie.getLectivoId(), chequeraserie.getArancelTipoId(),
                    chequeraserie.getCursoId(), chequeraserie.getAsentado(), chequeraserie.getGeograficaId(),
                    chequeraserie.getFecha(), chequeraserie.getCuotasPagadas(), chequeraserie.getObservaciones(),
                    chequeraserie.getAlternativaId(), chequeraserie.getAlgoPagado(), chequeraserie.getTipoImpresionId(),
                    usuarioId));
        }
    }

    /**
     * Elimina las filas reales de una chequera (asiento de pagos, pagos, cuotas,
     * alternativas, totales y serie) sin tocar {@code chequera_serie_control} ni
     * registrar la chequera como eliminada. Lo usa el reemplazo, que mueve la
     * chequera a las tablas {@code *_reemplazo} y debe poder restaurarla.
     */
    @Transactional
    public void deleteRowsByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        // Elimina el asiento asociado
        chequeraPagoAsientoService.deleteAllByFacultadIdAndTipochequeraIdAndChequeraserieId(facultadId, tipoChequeraId,
                chequeraSerieId);

        // Elimina los pagos asociados
        chequeraPagoService.deleteByChequera(facultadId, tipoChequeraId, chequeraSerieId);

        // Elimina las cuotas asociadas
        chequeraCuotaService.deleteAllByFacultadIdAndTipochequeraIdAndChequeraserieId(facultadId, tipoChequeraId,
                chequeraSerieId);

        // Elimina las alternativas asociadas
        chequeraAlternativaService.deleteAllByFacultadIdAndTipochequeraIdAndChequeraserieId(facultadId, tipoChequeraId,
                chequeraSerieId);

        // Elimina los totales asociados
        chequeraTotalService.deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId,
                chequeraSerieId);

        // Elimina la chequera
        chequeraSerieService.deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId,
                chequeraSerieId);
    }

    @Transactional
    public void extendDebito(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        // Buscar la última cuota del debito
        ChequeraSerie serie = chequeraSerieService.findByUnique(facultadId, tipoChequeraId, chequeraSerieId);
        log.debug("Serie -> {}", serie);
        Debito lastDebito = null;
        try {
            lastDebito = debitoService.findLastByChequera(facultadId, tipoChequeraId, chequeraSerieId,
                    serie.getAlternativaId());
            // Si tiene fecha de baja no se debe extender
            if (lastDebito.getFechaBaja() != null) {
                return;
            }
        } catch (DebitoException e) {
            return;
        }
        // Si tiene débito asociado y no está de baja extender hasta la última cuota
        Map<String, Debito> debitos = debitoService
                .findAllByAlternativa(facultadId, tipoChequeraId, chequeraSerieId, serie.getAlternativaId(),
                        lastDebito.getDebitoTipoId())
                .stream().collect(Collectors.toMap(Debito::cuotaKey, debito -> debito));
        List<Debito> newDebitos = new ArrayList<>();
        for (ChequeraCuota cuota : chequeraCuotaService
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaId(facultadId, tipoChequeraId,
                        chequeraSerieId, serie.getAlternativaId())) {
            if (!debitos.containsKey(cuota.cuotaKey())) {
                if (cuota.getImporte1().compareTo(BigDecimal.ZERO) > 0
                        && cuota.getVencimiento1().isAfter(Tool.dateAbsoluteArgentina())) {
                    newDebitos.add(new Debito(null, facultadId, tipoChequeraId, chequeraSerieId, serie.getChequeraId(),
                            cuota.getProductoId(), cuota.getAlternativaId(), cuota.getCuotaId(),
                            cuota.getVencimiento1(), null, lastDebito.getDebitoTipoId(), lastDebito.getCbu(),
                            lastDebito.getNumeroTarjeta(), lastDebito.getObservaciones(), null, (byte) 0, "", null,
                            null, null));
                }
            }
        }
        log.debug("Debitos -> {}", newDebitos);
        newDebitos = debitoService.saveAll(newDebitos);
    }

    @Transactional
    public void track(Long chequeraId) {
        ChequeraSerie serie = chequeraSerieService.findByChequeraId(chequeraId);
        ChequeraImpresionCabecera cabecera = new ChequeraImpresionCabecera(null, serie.getFacultadId(),
                serie.getTipoChequeraId(), serie.getChequeraSerieId(), Tool.hourAbsoluteArgentina(),
                serie.getPersonaId(), serie.getDocumentoId(), serie.getLectivoId(), serie.getGeograficaId(),
                serie.getArancelTipoId(), serie.getAlternativaId(), serie.getUsuarioId(), serie.getVersion(),
                serie.getHpum(), serie.getBecaPorcentaje(), serie.getBecaResolucion(), serie.getBecaFecha(), serie.getBecaUserId());
        Map<Integer, ChequeraTotal> totales = chequeraTotalService
                .findAllByChequera(serie.getFacultadId(), serie.getTipoChequeraId(), serie.getChequeraSerieId())
                .stream().collect(Collectors.toMap(ChequeraTotal::getProductoId, total -> total));
        Map<Integer, ChequeraAlternativa> alternativas = chequeraAlternativaService
                .findAllByChequera(serie.getFacultadId(), serie.getTipoChequeraId(), serie.getChequeraSerieId(),
                        serie.getAlternativaId())
                .stream().collect(Collectors.toMap(ChequeraAlternativa::getProductoId, alternativa -> alternativa));
        List<ChequeraImpresionDetalle> detalles = new ArrayList<ChequeraImpresionDetalle>();
        for (ChequeraCuota cuota : chequeraCuotaService
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaId(serie.getFacultadId(),
                        serie.getTipoChequeraId(), serie.getChequeraSerieId(), serie.getAlternativaId())) {
            ChequeraTotal total = totales.get(cuota.getProductoId());
            ChequeraAlternativa alternativa = alternativas.get(cuota.getProductoId());
            detalles.add(new ChequeraImpresionDetalle(null, null,
                    cuota.getFacultadId(), cuota.getTipoChequeraId(), cuota.getChequeraSerieId(), cuota.getProductoId(),
                    cuota.getAlternativaId(), cuota.getCuotaId(), alternativa.getTitulo(), total.getTotal(),
                    alternativa.getCuotas(), cuota.getMes(), cuota.getAnho(), cuota.getArancelTipoId(),
                    cuota.getVencimiento1(), cuota.getImporte1(), cuota.getVencimiento2(), cuota.getImporte2(),
                    cuota.getVencimiento3(), cuota.getImporte3(), serie.getUsuarioId(), serie.getVersion()));
        }

        // Un reprint con el mismo contenido no debe crear otra cabecera + N detalles.
        var ultimo = chequeraImpresionCabeceraService.findLastByUnique(serie.getFacultadId(),
                serie.getTipoChequeraId(), serie.getChequeraSerieId());
        if (ultimo.isPresent()) {
            var ultimosDetalles = chequeraImpresionDetalleService.findAllByCabeceraId(
                    ultimo.get().getChequeraImpresionCabeceraId());
            if (ChequeraImpresionSnapshotComparator.sameSnapshot(ultimo.get(), ultimosDetalles, cabecera, detalles)) {
                chequeraImpresionCabeceraService.touch(ultimo.get(), Tool.hourAbsoluteArgentina());
                return;
            }
        }

        cabecera = chequeraImpresionCabeceraService.add(cabecera);
        Long cabeceraId = cabecera.getChequeraImpresionCabeceraId();
        detalles.forEach(detalle -> detalle.setChequeraImpresionCabeceraId(cabeceraId));
        chequeraImpresionDetalleService.saveAll(detalles);
        purgeOldSnapshots(serie);
    }

    /**
     * Conserva como máximo {@code tesoreria.chequera.impresion.max-history} snapshots por
     * chequera. El sistema sólo lee el último; los anteriores se vuelven peso muerto.
     */
    private void purgeOldSnapshots(ChequeraSerie serie) {
        int maxHistory = chequeraImpresionProperties.getMaxHistory();
        if (maxHistory <= 0) {
            return;
        }
        List<ChequeraImpresionCabecera> snapshots = chequeraImpresionCabeceraService.findAllByChequera(
                serie.getFacultadId(), serie.getTipoChequeraId(), serie.getChequeraSerieId());
        if (snapshots.size() <= maxHistory) {
            return;
        }
        List<Long> obsoletos = snapshots.subList(maxHistory, snapshots.size()).stream()
                .map(ChequeraImpresionCabecera::getChequeraImpresionCabeceraId)
                .toList();
        chequeraImpresionDetalleService.deleteAllByCabeceraIds(obsoletos);
        chequeraImpresionCabeceraService.deleteAllByIds(obsoletos);
    }

    public PreuniversitarioData findLastPreData(Integer facultadId, BigDecimal personaId, Integer documentoId) {
        log.debug("\n\nStarting ChequeraService.findLastPreData()\n\n");
        ChequeraSerie chequeraSerie = chequeraSerieService
                .findLastPreuniversitarioByPersonaIdAndDocumentoIdAndFacultadId(personaId, documentoId, facultadId);
        log.debug("ChequeraSerie -> {}", chequeraSerie.jsonify());

        return new PreuniversitarioData(this.constructChequeraDataDTO(chequeraSerie));
    }

    public ChequeraSerieDto constructChequeraDataDTO(ChequeraSerie chequeraSerie) {
        log.debug("\n\nConstructing ChequeraService.constructChequeraDataDTO\n\n");
        List<ChequeraCuota> chequeraCuotas = chequeraCuotaService
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdConImporte(
                        chequeraSerie.getFacultadId(), chequeraSerie.getTipoChequeraId(),
                        chequeraSerie.getChequeraSerieId(), chequeraSerie.getAlternativaId());
        log.debug("ChequeraCuotas -> {}", Jsonifier.builder(chequeraCuotas).build());
        
        List<ChequeraPago> chequeraPagos = chequeraPagoService.findAllByChequera(
                chequeraSerie.getFacultadId(), chequeraSerie.getTipoChequeraId(),
                chequeraSerie.getChequeraSerieId());
        log.debug("ChequeraPagos -> {}",  Jsonifier.builder(chequeraPagos).build());
        
        FacultadDto facultadDTO = modelMapper.map(facultadService.findByFacultadId(chequeraSerie.getFacultadId()), FacultadDto.class);
        log.debug("FacultadDto -> {}", Jsonifier.builder(facultadDTO).build());
        TipoChequeraDto tipoChequeraDTO = modelMapper.map(tipoChequeraService.findByTipoChequeraId(chequeraSerie.getTipoChequeraId()), TipoChequeraDto.class);
        log.debug("TipoChequeraDto -> {}", Jsonifier.builder(tipoChequeraDTO).build());
        PersonaDto personaDTO = modelMapper.map(personaService.findByUnique(chequeraSerie.getPersonaId(), chequeraSerie.getDocumentoId()), PersonaDto.class);
        log.debug("PersonaDto -> {}", Jsonifier.builder(personaDTO).build());
        DomicilioDto domicilioDTO = modelMapper.map(domicilioService.findByUnique(chequeraSerie.getPersonaId(), chequeraSerie.getDocumentoId()), DomicilioDto.class);
        log.debug("DomicilioDto -> {}", Jsonifier.builder(domicilioDTO).build());
        LectivoDto lectivoDTO = modelMapper.map(lectivoService.findByLectivoId(chequeraSerie.getLectivoId()), LectivoDto.class);
        log.debug("LectivoDto -> {}", Jsonifier.builder(lectivoDTO).build());
        ArancelTipoDto arancelTipoDTO = modelMapper.map(arancelTipoService.findByArancelTipoId(chequeraSerie.getArancelTipoId()), ArancelTipoDto.class);
        log.debug("ArancelTipoDto -> {}", Jsonifier.builder(arancelTipoDTO).build());
        GeograficaDto geograficaDTO = modelMapper.map(geograficaService.findByGeograficaId(chequeraSerie.getGeograficaId()), GeograficaDto.class);
        log.debug("GeograficaDto -> {}", Jsonifier.builder(geograficaDTO).build());
        List<ChequeraCuotaDto> chequeraCuotaDtos = chequeraCuotas.stream()
                .map(cuota -> {
                    // Filtrar los pagos de esta cuota específica usando chequeraCuotaId
                    List<ChequeraPago> pagosCuota = chequeraPagos.stream()
                            .filter(pago -> Objects.equals(pago.getChequeraCuotaId(), cuota.getChequeraCuotaId()))
                            .collect(Collectors.toList());
                    
                    // Convertir los pagos a DTOs
                    List<ChequeraPagoDto> pagosCuotaDto = modelMapper.map(pagosCuota, new TypeToken<List<ChequeraPagoDto>>() {}.getType());
                    
                    // Obtener el contexto de MercadoPago activo para esta cuota
                    MercadoPagoContextDto mercadoPagoContextDto = null;
                    try {
                        MercadoPagoContext mercadoPagoContext = mercadoPagoContextService.findActiveByChequeraCuotaId(cuota.getChequeraCuotaId());
                        mercadoPagoContextDto = modelMapper.map(mercadoPagoContext, MercadoPagoContextDto.class);
                        log.debug("MercadoPagoContextDto mapeado exitosamente para cuota {}", cuota.getChequeraCuotaId());
                    } catch (Exception e) {
                        log.debug("Error al obtener o mapear contexto de MercadoPago para la cuota {}: {}", cuota.getChequeraCuotaId(), e.getMessage());
                    }
                    
                    return new ChequeraCuotaDto(
                            cuota.getChequeraCuotaId(),
                            cuota.getCuotaId(),
                            cuota.getMes(),
                            cuota.getAnho(),
                            cuota.getVencimiento1(),
                            cuota.getImporte1(),
                            cuota.getVencimiento2(),
                            cuota.getImporte2(),
                            cuota.getVencimiento3(),
                            cuota.getImporte3(),
                            cuota.getPagado(),
                            modelMapper.map(productoService.findByProductoId(cuota.getProductoId()), ProductoDto.class),
                            pagosCuotaDto,
                            mercadoPagoContextDto);
                })
                .collect(Collectors.toList());
        log.debug("ChequeraCuotaDtos -> {}", Jsonifier.builder(chequeraCuotaDtos).build());
        log.debug("\n\nFormando ChequeraSerieDTO\n\n");
        assert chequeraSerie.getAlternativaId() != null;
        var chequeraData = new ChequeraSerieDto(chequeraSerie.getChequeraSerieId(),
                chequeraSerie.getFecha(),
                Objects.requireNonNull(chequeraSerie.getObservaciones()),
                chequeraSerie.getAlternativaId(),
                facultadDTO,
                tipoChequeraDTO,
                personaDTO,
                domicilioDTO,
                lectivoDTO,
                arancelTipoDTO,
                geograficaDTO,
                chequeraCuotaDtos);
        log.debug("ChequeraData -> {}", Jsonifier.builder(chequeraData).build());
        return chequeraData;
    }

    public List<ChequeraCuotaPagosDto> findAllCuotaPagosByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId) {
        log.debug("\n\nProcessing ChequeraService.findAllCuotaPagosByChequera\n\n");
        List<ChequeraCuota> cuotas = chequeraCuotaService.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaId(facultadId, tipoChequeraId, chequeraSerieId, alternativaId);
        log.debug("\n\nChequeraService.findAllCuotaPagosByChequera.cuotas -> {}\n\n", Jsonifier.builder(cuotas).build());
        List<ChequeraPago> pagos = chequeraPagoService.findAllByChequera(facultadId, tipoChequeraId, chequeraSerieId);
//        log.debug("pagos -> {}", Jsonifier.builder(pagos).build());

        var result = cuotas.stream()
                .map(cuota -> {
                    ChequeraCuotaPagosDto dto = modelMapper.map(cuota, ChequeraCuotaPagosDto.class);
                    dto.setProducto(cuota.getProducto());
                    // Filtrar los pagos de esta cuota específica usando chequeraCuotaId
                    List<ChequeraPago> pagosCuota = pagos.stream()
                            .filter(pago -> Objects.equals(pago.getChequeraCuotaId(), cuota.getChequeraCuotaId()))
                            .collect(Collectors.toList());
                    dto.setChequeraPagos(modelMapper.map(pagosCuota, new TypeToken<List<ChequeraPagoDto>>() {}.getType()));
                    return dto;
                })
                .collect(Collectors.toList());

        log.debug("Result -> {}", Jsonifier.builder(result).build());
        
        return result;
    }

    public ChequeraDetailDto constructStatusFromChequera(BigDecimal personaId, Integer facultadId) {
        log.debug("\n\nProcessing ChequeraService.constructStatusFromChequera\n\n");
        var persona = personaService.findByPersonaId(personaId);
        var lectivo = lectivoService.findByFecha(OffsetDateTime.now());
        var facultad = facultadService.findByFacultadId(facultadId);
        var chequeraSeries = chequeraSerieService.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoId(persona.getPersonaId(), persona.getDocumentoId(), facultad.getFacultadId(), lectivo.getLectivoId());
        
        // Convertir cada ChequeraSerie a ChequeraSerieDto usando constructChequeraDataDTO para incluir las cuotas
        List<ChequeraSerieDto> chequeraSeriesDto = chequeraSeries.stream()
                .map(this::constructChequeraDataDTO)
                .collect(Collectors.toList());
        
        return ChequeraDetailDto.builder()
                .persona(modelMapper.map(persona, PersonaDto.class))
                .lectivo(modelMapper.map(lectivo, LectivoDto.class))
                .facultad(modelMapper.map(facultad, FacultadDto.class))
                .chequeraSeries(chequeraSeriesDto)
                .build();
    }

}
