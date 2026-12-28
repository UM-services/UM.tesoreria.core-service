package um.tesoreria.core.hexagonal.chequera.emision.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.emision.application.exception.EmisionException;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.ActualizarBorradorData;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.BorradorChequera;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.BorradorCuota;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.CuotaEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.CrearBorradorData;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.EstadoBorrador;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.FiltroIncompletas;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.FuenteCompletado;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.IncompletasJobTarea;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.ResultadoIncompleta;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.SerieEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.SerieIncompletaEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.SolicitudEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.BorradorChequeraRepository;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionBajaGateway;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionCatalogoGateway;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionCuotaGateway;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionProcesoGateway;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionSerieGateway;
import um.tesoreria.core.hexagonal.chequera.emision.domain.service.ReglasEmision;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Orquestador de la reparación de chequeras incompletas ({@code frmIncompletas}).
 *
 * <p>No duplica el motor: la etapa de borradores usa {@link BorradorEmisionService} (que es el
 * puerto de {@code constructChequera} + {@code completeChequeraInGrid}) y la etapa de emisión usa
 * {@link EmisionChequeraService#emitir} con {@code nueva = false} (el puerto de
 * {@code makeChequera}) más {@code extendDebito}, tal como el legacy.</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CompletarChequerasIncompletasService {

    private final EmisionSerieGateway serieGateway;
    private final EmisionBajaGateway bajaGateway;
    private final EmisionCuotaGateway cuotaGateway;
    private final EmisionCatalogoGateway catalogoGateway;
    private final EmisionProcesoGateway procesoGateway;
    private final BorradorEmisionService borradorEmisionService;
    private final BorradorChequeraRepository borradorRepository;
    private final EmisionChequeraService emisionChequeraService;

    /**
     * Padrón del job: las series de la vista, menos las dadas de baja (la vista ya las excluye,
     * esto es defensa) y aplicando el filtro «sólo no enviadas».
     */
    @Transactional(readOnly = true)
    public List<IncompletasJobTarea> seleccionar(FiltroIncompletas filtro) {
        List<SerieIncompletaEmision> incompletas = serieGateway.incompletas(
                filtro.getLectivoId(), filtro.getFacultadId(), filtro.getGeograficaId(),
                filtro.getClaseChequeraId());

        Set<Long> pedidas = filtro.getChequeraIds() == null || filtro.getChequeraIds().isEmpty() ? null
                : Set.copyOf(filtro.getChequeraIds());

        List<SerieIncompletaEmision> candidatas = incompletas.stream()
                .filter(serie -> !filtro.isSoloNoEnviadas() || !esEnviada(serie))
                .filter(serie -> pedidas == null || pedidas.contains(serie.chequeraId()))
                .toList();
        if (candidatas.isEmpty()) {
            return List.of();
        }

        Set<Long> conBaja = chequeraIdsConBaja(candidatas.stream().map(SerieIncompletaEmision::chequeraId).toList());
        return candidatas.stream()
                .filter(serie -> !conBaja.contains(serie.chequeraId()))
                .map(this::tareaDe)
                .toList();
    }

    /**
     * Etapa A para una serie: deja un borrador abierto con las cuotas completas, preservando la
     * beca y el hpum de la serie. Nunca escribe en {@code chequera_*}.
     *
     * <p>La reparación no mira el estado de la persona: una chequera incompleta se completa siempre
     * que no esté de baja, totalmente paga o sin diseño de cuotas. La suspensión por deuda no es un
     * motivo para dejar cuotas sin generar.</p>
     */
    public ResultadoIncompleta prepararBorrador(IncompletasJobTarea tarea, String usuarioLogin) {
        SerieEmision serie;
        try {
            serie = serieGateway.serieByChequeraId(tarea.getChequeraId());
        } catch (RuntimeException e) {
            return ResultadoIncompleta.error("NO_ENCONTRADA", "No existe la chequera " + tarea.getChequeraId());
        }

        if (bajaGateway.findDatosByUnique(serie.getFacultadId(), serie.getTipoChequeraId(),
                serie.getChequeraSerieId()).isPresent()) {
            return ResultadoIncompleta.omitida("BAJA", "La chequera está dada de baja");
        }
        if (esPagada(serie)) {
            return ResultadoIncompleta.omitida("PAGADA", "La chequera está totalmente paga");
        }
        if (catalogoGateway.diseno(serie.getFacultadId(), serie.getLectivoId(),
                serie.getTipoChequeraId()).isEmpty()) {
            return ResultadoIncompleta.omitida("SIN_DISENO",
                    "No hay diseño de cuotas para la facultad/lectivo/tipo de chequera");
        }

        Optional<BorradorChequera> abierto = borradorRepository.findAbiertoBySerie(serie.getFacultadId(),
                serie.getTipoChequeraId(), serie.getChequeraSerieId());
        if (abierto.isPresent()) {
            BorradorChequera borrador = sincronizarBeca(abierto.get(), serie);
            BorradorChequera completo = borradorEmisionService.completarBorrador(borrador.getBorradorId(),
                    FuenteCompletado.PLANTILLA);
            return ResultadoIncompleta.borrador(completo.getBorradorId(), true);
        }

        BorradorChequera borrador = borradorEmisionService.crearBorrador(datosDe(serie), usuarioLogin);
        return ResultadoIncompleta.borrador(borrador.getBorradorId(), false);
    }

    /**
     * Etapa B: emite el borrador (chequera nueva o actualización de la existente) y extiende el
     * débito, replicando {@code makeChequera} + {@code extendDebito}.
     */
    public ResultadoIncompleta emitir(IncompletasJobTarea tarea, String usuarioLogin) {
        if (tarea.getBorradorId() == null) {
            return ResultadoIncompleta.error("SIN_BORRADOR", "La tarea no tiene borrador asociado");
        }
        BorradorChequera borrador;
        try {
            borrador = borradorEmisionService.cargar(tarea.getBorradorId());
        } catch (RuntimeException e) {
            return ResultadoIncompleta.error("BORRADOR_INEXISTENTE",
                    "No existe el borrador " + tarea.getBorradorId());
        }
        if (borrador.getEstado() != EstadoBorrador.ABIERTO) {
            return ResultadoIncompleta.omitida("BORRADOR_NO_ABIERTO",
                    "El borrador está " + borrador.getEstado() + " (retención o emisión previa)");
        }
        try {
            var resultado = emisionChequeraService.emitir(tarea.getBorradorId(), SolicitudEmision.builder()
                    .version(borrador.getVersion())
                    .forzarNueva(false)
                    .claveIdempotencia("incompletas:" + tarea.getBorradorId())
                    .usuarioLogin(usuarioLogin)
                    // El job de reparación usa la alternativa ya guardada en cada serie.
                    .alternativaConfirmada(true)
                    .build(), null);
            extenderDebito(tarea);
            return ResultadoIncompleta.emitida(tarea.getBorradorId(), resultado.getChequeraSerieId());
        } catch (EmisionException e) {
            return ResultadoIncompleta.error(e.getCodigo(), e.getMessage());
        } catch (RuntimeException e) {
            log.error("Incompletas: falló la emisión del borrador {}", tarea.getBorradorId(), e);
            return ResultadoIncompleta.error("ERROR_INTERNO", e.getMessage());
        }
    }

    private CrearBorradorData datosDe(SerieEmision serie) {
        return CrearBorradorData.builder()
                .personaId(serie.getPersonaId())
                .documentoId(serie.getDocumentoId())
                .facultadId(serie.getFacultadId())
                .lectivoId(serie.getLectivoId())
                .tipoChequeraId(serie.getTipoChequeraId())
                .arancelTipoId(serie.getArancelTipoId())
                .alternativaId(serie.getAlternativaId())
                .cursoId(serie.getCursoId())
                .chequeraSerieId(serie.getChequeraSerieId())
                .becaPorcentaje(serie.getBecaPorcentaje())
                .becaResolucion(serie.getBecaResolucion())
                .becaFecha(serie.getBecaFecha())
                .becaUserId(serie.getBecaUserId())
                .hpum(serie.getHpum())
                .fecha(serie.getFecha())
                .calculaBeca(false)
                .fuente(FuenteCompletado.PLANTILLA)
                .incluyeBarras(false)
                .copiaFacultad(false)
                .build();
    }

    /**
     * Un borrador abierto creado a mano puede tener la beca vieja: la reparación la sincroniza con
     * la serie antes de recalcular las cuotas.
     */
    private BorradorChequera sincronizarBeca(BorradorChequera borrador, SerieEmision serie) {
        boolean cambia = !Objects.equals(borrador.getBecaPorcentaje(), serie.getBecaPorcentaje())
                || !Objects.equals(borrador.getBecaResolucion(), serie.getBecaResolucion())
                || !Objects.equals(borrador.getBecaFecha(), serie.getBecaFecha())
                || !Objects.equals(borrador.getBecaUserId(), serie.getBecaUserId())
                || !Objects.equals(borrador.getHpum(), serie.getHpum());
        if (!cambia) {
            return borrador;
        }
        return borradorEmisionService.actualizarBorrador(borrador.getBorradorId(), ActualizarBorradorData.builder()
                .version(borrador.getVersion())
                .becaPorcentaje(serie.getBecaPorcentaje())
                .becaResolucion(serie.getBecaResolucion())
                .becaFecha(serie.getBecaFecha())
                .becaUserId(serie.getBecaUserId())
                .hpum(serie.getHpum())
                .build());
    }

    private void extenderDebito(IncompletasJobTarea tarea) {
        try {
            procesoGateway.extenderDebito(tarea.getFacultadId(), tarea.getTipoChequeraId(),
                    tarea.getChequeraSerieId());
        } catch (RuntimeException e) {
            // El legacy tampoco evaluaba el resultado de extendDebito.
            log.warn("Incompletas: no se pudo extender el débito de {}/{}/{}: {}",
                    tarea.getFacultadId(), tarea.getTipoChequeraId(), tarea.getChequeraSerieId(), e.getMessage());
        }
    }

    private boolean esPagada(SerieEmision serie) {
        List<CuotaEmision> cuotas = cuotaGateway.cuotasBySerieAlternativa(serie.getFacultadId(),
                serie.getTipoChequeraId(), serie.getChequeraSerieId(), serie.getAlternativaId());
        return !cuotas.isEmpty() && cuotas.stream().allMatch(cuota -> BorradorCuota.esVerdadero(cuota.getPagado()));
    }

    private Set<Long> chequeraIdsConBaja(List<Long> chequeraIds) {
        try {
            return bajaGateway.chequeraIdsConBaja(chequeraIds);
        } catch (RuntimeException e) {
            log.warn("Incompletas: no se pudieron leer las bajas del padrón: {}", e.getMessage());
            return Set.of();
        }
    }

    private IncompletasJobTarea tareaDe(SerieIncompletaEmision serie) {
        String nombre = serie.personaApellido() == null && serie.personaNombre() == null ? null
                : ((serie.personaApellido() == null ? "" : serie.personaApellido()) + ", "
                        + (serie.personaNombre() == null ? "" : serie.personaNombre())).trim();
        return IncompletasJobTarea.builder()
                .chequeraId(serie.chequeraId())
                .personaId(serie.personaId())
                .documentoId(serie.documentoId())
                .facultadId(serie.facultadId())
                .tipoChequeraId(serie.tipoChequeraId())
                .chequeraSerieId(serie.chequeraSerieId())
                .personaNombre(recortar(nombre, 120))
                .build();
    }

    private static boolean esEnviada(SerieIncompletaEmision serie) {
        return serie.enviado() != null && serie.enviado() == 1;
    }

    private static String recortar(String texto, int largo) {
        return texto == null || texto.length() <= largo ? texto : texto.substring(0, largo);
    }
}
