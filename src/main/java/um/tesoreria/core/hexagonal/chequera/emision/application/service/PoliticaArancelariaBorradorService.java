package um.tesoreria.core.hexagonal.chequera.emision.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.arancelPorcentaje.application.service.ArancelPorcentajeService;
import um.tesoreria.core.hexagonal.chequera.emision.application.exception.EmisionException;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.BorradorChequera;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.BorradorCuota;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.PoliticaPreview;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.ReferenciaCuota;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.SeleccionReferencia;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.TipoReferenciaCandidato;
import um.tesoreria.core.hexagonal.chequera.emision.domain.service.ReglasEmision;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Cálculo de "Aplicar P.A." sobre un borrador.
 *
 * <p>La cuota de referencia ya no sale de las cuotas del borrador: la resuelve
 * {@link CuotaReferenciaService} sobre cuotas reales del mismo alumno y, como fallback, sobre el
 * diseño del lectivo corriente. Acá sólo se sanea la cuota seleccionada, se aplica el piso de la
 * referencia y se valida el orden de importes.</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PoliticaArancelariaBorradorService {

    private static final BigDecimal CIEN = BigDecimal.valueOf(100);

    private final ArancelPorcentajeService arancelPorcentajeService;
    private final CuotaReferenciaService cuotaReferenciaService;

    public ResultadoPoliticaArancelaria calcular(BorradorChequera borrador, BorradorCuota cuota) {
        return calcular(borrador, cuota, null);
    }

    public ResultadoPoliticaArancelaria calcular(BorradorChequera borrador, BorradorCuota cuota,
                                                  Integer tipoChequeraReferenciaId) {
        BigDecimal beca = nz(borrador.getBecaPorcentaje());
        OffsetDateTime ahora = OffsetDateTime.now();

        sanear(cuota, beca);

        ReferenciaCuota referencia = cuotaReferenciaService.resolver(seleccion(borrador, cuota),
                ahora.toLocalDate(), null, tipoChequeraReferenciaId);
        BigDecimal valorReferencia = referencia.valor();

        BigDecimal importe3 = ReglasEmision.redondear2(
                nz(cuota.getImporte3Borrador()).max(valorReferencia));
        cuota.setImporte3Borrador(importe3);
        validarImportes(cuota);

        log.debug("Politica - borrador {} cuota {} referencia={} valor={} regla={}",
                borrador.getBorradorId(), cuota.key(),
                referencia.presente() ? referencia.key() : "sin referencia",
                valorReferencia, referencia.regla());

        return new ResultadoPoliticaArancelaria(importe3, referencia, valorReferencia,
                referencia.regla());
    }

    /**
     * Previsualización read-only: no modifica el borrador. Si no hay referencia, devuelve los
     * tipos candidatos de la misma facultad/sede para que el usuario elija uno.
     */
    public PoliticaPreview preview(BorradorChequera borrador, BorradorCuota cuota,
                                   boolean puedeElegirReferencia, Integer lectivoCorriente,
                                   LocalDate hoy) {
        SeleccionReferencia seleccion = seleccion(borrador, cuota);
        ReferenciaCuota referencia = cuotaReferenciaService.resolver(seleccion, hoy,
                lectivoCorriente);
        boolean requiereSeleccion = !referencia.presente();
        List<TipoReferenciaCandidato> tipos = requiereSeleccion && puedeElegirReferencia
                ? cuotaReferenciaService.candidatos(seleccion, borrador.getGeograficaId(), hoy,
                        lectivoCorriente)
                : List.of();
        return new PoliticaPreview(requiereSeleccion, puedeElegirReferencia, referencia, tipos);
    }

    private SeleccionReferencia seleccion(BorradorChequera borrador, BorradorCuota cuota) {
        Integer alternativaId = cuota.getAlternativaId() != null
                ? cuota.getAlternativaId() : borrador.getAlternativaId();
        return new SeleccionReferencia(
                borrador.getPersonaId(),
                borrador.getDocumentoId(),
                borrador.getFacultadId(),
                borrador.getTipoChequeraId(),
                alternativaId,
                borrador.getChequeraSerieId(),
                cuota.getProductoId(),
                cuota.getCuotaId(),
                cuota.getArancelTipoId(),
                borrador.getArancelTipoId(),
                nz(borrador.getBecaPorcentaje()));
    }

    private boolean sanear(BorradorCuota cuota, BigDecimal beca) {
        BigDecimal porcentaje = porcentaje(cuota);
        BigDecimal becaAplicable = ReglasEmision.becaAplicable(beca, cuota.getProductoId());

        boolean cambiado = sanearImporte(cuota, 1, becaAplicable, porcentaje)
                | sanearImporte(cuota, 2, becaAplicable, porcentaje)
                | sanearImporte(cuota, 3, becaAplicable, porcentaje);

        if (cambiado) {
            cuota.setModificado((byte) 1);
            log.warn("Politica - cuota {} saneada desde el diseño: beca={} porcentaje={}",
                    cuota.key(), becaAplicable, porcentaje);
        }
        return cambiado;
    }

    private boolean sanearImporte(BorradorCuota cuota, int vencimiento, BigDecimal beca,
                                  BigDecimal porcentaje) {
        BigDecimal original = switch (vencimiento) {
            case 1 -> cuota.getImporte1Original();
            case 2 -> cuota.getImporte2Original();
            default -> cuota.getImporte3Original();
        };
        if (original == null || original.signum() <= 0) {
            return false;
        }
        BigDecimal esperado = ReglasEmision.aplicarBecaYArancel(original, beca, porcentaje);
        BigDecimal actual = switch (vencimiento) {
            case 1 -> cuota.getImporte1Borrador();
            case 2 -> cuota.getImporte2Borrador();
            default -> cuota.getImporte3Borrador();
        };
        if (actual != null && actual.compareTo(esperado) == 0) {
            return false;
        }
        switch (vencimiento) {
            case 1 -> cuota.setImporte1Borrador(esperado);
            case 2 -> cuota.setImporte2Borrador(esperado);
            default -> cuota.setImporte3Borrador(esperado);
        }
        return true;
    }

    private BigDecimal porcentaje(BorradorCuota cuota) {
        Integer arancelTipoId = cuota.getArancelTipoId();
        if (arancelTipoId == null || cuota.getProductoId() == null) {
            return CIEN;
        }
        try {
            BigDecimal porcentaje = arancelPorcentajeService.findByUnique(arancelTipoId,
                    cuota.getProductoId()).getPorcentaje();
            return porcentaje == null ? CIEN : porcentaje;
        } catch (RuntimeException e) {
            log.warn("Politica - sin arancel_porcentaje para {}.{}; se usa 100",
                    arancelTipoId, cuota.getProductoId());
            return CIEN;
        }
    }

    private void validarImportes(BorradorCuota cuota) {
        BigDecimal importe1 = nz(cuota.getImporte1Borrador());
        BigDecimal importe2 = nz(cuota.getImporte2Borrador());
        BigDecimal importe3 = nz(cuota.getImporte3Borrador());
        if (importe1.compareTo(importe2) > 0 || importe2.compareTo(importe3) > 0) {
            throw new EmisionException(ReglasEmision.CUOTA_INCONSISTENTE,
                    "La cuota " + cuota.key() + " queda inconsistente después del saneamiento: "
                            + importe1 + " / " + importe2 + " / " + importe3);
        }
    }

    private static BigDecimal nz(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }

    public record ResultadoPoliticaArancelaria(
            BigDecimal importe3,
            ReferenciaCuota referencia,
            BigDecimal valorReferencia,
            String regla) {
    }
}
