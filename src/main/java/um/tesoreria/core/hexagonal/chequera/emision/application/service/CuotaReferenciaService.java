package um.tesoreria.core.hexagonal.chequera.emision.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.arancelPorcentaje.application.service.ArancelPorcentajeService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service.ChequeraCuotaService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.ReferenciaCuota;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.ReferenciaCuotaDiseno;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.ReferenciaCuotaReal;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.SeleccionReferencia;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.TipoReferenciaCandidato;
import um.tesoreria.core.hexagonal.chequera.emision.domain.service.ReferenciaCuotaResolver;
import um.tesoreria.core.hexagonal.chequera.lectivoCuota.application.service.LectivoCuotaService;
import um.tesoreria.core.hexagonal.chequera.lectivoCuota.domain.model.LectivoCuota;
import um.tesoreria.core.hexagonal.lectivo.application.service.LectivoService;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraLectivoSede;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.TipoChequeraLectivoSedeUseCase;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Carga las cuotas reales y el diseño que necesita la P.A., y delega la selección en
 * {@link ReferenciaCuotaResolver}.
 *
 * <p>Esta clase vive en {@code emision} porque es el punto compartido entre la P.A. del borrador
 * y la P.A. automática: {@code politicaArancelaria} ya depende de {@code emision} para consultar
 * los borradores abiertos. No escribe nada.</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CuotaReferenciaService {

    private static final BigDecimal CIEN = BigDecimal.valueOf(100);

    private final ChequeraCuotaService chequeraCuotaService;
    private final ChequeraSerieService chequeraSerieService;
    private final LectivoCuotaService lectivoCuotaService;
    private final LectivoService lectivoService;
    private final ArancelPorcentajeService arancelPorcentajeService;
    // Vista legacy de tipos con diseño por facultad/lectivo/sede (sólo lectura).
    private final TipoChequeraLectivoSedeUseCase tipoChequeraLectivoSedeService;

    private final Map<String, Candidatos> candidatosCache = new ConcurrentHashMap<>();
    private final Map<String, BigDecimal> porcentajesCache = new ConcurrentHashMap<>();

    public ReferenciaCuota resolver(SeleccionReferencia seleccion, LocalDate hoy,
                                    Integer lectivoCorriente) {
        return resolver(seleccion, hoy, lectivoCorriente, null);
    }

    public ReferenciaCuota resolver(SeleccionReferencia seleccion, LocalDate hoy,
                                    Integer lectivoCorriente, Integer tipoChequeraReferenciaId) {
        if (seleccion == null || seleccion.facultadId() == null || seleccion.tipoChequeraId() == null
                || seleccion.alternativaId() == null || seleccion.productoId() == null
                || seleccion.cuotaId() == null) {
            return ReferenciaCuota.sinReferencia();
        }

        Integer lectivo = lectivoCorriente != null ? lectivoCorriente : resolverLectivo(hoy);
        Integer tipoDiseno = tipoChequeraReferenciaId != null
                ? tipoChequeraReferenciaId : seleccion.tipoChequeraId();
        String clave = clave(seleccion, lectivo, tipoDiseno);
        Candidatos candidatos = candidatosCache.computeIfAbsent(clave,
                ignored -> cargar(seleccion, lectivo, tipoDiseno));
        String origen = tipoChequeraReferenciaId != null
                ? ReferenciaCuotaResolver.ORIGEN_DISENO_MANUAL
                : ReferenciaCuotaResolver.ORIGEN_DISENO;

        return ReferenciaCuotaResolver.resolver(seleccion, candidatos.mismaSerie(),
                candidatos.diseno(), hoy, this::porcentaje, origen);
    }

    /**
     * Tipos de chequera de la misma facultad/sede/lectivo corriente que pueden usarse como
     * referencia manual. Los tipos sin diseño para el producto/alternativa se devuelven
     * deshabilitados.
     */
    public List<TipoReferenciaCandidato> candidatos(SeleccionReferencia seleccion,
                                                    Integer geograficaId, LocalDate hoy,
                                                    Integer lectivoCorriente) {
        if (seleccion == null || seleccion.facultadId() == null || seleccion.tipoChequeraId() == null
                || seleccion.alternativaId() == null || seleccion.productoId() == null
                || seleccion.cuotaId() == null) {
            return List.of();
        }
        Integer lectivo = lectivoCorriente != null ? lectivoCorriente : resolverLectivo(hoy);
        int geo = geograficaId == null ? 0 : geograficaId;
        return tipoChequeraLectivoSedeService
                .findAllByDisenho(seleccion.facultadId(), lectivo, geo)
                .stream()
                .filter(tipo -> !Objects.equals(tipo.getTipoChequeraId(), seleccion.tipoChequeraId()))
                .sorted(Comparator.comparing(TipoChequeraLectivoSede::getTipoChequeraId))
                .map(tipo -> candidato(seleccion, tipo, lectivo, hoy))
                .toList();
    }

    public void invalidar() {
        candidatosCache.clear();
        porcentajesCache.clear();
    }

    private Candidatos cargar(SeleccionReferencia seleccion, Integer lectivo, Integer tipoDiseno) {
        List<ReferenciaCuotaReal> mismaSerie = new ArrayList<>();
        if (seleccion.chequeraSerieId() != null) {
            ChequeraSerie serie = chequeraSerieService.findByUnique(seleccion.facultadId(),
                    seleccion.tipoChequeraId(), seleccion.chequeraSerieId());
            mismaSerie.addAll(reales(seleccion, serie));
        }

        List<ReferenciaCuotaDiseno> diseno = lectivoCuotaService
                .findAllByFacultadLectivoTipo(seleccion.facultadId(), lectivo, tipoDiseno)
                .stream()
                .filter(cuota -> Objects.equals(cuota.getAlternativaId(), seleccion.alternativaId()))
                .map(this::diseno)
                .toList();

        return new Candidatos(List.copyOf(mismaSerie), diseno);
    }

    private TipoReferenciaCandidato candidato(SeleccionReferencia seleccion,
                                              TipoChequeraLectivoSede tipo, Integer lectivo,
                                              LocalDate hoy) {
        List<ReferenciaCuotaDiseno> diseno = lectivoCuotaService
                .findAllByFacultadLectivoTipo(seleccion.facultadId(), lectivo,
                        tipo.getTipoChequeraId())
                .stream()
                .filter(cuota -> Objects.equals(cuota.getAlternativaId(), seleccion.alternativaId()))
                .map(this::diseno)
                .toList();
        ReferenciaCuota referencia = ReferenciaCuotaResolver.resolver(seleccion, List.of(), diseno,
                hoy, this::porcentaje, ReferenciaCuotaResolver.ORIGEN_DISENO_MANUAL);
        BigDecimal valor = referencia.presente() ? referencia.valor() : BigDecimal.ZERO;
        return new TipoReferenciaCandidato(tipo.getTipoChequeraId(), tipo.getNombre(),
                tipo.getSede(), seleccion.alternativaId(), valor, referencia.presente());
    }

    private List<ReferenciaCuotaReal> reales(SeleccionReferencia seleccion, ChequeraSerie serie) {
        if (serie == null || serie.getChequeraSerieId() == null) {
            return List.of();
        }
        return chequeraCuotaService
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaId(
                        seleccion.facultadId(), seleccion.tipoChequeraId(),
                        serie.getChequeraSerieId(), seleccion.alternativaId())
                .stream()
                .filter(Objects::nonNull)
                .map(cuota -> real(cuota, serie))
                .toList();
    }

    private ReferenciaCuotaReal real(ChequeraCuota cuota, ChequeraSerie serie) {
        Integer arancelTipoId = cuota.getArancelTipoId() != null
                ? cuota.getArancelTipoId() : serie.getArancelTipoId();
        return new ReferenciaCuotaReal(
                cuota.getChequeraCuotaId(),
                cuota.getFacultadId(),
                cuota.getTipoChequeraId(),
                cuota.getChequeraSerieId(),
                cuota.getProductoId(),
                cuota.getAlternativaId(),
                cuota.getCuotaId(),
                cuota.getVencimiento1(),
                cuota.getVencimiento2(),
                cuota.getImporte1Original(),
                cuota.getImporte1(),
                arancelTipoId,
                serie.getBecaPorcentaje());
    }

    private ReferenciaCuotaDiseno diseno(LectivoCuota cuota) {
        return new ReferenciaCuotaDiseno(
                cuota.getFacultadId(),
                cuota.getLectivoId(),
                cuota.getTipoChequeraId(),
                cuota.getProductoId(),
                cuota.getAlternativaId(),
                cuota.getCuotaId(),
                cuota.getVencimiento1(),
                cuota.getVencimiento2(),
                cuota.getImporte1());
    }

    private BigDecimal porcentaje(Integer arancelTipoId, Integer productoId) {
        if (arancelTipoId == null || productoId == null) {
            return CIEN;
        }
        String clave = arancelTipoId + "-" + productoId;
        return porcentajesCache.computeIfAbsent(clave, ignored -> consultarPorcentaje(arancelTipoId,
                productoId));
    }

    private BigDecimal consultarPorcentaje(Integer arancelTipoId, Integer productoId) {
        try {
            BigDecimal porcentaje = arancelPorcentajeService.findByUnique(arancelTipoId, productoId)
                    .getPorcentaje();
            return porcentaje == null ? CIEN : porcentaje;
        } catch (RuntimeException e) {
            log.warn("P.A. - sin arancel_porcentaje para {}.{}; se usa 100", arancelTipoId, productoId);
            return CIEN;
        }
    }

    private Integer resolverLectivo(LocalDate hoy) {
        return lectivoService.findByFecha(hoy.atStartOfDay().atOffset(ZoneOffset.UTC)).getLectivoId();
    }

    private String clave(SeleccionReferencia seleccion, Integer lectivo, Integer tipoDiseno) {
        return seleccion.facultadId() + "|" + seleccion.tipoChequeraId() + "|"
                + seleccion.alternativaId() + "|" + seleccion.chequeraSerieId() + "|" + lectivo
                + "|" + tipoDiseno;
    }

    private record Candidatos(List<ReferenciaCuotaReal> mismaSerie,
                              List<ReferenciaCuotaDiseno> diseno) {
    }
}
