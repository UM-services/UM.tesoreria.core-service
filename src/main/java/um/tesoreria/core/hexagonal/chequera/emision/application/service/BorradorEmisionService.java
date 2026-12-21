package um.tesoreria.core.hexagonal.chequera.emision.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.application.service.ArancelTipoService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service.ChequeraCuotaService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.application.service.ChequeraPagoService;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPago;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.baja.application.service.BajaService;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.DatosBaja;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.emision.application.exception.EmisionException;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.ActualizarBorradorData;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.AlternativaEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.ArancelTipoEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.AvisoEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.BorradorChequera;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.BorradorCuota;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.ContextoEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.CrearBorradorData;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.DatosConstruccion;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.DeudaEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.DomicilioEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.EstadoBorrador;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.FuenteCompletado;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.PermisosEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.PersonaEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.PoliticaPreview;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.SerieEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.BorradorChequeraRepository;
import um.tesoreria.core.hexagonal.chequera.emision.domain.service.ReglasEmision;
import um.tesoreria.core.hexagonal.chequera.lectivoCuota.application.service.LectivoCuotaService;
import um.tesoreria.core.hexagonal.chequera.lectivoCuota.domain.model.LectivoCuota;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.application.service.TipoChequeraService;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequera;
import um.tesoreria.core.hexagonal.dependencias.geografica.application.service.GeograficaService;
import um.tesoreria.core.hexagonal.lectivo.application.service.LectivoService;
import um.tesoreria.core.hexagonal.dependencias.facultad.application.service.FacultadService;
import um.tesoreria.core.hexagonal.personas.domicilio.application.service.DomicilioService;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.model.Domicilio;
import um.tesoreria.core.hexagonal.personas.persona.application.service.PersonaService;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.Persona;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.DeudaPersonaDto;
import um.tesoreria.core.hexagonal.setup.application.service.SetupService;
import um.tesoreria.core.hexagonal.setup.domain.model.Setup;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.domain.ports.in.GetPermisosEfectivosUseCase;
import um.tesoreria.core.hexagonal.chequera.plantillaArancel.domain.model.PlantillaArancel;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.application.service.LectivoAlternativaService;
import um.tesoreria.core.hexagonal.chequera.plantillaArancel.domain.ports.in.PlantillaArancelUseCase;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Contexto y borrador de la emisión individual de chequeras.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BorradorEmisionService {

    private final PersonaService personaService;
    private final DomicilioService domicilioService;
    private final SetupService setupService;
    private final ChequeraSerieService chequeraSerieService;
    private final ChequeraCuotaService chequeraCuotaService;
    private final ChequeraPagoService chequeraPagoService;
    private final BajaService bajaService;
    private final LectivoCuotaService lectivoCuotaService;
    private final LectivoAlternativaService lectivoAlternativaService;
    private final TipoChequeraService tipoChequeraService;
    private final FacultadService facultadService;
    private final LectivoService lectivoService;
    private final GeograficaService geograficaService;
    private final ArancelTipoService arancelTipoService;
    private final PlantillaArancelUseCase plantillaArancelService;
    private final GetPermisosEfectivosUseCase getPermisosEfectivosUseCase;
    private final BorradorFactory borradorFactory;
    private final PoliticaArancelariaBorradorService politicaArancelariaBorradorService;
    private final BorradorChequeraRepository borradorRepository;

    // ------------------------------------------------------------------
    // Contexto (paso 1 del wizard)
    // ------------------------------------------------------------------

    @Transactional(readOnly = true)
    public ContextoEmision contexto(BigDecimal personaId, Integer documentoId, Integer lectivoId, Long usuarioId) {
        Persona persona = persona(personaId, documentoId);
        Domicilio domicilio = domicilio(personaId, documentoId);
        DeudaPersonaDto deuda = deuda(personaId, documentoId);
        Setup setup = setup();
        List<ChequeraSerie> series = chequeraSerieService.findAllByPersonaLectivo(personaId, documentoId, lectivoId);

        ContextoEmision contexto = ContextoEmision.builder()
                .lectivoId(lectivoId)
                .persona(PersonaEmision.builder()
                        .personaId(personaId)
                        .documentoId(documentoId)
                        .apellido(persona == null ? null : persona.getApellido())
                        .nombre(persona == null ? null : persona.getNombre())
                        .build())
                .domicilio(domicilioEmision(domicilio))
                .deuda(deudaEmision(deuda, setup))
                .permisos(permisos(usuarioId))
                .series(series.stream().map(this::serieEmision).toList())
                .build();

        contexto.getAvisos().addAll(avisosContexto(contexto));
        return contexto;
    }

    // ------------------------------------------------------------------
    // Borrador (pasos 2 y 3)
    // ------------------------------------------------------------------

    @Transactional
    public BorradorChequera crearBorrador(CrearBorradorData data, String usuarioId) {
        if (data.getPersonaId() == null || data.getDocumentoId() == null || data.getFacultadId() == null
                || data.getLectivoId() == null || data.getTipoChequeraId() == null) {
            throw new EmisionException(ReglasEmision.SIN_DATOS,
                    "Faltan datos obligatorios: persona, documento, facultad, lectivo y tipo de chequera");
        }
        Persona persona = persona(data.getPersonaId(), data.getDocumentoId());
        TipoChequera tipo = tipoChequera(data.getTipoChequeraId());
        List<ChequeraSerie> series = chequeraSerieService.findAllByPersonaLectivo(
                data.getPersonaId(), data.getDocumentoId(), data.getLectivoId());
        ChequeraSerie serie = resolverSerie(series, data);
        if (serie != null && data.getChequeraSerieId() != null && esDeBaja(serie)) {
            throw new EmisionException(ReglasEmision.CHEQUERA_DE_BAJA,
                    "La chequera " + serie.getChequeraSerieId()
                            + " está dada de baja: no se puede editar ni emitir. Cree una chequera nueva.");
        }

        // Un solo borrador por chequera: si ya hay uno abierto para esta serie (o, cuando la
        // chequera todavía no existe, para la misma persona/lectivo/facultad/tipo), se retoma y se
        // completan las cuotas faltantes. Las cuotas editadas a mano, pagadas, de baja o
        // compensadas se preservan.
        Optional<BorradorChequera> abierto = serie != null
                ? borradorRepository.findAbiertoBySerie(serie.getFacultadId(), serie.getTipoChequeraId(),
                        serie.getChequeraSerieId())
                : borradorRepository.findAbiertoByNueva(data.getPersonaId(), data.getDocumentoId(),
                        data.getLectivoId(), data.getFacultadId(), data.getTipoChequeraId());
        if (abierto.isPresent()) {
            log.debug("Borrador abierto reutilizado para {}/{}/{}: {}", data.getFacultadId(),
                    data.getTipoChequeraId(), serie == null ? "nueva" : serie.getChequeraSerieId(),
                    abierto.get().getBorradorId());
            return completarAlReutilizar(heredarArancelDeLaSerie(abierto.get(), serie), data.getFuente());
        }

        Domicilio domicilio = domicilio(data.getPersonaId(), data.getDocumentoId());

        Integer arancelTipoId = resolverArancelTipo(data.getArancelTipoId(), serie);
        List<AlternativaEmision> alternativas = alternativas(data.getFacultadId(), data.getLectivoId(),
                data.getTipoChequeraId());
        Integer alternativaId = Optional.ofNullable(data.getAlternativaId())
                .orElseGet(() -> serie != null && serie.getAlternativaId() != null
                        ? serie.getAlternativaId()
                        : alternativas.stream().map(AlternativaEmision::getAlternativaId).findFirst().orElse(null));

        List<LectivoCuota> diseno = lectivoCuotaService.findAllByFacultadLectivoTipo(
                data.getFacultadId(), data.getLectivoId(), data.getTipoChequeraId());
        List<ChequeraCuota> persistidas = serie == null ? List.of()
                : chequeraCuotaService.findAllByChequera(data.getFacultadId(), data.getTipoChequeraId(),
                        serie.getChequeraSerieId());

        // Beca y hpum son atributos de la serie: si el request no los trae se preservan. Una
        // reparación de una chequera existente no debe borrarlos (ni recalcular sin beca).
        // Distinguimos "no informado" (null) de "cero explícito" (0): con null se hereda la
        // beca de la serie; con 0 se limpia, incluidos resolución, fecha y usuario, para que
        // una beca cargada por error no se propague a las reemisiones.
        BigDecimal becaPorcentaje = data.getBecaPorcentaje();
        if (becaPorcentaje == null && serie != null && serie.getBecaPorcentaje() != null) {
            becaPorcentaje = serie.getBecaPorcentaje();
        }
        if (becaPorcentaje == null) {
            becaPorcentaje = BigDecimal.ZERO;
        }
        boolean sinBeca = becaPorcentaje.signum() == 0;
        String becaResolucion = sinBeca ? null
                : primeroNoVacio(data.getBecaResolucion(),
                        serie == null ? null : serie.getBecaResolucion());
        OffsetDateTime becaFecha = sinBeca ? null
                : data.getBecaFecha() != null ? data.getBecaFecha()
                        : serie == null ? null : serie.getBecaFecha();
        Long becaUserId = sinBeca ? null
                : data.getBecaUserId() != null ? data.getBecaUserId()
                        : serie == null ? null : serie.getBecaUserId();
        Byte hpum = data.getHpum() != null ? data.getHpum()
                : serie != null && serie.getHpum() != null ? serie.getHpum() : hpum(persona);

        DatosConstruccion datos = DatosConstruccion.builder()
                .facultadId(data.getFacultadId())
                .lectivoId(data.getLectivoId())
                .tipoChequeraId(data.getTipoChequeraId())
                .arancelTipoIdSeleccionado(arancelTipoId)
                .arancelTipoIdChequera(serie == null ? null : serie.getArancelTipoId())
                .becaPorcentaje(nz(becaPorcentaje))
                .calculaBeca(Boolean.TRUE.equals(data.getCalculaBeca()))
                .personaId(data.getPersonaId())
                .documentoId(data.getDocumentoId())
                .enTerminoAnterior(enTerminoAnterior(data.getPersonaId(), data.getDocumentoId(),
                        data.getLectivoId() - 1))
                .refrescarImportes(data.getFuente() == FuenteCompletado.PLANTILLA)
                .diseno(diseno)
                .alternativas(alternativas)
                .build();

        List<BorradorCuota> cuotas = borradorFactory.construir(persistidas, datos);
        if (data.getFuente() == FuenteCompletado.PLANTILLA) {
            agregarDesdePlantilla(cuotas, datos, arancelTipoId);
        }

        BorradorChequera borrador = BorradorChequera.builder()
                .estado(EstadoBorrador.ABIERTO)
                .personaId(data.getPersonaId())
                .documentoId(data.getDocumentoId())
                .facultadId(data.getFacultadId())
                .lectivoId(data.getLectivoId())
                .tipoChequeraId(data.getTipoChequeraId())
                .arancelTipoId(arancelTipoId)
                .alternativaId(alternativaId)
                .cursoId(data.getCursoId() != null ? data.getCursoId() : serie == null ? null : serie.getCursoId())
                .chequeraSerieId(serie == null ? null : serie.getChequeraSerieId())
                .fecha(data.getFecha() == null ? OffsetDateTime.now() : data.getFecha())
                .hpum(hpum)
                .becaPorcentaje(nz(becaPorcentaje))
                .becaResolucion(becaResolucion)
                .becaFecha(becaFecha)
                .becaUserId(becaUserId)
                .calculaBeca(Boolean.TRUE.equals(data.getCalculaBeca()))
                .emailPersonal(primeroNoVacio(data.getEmailPersonal(), domicilio == null ? null : domicilio.getEmailPersonal()))
                .emailInstitucional(primeroNoVacio(data.getEmailInstitucional(),
                        domicilio == null ? null : domicilio.getEmailInstitucional()))
                .emailCopia(tipo.getEmailCopia())
                .incluyeBarras(Boolean.TRUE.equals(data.getIncluyeBarras()))
                .copiaFacultad(Boolean.TRUE.equals(data.getCopiaFacultad()))
                .usuarioId(usuarioId)
                .cuotas(cuotas)
                .build();

        borrador.getAvisos().addAll(avisosBorrador(borrador, datos));
        BorradorChequera guardado = borradorRepository.save(borrador);
        return enriquecer(guardado);
    }

    @Transactional(readOnly = true)
    public BorradorChequera obtenerBorrador(Long borradorId) {
        return enriquecer(cargar(borradorId));
    }

    @Transactional(readOnly = true)
    public List<BorradorChequera> borradoresPendientes(String usuarioId) {
        return borradorRepository.findAllByUsuarioIdAndEstado(usuarioId, EstadoBorrador.ABIERTO)
                .stream().map(this::enriquecer).toList();
    }

    @Transactional
    public BorradorChequera actualizarBorrador(Long borradorId, ActualizarBorradorData data) {
        return actualizarBorrador(borradorId, data, null);
    }

    @Transactional
    public BorradorChequera actualizarBorrador(Long borradorId, ActualizarBorradorData data, Long usuarioId) {
        boolean puedeEditarBloqueadas = usuarioId != null
                && claves(usuarioId).contains("chequeras.emision.editarImportes");
        BorradorChequera borrador = cargarAbierto(borradorId);
        validarVersion(borrador, data.getVersion());

        boolean recalcular = data.getArancelTipoId() != null
                && !Objects.equals(data.getArancelTipoId(), borrador.getArancelTipoId())
                || data.getBecaPorcentaje() != null
                && nz(data.getBecaPorcentaje()).compareTo(nz(borrador.getBecaPorcentaje())) != 0
                || data.getCalculaBeca() != null && !Objects.equals(data.getCalculaBeca(), borrador.isCalculaBeca())
                || data.getAlternativaId() != null && !Objects.equals(data.getAlternativaId(), borrador.getAlternativaId());

        aplicarCabecera(borrador, data);

        List<BorradorCuota> cuotas = new ArrayList<>(borrador.getCuotas());
        if (recalcular) {
            cuotas = borradorFactory.construirDesdeBorrador(cuotas, datosConstruccion(borrador));
        }
        borradorFactory.aplicarEdiciones(cuotas, data.getCuotas(), puedeEditarBloqueadas);
        borrador.setCuotas(cuotas);

        return enriquecer(borradorRepository.save(borrador));
    }

    @Transactional
    public void descartarBorrador(Long borradorId) {
        BorradorChequera borrador = cargar(borradorId);
        if (borrador.getEstado() == EstadoBorrador.EMITIDO) {
            throw new EmisionException(ReglasEmision.BORRADOR_NO_ABIERTO,
                    "El borrador ya fue emitido y no puede descartarse");
        }
        borrador.setEstado(EstadoBorrador.DESCARTADO);
        borradorRepository.save(borrador);
    }

    /**
     * Al retomar un borrador abierto se completan las cuotas faltantes: el diseño y la plantilla
     * agregan las que no existen y refrescan las que no fueron editadas a mano, sin tocar pagadas,
     * de baja, compensadas ni manuales. Así una chequera incompleta no queda con cuotas sin precio
     * por reutilizar un borrador viejo.
     */
    private BorradorChequera completarAlReutilizar(BorradorChequera borrador, FuenteCompletado fuente) {
        try {
            return completarBorrador(borrador.getBorradorId(),
                    fuente == null ? FuenteCompletado.DISENO : fuente);
        } catch (RuntimeException e) {
            log.warn("No se pudieron completar las cuotas faltantes del borrador {}: {}",
                    borrador.getBorradorId(), e.getMessage());
            return enriquecer(borrador);
        }
    }

    @Transactional
    public BorradorChequera completarBorrador(Long borradorId, FuenteCompletado fuente) {
        BorradorChequera borrador = cargarAbierto(borradorId);
        FuenteCompletado origen = fuente == null ? FuenteCompletado.DISENO : fuente;
        DatosConstruccion datos = datosConstruccion(borrador);
        // "Plantilla" refresca los importes de las cuotas existentes si el diseño cambió; las
        // demás fuentes conservan la base original.
        datos.setRefrescarImportes(origen == FuenteCompletado.PLANTILLA);

        List<BorradorCuota> base = switch (origen) {
            case DISENO -> borrador.getCuotas().stream().filter(BorradorCuota::bloqueada).toList();
            default -> new ArrayList<>(borrador.getCuotas());
        };
        List<BorradorCuota> cuotas = borradorFactory.construirDesdeBorrador(new ArrayList<>(base), datos);
        preservarChequeraCuotaId(cuotas, borrador.getCuotas());
        if (origen == FuenteCompletado.PLANTILLA) {
            agregarDesdePlantilla(cuotas, datos, borrador.getArancelTipoId());
        }
        borrador.setCuotas(cuotas);
        return enriquecer(borradorRepository.save(borrador));
    }

    /**
     * Mantiene el vínculo con la cuota real cuando una reconstrucción del borrador (por ejemplo
     * "Completar (diseño)") reemplaza objetos {@link BorradorCuota}. Sin este paso, las cuotas
     * impagas se recrean desde el diseño con {@code chequeraCuotaId = null} y la emisión intenta
     * insertarlas de nuevo, chocando con la unique de {@code chequera_cuota}.
     */
    private void preservarChequeraCuotaId(List<BorradorCuota> reconstruidas, List<BorradorCuota> originales) {
        if (reconstruidas == null || originales == null) {
            return;
        }
        Map<String, Long> vinculos = originales.stream()
                .filter(cuota -> cuota.getChequeraCuotaId() != null)
                .collect(Collectors.toMap(BorradorCuota::key, BorradorCuota::getChequeraCuotaId,
                        (primera, segunda) -> primera));
        for (BorradorCuota cuota : reconstruidas) {
            if (cuota.getChequeraCuotaId() == null) {
                Long vinculo = vinculos.get(cuota.key());
                if (vinculo != null) {
                    cuota.setChequeraCuotaId(vinculo);
                }
            }
        }
    }

    /**
     * "Aplicar P.A.": replica {@code politicaArancelaria/recalculate/.../plazo/10} pero
     * sin persistir la cuota real (sólo toca el borrador).
     */
    @Transactional
    public BorradorChequera aplicarPoliticaArancelaria(Long borradorId, Integer productoId, Integer alternativaId,
                                                        Integer cuotaId) {
        return aplicarPoliticaArancelaria(borradorId, productoId, alternativaId, cuotaId, null, null);
    }

    @Transactional
    public BorradorChequera aplicarPoliticaArancelaria(Long borradorId, Integer productoId, Integer alternativaId,
                                                        Integer cuotaId, Integer tipoChequeraReferenciaId,
                                                        Long usuarioId) {
        BorradorChequera borrador = cargarAbierto(borradorId);
        BorradorCuota cuota = borrador.cuota(productoId, alternativaId, cuotaId);
        if (cuota == null) {
            throw new EmisionException(ReglasEmision.SIN_CUOTAS,
                    "No existe la cuota " + productoId + "." + alternativaId + "." + cuotaId + " en el borrador");
        }
        if (!cuota.politicaAplicable()) {
            throw new EmisionException(ReglasEmision.CUOTA_NO_APLICA_POLITICA,
                    "La cuota " + cuota.key() + " está pagada, de baja o compensada y no admite Aplicar P.A.");
        }
        if (tipoChequeraReferenciaId != null && usuarioId != null
                && !claves(usuarioId).contains(ReglasEmision.CLAVE_REFERENCIA_TIPO)) {
            throw new EmisionException(ReglasEmision.SIN_PERMISO_REFERENCIA,
                    "No tiene permiso para elegir un tipo de chequera de referencia");
        }

        var resultado = tipoChequeraReferenciaId == null
                ? politicaArancelariaBorradorService.calcular(borrador, cuota)
                : politicaArancelariaBorradorService.calcular(borrador, cuota,
                        tipoChequeraReferenciaId);
        OffsetDateTime ahora = OffsetDateTime.now();
        cuota.setVencimiento3(ahora.toLocalDate().atStartOfDay().atOffset(ahora.getOffset())
                .plusDays(ReglasEmision.PLAZO_POLITICA_DIAS));
        cuota.setManual((byte) 1);
        cuota.setModificado((byte) 1);
        cuota.setBloqueado((byte) 1);
        log.info("Politica - cuota {} importe3={} referencia={} origen={} tipoReferencia={} valorReferencia={} regla={}",
                cuota.key(), resultado.importe3(),
                resultado.referencia().presente() ? resultado.referencia().key() : "sin referencia",
                resultado.referencia().origen(), tipoChequeraReferenciaId,
                resultado.valorReferencia(), resultado.regla());
        return enriquecer(borradorRepository.save(borrador));
    }

    @Transactional(readOnly = true)
    public PoliticaPreview previewPoliticaArancelaria(Long borradorId, Integer productoId,
                                                       Integer alternativaId, Integer cuotaId,
                                                       Long usuarioId) {
        // El borrador persistido no guarda geografica_id; la sede se deriva del tipo de chequera.
        BorradorChequera borrador = cargarAbierto(borradorId);
        sedeEmision(borrador);
        BorradorCuota cuota = borrador.cuota(productoId, alternativaId, cuotaId);
        if (cuota == null) {
            throw new EmisionException(ReglasEmision.SIN_CUOTAS,
                    "No existe la cuota " + productoId + "." + alternativaId + "." + cuotaId + " en el borrador");
        }
        if (!cuota.politicaAplicable()) {
            throw new EmisionException(ReglasEmision.CUOTA_NO_APLICA_POLITICA,
                    "La cuota " + cuota.key() + " está pagada, de baja o compensada y no admite Aplicar P.A.");
        }
        Integer lectivoCorriente = lectivoService.findByFecha(OffsetDateTime.now()).getLectivoId();
        boolean puedeElegir = usuarioId != null
                && claves(usuarioId).contains(ReglasEmision.CLAVE_REFERENCIA_TIPO);
        return politicaArancelariaBorradorService.preview(borrador, cuota, puedeElegir,
                lectivoCorriente, LocalDate.now());
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    public BorradorChequera cargar(Long borradorId) {
        return borradorRepository.findById(borradorId)
                .orElseThrow(() -> new EmisionException(ReglasEmision.SIN_DATOS,
                        "Borrador " + borradorId + " inexistente"));
    }

    public BorradorChequera cargarAbierto(Long borradorId) {
        BorradorChequera borrador = cargar(borradorId);
        if (borrador.getEstado() != EstadoBorrador.ABIERTO) {
            throw new EmisionException(ReglasEmision.BORRADOR_NO_ABIERTO,
                    "El borrador está " + borrador.getEstado() + " y no admite cambios");
        }
        return borrador;
    }

    public DatosConstruccion datosConstruccion(BorradorChequera borrador) {
        List<AlternativaEmision> alternativas = alternativas(borrador.getFacultadId(), borrador.getLectivoId(),
                borrador.getTipoChequeraId());
        Integer arancelTipoIdChequera = borrador.getChequeraSerieId() == null ? null : serie(borrador)
                .map(ChequeraSerie::getArancelTipoId).orElse(null);
        return DatosConstruccion.builder()
                .facultadId(borrador.getFacultadId())
                .lectivoId(borrador.getLectivoId())
                .tipoChequeraId(borrador.getTipoChequeraId())
                .arancelTipoIdSeleccionado(borrador.getArancelTipoId())
                .arancelTipoIdChequera(arancelTipoIdChequera)
                .becaPorcentaje(nz(borrador.getBecaPorcentaje()))
                .calculaBeca(borrador.isCalculaBeca())
                .personaId(borrador.getPersonaId())
                .documentoId(borrador.getDocumentoId())
                .enTerminoAnterior(enTerminoAnterior(borrador.getPersonaId(), borrador.getDocumentoId(),
                        borrador.getLectivoId() - 1))
                .diseno(lectivoCuotaService.findAllByFacultadLectivoTipo(borrador.getFacultadId(),
                        borrador.getLectivoId(), borrador.getTipoChequeraId()))
                .alternativas(alternativas)
                .build();
    }

    /**
     * Enriquecimiento liviano para consultas y exportaciones: nombres, persona, sede, alternativas
     * y aranceles. Omite avisos y la reconstrucción del contexto, que no se usan en una planilla.
     */
    public BorradorChequera enriquecerParaConsulta(BorradorChequera borrador) {
        if (borrador == null) {
            return null;
        }
        borrador.setFacultadNombre(facultadNombre(borrador.getFacultadId()));
        borrador.setTipoChequeraNombre(tipoChequeraNombre(borrador.getTipoChequeraId()));
        borrador.setLectivoNombre(lectivoNombre(borrador.getLectivoId()));
        personaEmision(borrador);
        sedeEmision(borrador);
        borrador.setAlternativas(alternativas(borrador.getFacultadId(), borrador.getLectivoId(),
                borrador.getTipoChequeraId()));
        borrador.setArancelTipos(arancelTipos(borrador.getLectivoId(), borrador.getArancelTipoId()));
        return borrador;
    }

    public BorradorChequera enriquecer(BorradorChequera borrador) {
        if (borrador == null) {
            return null;
        }
        borrador.setFacultadNombre(facultadNombre(borrador.getFacultadId()));
        borrador.setTipoChequeraNombre(tipoChequeraNombre(borrador.getTipoChequeraId()));
        borrador.setLectivoNombre(lectivoNombre(borrador.getLectivoId()));
        personaEmision(borrador);
        sedeEmision(borrador);
        borrador.setAlternativas(alternativas(borrador.getFacultadId(), borrador.getLectivoId(),
                borrador.getTipoChequeraId()));
        borrador.setArancelTipos(arancelTipos(borrador.getLectivoId(), borrador.getArancelTipoId()));
        borrador.setAvisos(avisosBorrador(borrador, datosConstruccionSeguro(borrador)));
        return borrador;
    }

    private DatosConstruccion datosConstruccionSeguro(BorradorChequera borrador) {
        try {
            return datosConstruccion(borrador);
        } catch (RuntimeException e) {
            log.warn("No se pudo reconstruir el contexto del borrador {}: {}", borrador.getBorradorId(), e.getMessage());
            return DatosConstruccion.builder()
                    .becaPorcentaje(nz(borrador.getBecaPorcentaje()))
                    .calculaBeca(borrador.isCalculaBeca())
                    .build();
        }
    }

    private List<AvisoEmision> avisosBorrador(BorradorChequera borrador, DatosConstruccion datos) {
        List<AvisoEmision> avisos = new ArrayList<>();
        if (borrador.getCuotas() == null || borrador.getCuotas().isEmpty()) {
            avisos.add(AvisoEmision.bloqueante(ReglasEmision.SIN_CUOTAS,
                    "No hay cuotas en el borrador. Use \"Completar faltantes\" o cargue las cuotas manualmente"));
        }
        if (borrador.getAlternativaId() == null) {
            avisos.add(AvisoEmision.bloqueante(ReglasEmision.SIN_ALTERNATIVA,
                    "Debe seleccionar una alternativa de pago"));
        }
        if (borrador.getArancelTipoId() == null || borrador.getArancelTipoId() == 0) {
            avisos.add(AvisoEmision.bloqueante(ReglasEmision.SIN_ARANCEL_TIPO,
                    "Debe seleccionar el tipo de arancel antes de emitir"));
        }
        if (borrador.getEmailPersonal() == null || borrador.getEmailPersonal().isBlank()) {
            avisos.add(AvisoEmision.bloqueante(ReglasEmision.SIN_EMAIL_PERSONAL,
                    "El mail personal es obligatorio para emitir"));
        } else if (!ReglasEmision.emailValido(borrador.getEmailPersonal())) {
            avisos.add(AvisoEmision.bloqueante(ReglasEmision.EMAIL_INVALIDO,
                    "El mail personal no tiene un formato válido"));
        }
        if (datos.isEnTerminoAnterior()) {
            avisos.add(AvisoEmision.informativo("DESCUENTO_PAGO_TERMINO",
                    "La persona pagó en término el lectivo anterior: se aplicó el descuento por pago en término"));
        }
        return avisos;
    }

    private List<AvisoEmision> avisosContexto(ContextoEmision contexto) {
        List<AvisoEmision> avisos = new ArrayList<>();
        if (contexto.getDeuda() != null && contexto.getDeuda().isExcedida()) {
            avisos.add(AvisoEmision.informativo(ReglasEmision.DEUDA_EXCEDIDA,
                    "La persona tiene " + contexto.getDeuda().getCuotas() + " cuotas impagas y el tope es "
                            + contexto.getDeuda().getCuotasPermitidas()
                            + ". La emisión requerirá autorización adicional"));
        }
        if (contexto.getDomicilio() == null || contexto.getDomicilio().getEmailPersonal() == null
                || contexto.getDomicilio().getEmailPersonal().isBlank()) {
            avisos.add(AvisoEmision.bloqueante(ReglasEmision.SIN_EMAIL_PERSONAL,
                    "El domicilio no tiene mail personal; complete el mail en el paso 2"));
        }
        contexto.getSeries().stream().filter(SerieEmision::isPagada).forEach(serie ->
                avisos.add(AvisoEmision.informativo(ReglasEmision.CHEQUERA_PAGADA,
                        "La chequera " + serie.getChequeraSerieId() + " ya está totalmente paga")));
        return avisos;
    }

    private void agregarDesdePlantilla(List<BorradorCuota> cuotas, DatosConstruccion datos, Integer arancelTipoId) {
        List<PlantillaArancel> plantilla = plantillaArancelService.findAllByPlantilla(datos.getFacultadId(),
                datos.getLectivoId(), datos.getTipoChequeraId(), arancelTipoId);
        CuotasIndex index = new CuotasIndex(cuotas);
        for (PlantillaArancel fila : plantilla) {
            if (index.contiene(fila.getProductoId(), fila.getAlternativaId(), fila.getCuotaId())) {
                continue;
            }
            Integer tramoId = datos.getDiseno().stream()
                    .filter(cuota -> Objects.equals(cuota.getProductoId(), fila.getProductoId())
                            && Objects.equals(cuota.getAlternativaId(), fila.getAlternativaId())
                            && Objects.equals(cuota.getCuotaId(), fila.getCuotaId()))
                    .map(LectivoCuota::getTramoId)
                    .findFirst().orElse(null);
            cuotas.add(nuevaDesdePlantilla(fila, datos, tramoId, arancelTipoId));
        }
    }

    /**
     * Convierte una fila de la plantilla de arancel en una cuota del borrador aplicando la beca de
     * la serie. La plantilla sólo trae el arancel; sin este paso las cuotas faltantes quedaban a
     * precio de lista aunque la chequera tuviera beca.
     */
    BorradorCuota nuevaDesdePlantilla(PlantillaArancel fila, DatosConstruccion datos, Integer tramoId,
                                      Integer arancelTipoId) {
        BigDecimal beca = ReglasEmision.becaAplicable(datos.getBecaPorcentaje(), fila.getProductoId());
        return BorradorCuota.builder()
                .productoId(fila.getProductoId())
                .alternativaId(fila.getAlternativaId())
                .cuotaId(fila.getCuotaId())
                .mes(fila.getMes())
                .anio(fila.getAnho())
                .vencimiento1(fila.getVencimiento1())
                .vencimiento2(fila.getVencimiento2())
                .vencimiento3(fila.getVencimiento3())
                .importe1Original(ReglasEmision.redondear2(fila.getImporte1original()))
                .importe2Original(ReglasEmision.redondear2(fila.getImporte2original()))
                .importe3Original(ReglasEmision.redondear2(fila.getImporte3original()))
                .importe1Borrador(ReglasEmision.aplicarBecaYArancel(fila.getImporte1original(), beca,
                        fila.getPorcentaje()))
                .importe2Borrador(ReglasEmision.aplicarBecaYArancel(fila.getImporte2original(), beca,
                        fila.getPorcentaje()))
                .importe3Borrador(ReglasEmision.aplicarBecaYArancel(fila.getImporte3original(), beca,
                        fila.getPorcentaje()))
                .arancelTipoId(arancelTipoId)
                .tramoId(tramoId)
                .descuentoPagoTermino(BigDecimal.ZERO)
                .pagado((byte) 0)
                .baja((byte) 0)
                .manual((byte) 0)
                .compensada((byte) 0)
                .modificado((byte) 1)
                .bloqueado((byte) 0)
                .build();
    }

    private void aplicarCabecera(BorradorChequera borrador, ActualizarBorradorData data) {
        if (data.getArancelTipoId() != null) {
            borrador.setArancelTipoId(data.getArancelTipoId());
        }
        if (data.getAlternativaId() != null) {
            borrador.setAlternativaId(data.getAlternativaId());
        }
        if (data.getCursoId() != null) {
            borrador.setCursoId(data.getCursoId());
        }
        if (data.getFecha() != null) {
            borrador.setFecha(data.getFecha());
        }
        if (data.getHpum() != null) {
            borrador.setHpum(data.getHpum());
        }
        boolean sinBeca = data.getBecaPorcentaje() != null && data.getBecaPorcentaje().signum() == 0;
        if (data.getBecaPorcentaje() != null) {
            borrador.setBecaPorcentaje(data.getBecaPorcentaje());
        }
        if (sinBeca) {
            // Un 0 explícito limpia la beca completa, no sólo el porcentaje.
            borrador.setBecaResolucion(null);
            borrador.setBecaFecha(null);
            borrador.setBecaUserId(null);
        } else {
            if (data.getBecaResolucion() != null) {
                borrador.setBecaResolucion(data.getBecaResolucion());
            }
            if (data.getBecaFecha() != null) {
                borrador.setBecaFecha(data.getBecaFecha());
            }
            if (data.getBecaUserId() != null) {
                borrador.setBecaUserId(data.getBecaUserId());
            }
        }
        if (data.getCalculaBeca() != null) {
            borrador.setCalculaBeca(data.getCalculaBeca());
        }
        if (data.getEmailPersonal() != null) {
            borrador.setEmailPersonal(data.getEmailPersonal());
        }
        if (data.getEmailInstitucional() != null) {
            borrador.setEmailInstitucional(data.getEmailInstitucional());
        }
        if (data.getIncluyeBarras() != null) {
            borrador.setIncluyeBarras(data.getIncluyeBarras());
        }
        if (data.getCopiaFacultad() != null) {
            borrador.setCopiaFacultad(data.getCopiaFacultad());
        }
    }

    private void validarVersion(BorradorChequera borrador, Integer version) {
        if (version != null && borrador.getVersion() != null && !version.equals(borrador.getVersion())) {
            throw new EmisionException(ReglasEmision.BORRADOR_DESACTUALIZADO,
                    "El borrador fue modificado por otra sesión (versión enviada " + version
                            + ", actual " + borrador.getVersion() + ")");
        }
    }

    public boolean enTerminoAnterior(BigDecimal personaId, Integer documentoId, Integer lectivoId) {
        if (lectivoId == null || lectivoId < 1) {
            return false;
        }
        List<ChequeraSerie> series = chequeraSerieService.findAllByPersonaLectivo(personaId, documentoId, lectivoId);
        if (series.isEmpty()) {
            return false;
        }
        ChequeraSerie serie = series.get(0);
        List<ChequeraCuota> cuotas = chequeraCuotaService
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaId(serie.getFacultadId(),
                        serie.getTipoChequeraId(), serie.getChequeraSerieId(), serie.getAlternativaId());
        for (ChequeraCuota cuota : cuotas) {
            if (!BorradorCuota.esVerdadero(cuota.getPagado()) && !BorradorCuota.esVerdadero(cuota.getBaja())) {
                return false;
            }
            List<ChequeraPago> pagos = chequeraPagoService.findAllByCuota(cuota.getFacultadId(),
                    cuota.getTipoChequeraId(), cuota.getChequeraSerieId(), cuota.getProductoId(),
                    cuota.getAlternativaId(), cuota.getCuotaId());
            Optional<ChequeraPago> pagoOrdenCero = pagos.stream()
                    .filter(pago -> pago.getOrden() != null && pago.getOrden() == 0).findFirst();
            if (pagoOrdenCero.isEmpty() || pagoOrdenCero.get().getFecha() == null
                    || pagoOrdenCero.get().getFecha().isAfter(cuota.getVencimiento1())) {
                return false;
            }
        }
        return true;
    }

    private ChequeraSerie resolverSerie(List<ChequeraSerie> series, CrearBorradorData data) {
        if (data.getChequeraSerieId() != null && data.getChequeraSerieId() > 0) {
            return series.stream()
                    .filter(serie -> Objects.equals(serie.getFacultadId(), data.getFacultadId())
                            && Objects.equals(serie.getTipoChequeraId(), data.getTipoChequeraId())
                            && Objects.equals(serie.getChequeraSerieId(), data.getChequeraSerieId()))
                    .findFirst()
                    .orElseThrow(() -> new EmisionException(ReglasEmision.SIN_DATOS,
                            "La chequera " + data.getChequeraSerieId() + " no pertenece a la persona en el lectivo"));
        }
        return series.stream()
                .filter(serie -> Objects.equals(serie.getFacultadId(), data.getFacultadId())
                        && Objects.equals(serie.getTipoChequeraId(), data.getTipoChequeraId()))
                .findFirst().orElse(null);
    }

    /**
     * Tipo de arancel del borrador.
     *
     * <p>El legacy precarga el combo con el arancel de la chequera al seleccionar la fila
     * ({@code frmImpChequera:1040}) y no deja emitir sin arancel ({@code frm:1005}). Si el
     * request no trae uno válido se hereda el de la serie: escribir {@code 0} en
     * {@code chequera_serie.ChS_ArT_ID} rompe la FK contra {@code arancel_tipo}.</p>
     */
    private Integer resolverArancelTipo(Integer solicitado, ChequeraSerie serie) {
        if (solicitado != null && solicitado > 0) {
            return solicitado;
        }
        if (serie != null && serie.getArancelTipoId() != null && serie.getArancelTipoId() > 0) {
            log.debug("Borrador sin tipo de arancel: se hereda {} de la chequera {}", serie.getArancelTipoId(),
                    serie.getChequeraSerieId());
            return serie.getArancelTipoId();
        }
        return 0;
    }

    /**
     * Repara un borrador abierto que quedó con arancel {@code 0} (creado por una versión que no
     * heredaba el arancel de la serie): copia el arancel de la chequera y reconstruye las cuotas,
     * igual que "Guardar" con el arancel elegido. Sin esto el borrador no se puede emitir porque
     * {@code chequera_serie.ChS_ArT_ID} y {@code chequera_cuota.arancel_tipo_id} son FK a
     * {@code arancel_tipo}.
     */
    private BorradorChequera heredarArancelDeLaSerie(BorradorChequera borrador, ChequeraSerie serie) {
        if (serie == null || serie.getArancelTipoId() == null || serie.getArancelTipoId() == 0
                || borrador.getArancelTipoId() != null && borrador.getArancelTipoId() > 0) {
            return borrador;
        }
        log.warn("Borrador {} sin tipo de arancel: se hereda {} de la chequera {}", borrador.getBorradorId(),
                serie.getArancelTipoId(), serie.getChequeraSerieId());
        borrador.setArancelTipoId(serie.getArancelTipoId());
        try {
            if (borrador.getCuotas() != null && !borrador.getCuotas().isEmpty()) {
                borrador.setCuotas(borradorFactory.construirDesdeBorrador(new ArrayList<>(borrador.getCuotas()),
                        datosConstruccion(borrador)));
            }
        } catch (RuntimeException e) {
            // La emisión vuelve a resolver el arancel de las cuotas: no romper el alta del borrador.
            log.warn("No se pudieron recalcular las cuotas del borrador {} al heredar el arancel: {}",
                    borrador.getBorradorId(), e.getMessage());
        }
        return borradorRepository.save(borrador);
    }

    private Optional<ChequeraSerie> serie(BorradorChequera borrador) {
        if (borrador.getChequeraSerieId() == null) {
            return Optional.empty();
        }
        return chequeraSerieService.findAllByPersonaLectivo(borrador.getPersonaId(), borrador.getDocumentoId(),
                        borrador.getLectivoId()).stream()
                .filter(serie -> Objects.equals(serie.getFacultadId(), borrador.getFacultadId())
                        && Objects.equals(serie.getTipoChequeraId(), borrador.getTipoChequeraId())
                        && Objects.equals(serie.getChequeraSerieId(), borrador.getChequeraSerieId()))
                .findFirst();
    }

    private SerieEmision serieEmision(ChequeraSerie serie) {
        TipoChequera tipo = tipoChequeraSeguro(serie.getTipoChequeraId());
        Optional<DatosBaja> baja = bajaService.findDatosByUnique(serie.getFacultadId(),
                serie.getTipoChequeraId(), serie.getChequeraSerieId());
        return SerieEmision.builder()
                .chequeraId(serie.getChequeraId())
                .facultadId(serie.getFacultadId())
                .facultadNombre(serie.getFacultad() != null ? serie.getFacultad().getNombre() : null)
                .tipoChequeraId(serie.getTipoChequeraId())
                .tipoChequeraNombre(tipo != null ? tipo.getNombre() : null)
                .chequeraSerieId(serie.getChequeraSerieId())
                .claseChequeraId(tipo != null ? tipo.getClaseChequeraId() : null)
                .geograficaId(serie.getGeograficaId() != null ? serie.getGeograficaId()
                        : tipo != null ? tipo.getGeograficaId() : null)
                .geograficaNombre(serie.getGeografica() != null ? serie.getGeografica().getNombre() : null)
                .arancelTipoId(serie.getArancelTipoId())
                .arancelTipoDescripcion(serie.getArancelTipo() != null
                        ? serie.getArancelTipo().getDescripcion() : null)
                .alternativaId(serie.getAlternativaId())
                .cursoId(serie.getCursoId())
                .becaPorcentaje(serie.getBecaPorcentaje())
                .becaResolucion(serie.getBecaResolucion())
                .becaFecha(serie.getBecaFecha())
                .fecha(serie.getFecha())
                .ultimoEnvio(serie.getUltimoEnvio())
                .enviado(serie.getEnviado())
                .retenida(serie.getRetenida())
                .pagada(esPagada(serie))
                .deBaja(baja.isPresent())
                .bajaFecha(baja.map(DatosBaja::fecha).orElse(null))
                .bajaObservaciones(baja.map(DatosBaja::observaciones).orElse(null))
                .build();
    }

    private boolean esDeBaja(ChequeraSerie serie) {
        return bajaService.findDatosByUnique(serie.getFacultadId(), serie.getTipoChequeraId(),
                serie.getChequeraSerieId()).isPresent();
    }

    private boolean esPagada(ChequeraSerie serie) {
        List<ChequeraCuota> cuotas = chequeraCuotaService
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaId(serie.getFacultadId(),
                        serie.getTipoChequeraId(), serie.getChequeraSerieId(), serie.getAlternativaId());
        return !cuotas.isEmpty() && cuotas.stream().allMatch(cuota -> BorradorCuota.esVerdadero(cuota.getPagado()));
    }

    public List<AlternativaEmision> alternativas(Integer facultadId, Integer lectivoId, Integer tipoChequeraId) {
        return lectivoAlternativaService.findAllByFacultadLectivoTipo(facultadId, lectivoId, tipoChequeraId)
                .stream()
                .map(alternativa -> AlternativaEmision.builder()
                        .alternativaId(alternativa.getAlternativaId())
                        .productoId(alternativa.getProductoId())
                        .titulo(alternativa.getTitulo())
                        .cuotas(alternativa.getCuotas())
                        .descuentoPagoTermino(alternativa.getDescuentoPagoTermino())
                        .build())
                .toList();
    }

    /**
     * Tipos de arancel que ofrece el borrador.
     *
     * <p>{@code cboArancelTipo}: si el lectivo es {@code >= 37} sólo se ofrecen los habilitados
     * ({@code frmImpChequera:1292-1296}); con lectivos viejos se ofrecen todos. El arancel que ya
     * tiene el borrador se agrega siempre, para no dejar sin opción a un borrador creado con un
     * arancel que hoy está deshabilitado.</p>
     */
    public List<ArancelTipoEmision> arancelTipos(Integer lectivoId, Integer arancelTipoIdActual) {
        boolean soloHabilitados = lectivoId != null && lectivoId >= ReglasEmision.LECTIVO_ARANCELES_HABILITADOS;
        List<ArancelTipoEmision> tipos = new ArrayList<>((soloHabilitados
                ? arancelTipoService.findAllHabilitados()
                : arancelTipoService.findAll())
                .stream()
                .map(tipo -> ArancelTipoEmision.builder()
                        .arancelTipoId(tipo.getArancelTipoId())
                        .nombre(tipo.getDescripcion())
                        .build())
                .toList());
        if (arancelTipoIdActual != null && arancelTipoIdActual > 0
                && tipos.stream().noneMatch(tipo -> Objects.equals(tipo.getArancelTipoId(), arancelTipoIdActual))) {
            try {
                var actual = arancelTipoService.findByArancelTipoId(arancelTipoIdActual);
                tipos.add(ArancelTipoEmision.builder()
                        .arancelTipoId(actual.getArancelTipoId())
                        .nombre(actual.getDescripcion())
                        .build());
                tipos.sort(java.util.Comparator.comparing(ArancelTipoEmision::getArancelTipoId));
            } catch (RuntimeException e) {
                log.warn("El borrador referencia el arancel {} que no existe en arancel_tipo", arancelTipoIdActual);
            }
        }
        return tipos;
    }

    private PermisosEmision permisos(Long usuarioId) {
        Set<String> claves = claves(usuarioId);
        return PermisosEmision.builder()
                .puedeEmitir(usuarioId == null || claves.contains("chequeras.emision.individual"))
                .puedeImprimir(usuarioId == null || claves.contains("chequeras.imprimir"))
                .puedeModificar(usuarioId == null || claves.contains("chequeras.modificar"))
                // Sin X-User-Id no hay override del candado manual (decisión P4).
                .puedeEditarImportes(usuarioId != null && claves.contains("chequeras.emision.editarImportes"))
                .puedeForzarDeuda(usuarioId == null || claves.contains("chequeras.emision.forzar"))
                .build();
    }

    public Set<String> claves(Long usuarioId) {
        if (usuarioId == null) {
            return Set.of();
        }
        try {
            var efectivo = getPermisosEfectivosUseCase.getPermisosEfectivos(usuarioId);
            return efectivo.getPermisos() == null ? Set.of() : new java.util.LinkedHashSet<>(efectivo.getPermisos());
        } catch (RuntimeException e) {
            log.warn("No se pudieron obtener permisos del usuario {}: {}", usuarioId, e.getMessage());
            return Set.of();
        }
    }

    private DeudaEmision deudaEmision(DeudaPersonaDto deuda, Setup setup) {
        int cuotas = deuda == null || deuda.getCuotas() == null ? 0 : deuda.getCuotas();
        Integer permitidas = setup == null ? null : setup.getCuotasPermitidas();
        return DeudaEmision.builder()
                .cuotas(cuotas)
                .importe(deuda == null ? BigDecimal.ZERO : nz(deuda.getDeuda()))
                .cuotasPermitidas(permitidas)
                .excedida(permitidas != null && cuotas > permitidas)
                .build();
    }

    private DomicilioEmision domicilioEmision(Domicilio domicilio) {
        if (domicilio == null) {
            return null;
        }
        return DomicilioEmision.builder()
                .domicilioId(domicilio.getDomicilioId())
                .emailPersonal(domicilio.getEmailPersonal())
                .emailInstitucional(domicilio.getEmailInstitucional())
                .emailPagador(domicilio.getEmailPagador())
                .emailPersonalValido(ReglasEmision.emailValido(domicilio.getEmailPersonal()))
                .emailInstitucionalValido(ReglasEmision.emailValido(domicilio.getEmailInstitucional()))
                .build();
    }

    private Persona persona(BigDecimal personaId, Integer documentoId) {
        try {
            return personaService.findByUnique(personaId, documentoId);
        } catch (RuntimeException e) {
            throw new EmisionException(ReglasEmision.SIN_DATOS,
                    "No existe la persona " + personaId + "/" + documentoId);
        }
    }

    private Domicilio domicilio(BigDecimal personaId, Integer documentoId) {
        try {
            return domicilioService.findByUnique(personaId, documentoId);
        } catch (RuntimeException e) {
            log.warn("Sin domicilio para {}/{}: {}", personaId, documentoId, e.getMessage());
            return null;
        }
    }

    private DeudaPersonaDto deuda(BigDecimal personaId, Integer documentoId) {
        try {
            return personaService.deudaByPersona(personaId, documentoId);
        } catch (RuntimeException e) {
            log.warn("No se pudo calcular la deuda de {}/{}: {}", personaId, documentoId, e.getMessage());
            return null;
        }
    }

    private Setup setup() {
        try {
            return setupService.findLastOrFail();
        } catch (RuntimeException e) {
            return null;
        }
    }

    private TipoChequera tipoChequera(Integer tipoChequeraId) {
        try {
            return tipoChequeraService.findByTipoChequeraId(tipoChequeraId);
        } catch (RuntimeException e) {
            throw new EmisionException(ReglasEmision.SIN_DATOS,
                    "No existe el tipo de chequera " + tipoChequeraId);
        }
    }

    private TipoChequera tipoChequeraSeguro(Integer tipoChequeraId) {
        try {
            return tipoChequeraService.findByTipoChequeraId(tipoChequeraId);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private String facultadNombre(Integer facultadId) {
        if (facultadId == null) {
            return null;
        }
        try {
            return facultadService.findByFacultadId(facultadId).getNombre();
        } catch (RuntimeException e) {
            return null;
        }
    }

    private String tipoChequeraNombre(Integer tipoChequeraId) {
        if (tipoChequeraId == null) {
            return null;
        }
        TipoChequera tipo = tipoChequeraSeguro(tipoChequeraId);
        return tipo == null ? null : tipo.getNombre();
    }

    private static Byte hpum(Persona persona) {
        return persona == null || persona.getHpum() == null ? 0 : persona.getHpum();
    }

    private static BigDecimal nz(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }

    private static String primeroNoVacio(String primero, String segundo) {
        return primero != null && !primero.isBlank() ? primero : segundo;
    }

    private String lectivoNombre(Integer lectivoId) {
        try {
            return lectivoService.findByLectivoId(lectivoId).getNombre();
        } catch (RuntimeException e) {
            return null;
        }
    }

    /**
     * Apellido y nombre para listar los borradores: el nombre vive en {@code persona}, no en el
     * borrador. Nunca rompe el enriquecido si la persona no existe.
     */
    private void personaEmision(BorradorChequera borrador) {
        try {
            var persona = personaService.findByUnique(borrador.getPersonaId(), borrador.getDocumentoId());
            borrador.setPersonaApellido(persona == null ? null : persona.getApellido());
            borrador.setPersonaNombre(persona == null ? null : persona.getNombre());
        } catch (RuntimeException e) {
            log.debug("Borrador {}: sin datos de persona {}", borrador.getBorradorId(), borrador.getPersonaId());
        }
    }

    /**
     * Sede del borrador: la define el tipo de chequera (igual que {@code chequera_serie.geografica}).
     */
    private void sedeEmision(BorradorChequera borrador) {
        TipoChequera tipo = tipoChequeraSeguro(borrador.getTipoChequeraId());
        if (tipo == null || tipo.getGeograficaId() == null) {
            return;
        }
        borrador.setGeograficaId(tipo.getGeograficaId());
        try {
            borrador.setGeograficaNombre(geograficaService.findByGeograficaId(tipo.getGeograficaId())
                    .map(geografica -> geografica.getNombre())
                    .orElse(null));
        } catch (RuntimeException e) {
            log.debug("Borrador {}: sin nombre de sede {}", borrador.getBorradorId(), tipo.getGeograficaId());
        }
    }

    /**
     * Índice auxiliar para no recorrer la lista completa por cada fila de plantilla.
     */
    private static final class CuotasIndex {

        private final Set<String> claves;

        private CuotasIndex(List<BorradorCuota> cuotas) {
            this.claves = cuotas.stream().map(BorradorCuota::key).collect(java.util.stream.Collectors.toSet());
        }

        private boolean contiene(Integer productoId, Integer alternativaId, Integer cuotaId) {
            return claves.contains(productoId + "." + alternativaId + "." + cuotaId);
        }
    }
}
