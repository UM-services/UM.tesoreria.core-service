package um.tesoreria.core.hexagonal.chequera.emision.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.arancelPorcentaje.application.service.ArancelPorcentajeService;
import um.tesoreria.core.hexagonal.chequera.emision.application.exception.EmisionException;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.BorradorChequera;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.BorradorCuota;
import um.tesoreria.core.hexagonal.chequera.emision.domain.service.ReglasEmision;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Cálculo de "Aplicar P.A." sobre un borrador.
 *
 * <p>Replica la regla del legacy, pero trabajando sobre el borrador:</p>
 * <ol>
 *   <li>sanea la cuota seleccionada desde su diseño
 *       ({@code original × (1 − beca) × arancel% / 100});</li>
 *   <li>busca una cuota de referencia del mismo período
 *       (primero del mismo producto, después cualquier producto de la alternativa);</li>
 *   <li>para Matrícula (producto 2) contra Arancel (producto 3) usa el
 *       {@code importe1Original} del Arancel × 50 % (valor al 100 %);</li>
 *   <li>deja {@code importe3 = max(importe3 saneado, valor de referencia)}.</li>
 * </ol>
 *
 * <p>No mueve vencimientos: eso lo hace {@code BorradorEmisionService}.</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PoliticaArancelariaBorradorService {

    private static final BigDecimal CIEN = BigDecimal.valueOf(100);
    private static final BigDecimal MITAD = new BigDecimal("0.5");
    private static final int PRODUCTO_MATRICULA_ID = ReglasEmision.PRODUCTO_SIN_BECA_ID;
    private static final int PRODUCTO_ARANCEL_ID = 3;

    private static final String REGLA_MISMO_PRODUCTO = "MISMO_PRODUCTO";
    private static final String REGLA_ARANCEL_50 = "ARANCEL_50";
    private static final String REGLA_LEGACY = "LEGACY";
    private static final String REGLA_SIN_REFERENCIA = "SIN_REFERENCIA";

    private final ArancelPorcentajeService arancelPorcentajeService;

    public ResultadoPoliticaArancelaria calcular(BorradorChequera borrador, BorradorCuota cuota) {
        BigDecimal beca = nz(borrador.getBecaPorcentaje());
        OffsetDateTime ahora = OffsetDateTime.now();

        sanear(cuota, beca);

        Optional<BorradorCuota> referencia = resolverReferencia(borrador, cuota, ahora);
        BigDecimal valorReferencia = BigDecimal.ZERO;
        String regla = REGLA_SIN_REFERENCIA;

        if (referencia.isPresent()) {
            BorradorCuota ref = referencia.get();
            valorReferencia = valorReferencia(cuota, ref, beca);
            regla = regla(cuota, ref);
            // El legacy sanea también la referencia antes de usarla. En el borrador se
            // actualiza sólo si no está protegida ni fue editada a mano; si es manual, se
            // usa su valor saneado para el cálculo pero no se pisan sus importes.
            if (!ref.protegida() && !BorradorCuota.esVerdadero(ref.getManual())) {
                sanear(ref, beca);
            }
            log.debug("Politica - cuota {} referencia {} valor={} regla={}",
                    cuota.key(), ref.key(), valorReferencia, regla);
        } else {
            log.debug("Politica - cuota {} sin cuota de referencia", cuota.key());
        }

        BigDecimal importe3 = ReglasEmision.redondear2(nz(cuota.getImporte3Borrador()).max(valorReferencia));
        cuota.setImporte3Borrador(importe3);
        validarImportes(cuota);

        return new ResultadoPoliticaArancelaria(importe3, referencia.orElse(null), valorReferencia, regla);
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

    private boolean sanearImporte(BorradorCuota cuota, int vencimiento, BigDecimal beca, BigDecimal porcentaje) {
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

    private Optional<BorradorCuota> resolverReferencia(BorradorChequera borrador, BorradorCuota seleccionada,
                                                        OffsetDateTime ahora) {
        if (borrador.getCuotas() == null || borrador.getCuotas().isEmpty()) {
            return Optional.empty();
        }

        List<BorradorCuota> candidatas = borrador.getCuotas().stream()
                .filter(Objects::nonNull)
                .filter(cuota -> cuota.getProductoId() != null)
                .filter(cuota -> !Objects.equals(cuota.key(), seleccionada.key()))
                .filter(cuota -> Objects.equals(cuota.getAlternativaId(), seleccionada.getAlternativaId()))
                .sorted(Comparator
                        .comparing(BorradorCuota::getVencimiento1,
                                Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(BorradorCuota::getProductoId,
                                Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(BorradorCuota::getCuotaId,
                                Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();

        return candidatas.stream()
                .filter(cuota -> Objects.equals(cuota.getProductoId(), seleccionada.getProductoId()))
                .filter(cuota -> esActual(cuota, ahora))
                .findFirst()
                .or(() -> candidatas.stream().filter(cuota -> esActual(cuota, ahora)).findFirst());
    }

    private boolean esActual(BorradorCuota cuota, OffsetDateTime ahora) {
        return (cuota.getVencimiento1() != null && ahora.isBefore(cuota.getVencimiento1()))
                || (cuota.getVencimiento2() != null && ahora.isBefore(cuota.getVencimiento2()));
    }

    private BigDecimal valorReferencia(BorradorCuota seleccionada, BorradorCuota referencia, BigDecimal beca) {
        if (Objects.equals(seleccionada.getProductoId(), referencia.getProductoId())) {
            return importe1Saneado(referencia, beca);
        }
        if (esMatricula(seleccionada) && esArancel(referencia)) {
            BigDecimal base = nz(referencia.getImporte1Original());
            if (base.signum() <= 0) {
                log.warn("Politica - referencia {} sin importe1Original para la regla Matrícula/Arancel",
                        referencia.key());
                return importe1Saneado(referencia, beca);
            }
            BigDecimal becaMatricula = ReglasEmision.becaAplicable(beca, seleccionada.getProductoId());
            return ReglasEmision.aplicarBecaYArancel(base.multiply(MITAD), becaMatricula,
                    porcentaje(seleccionada));
        }
        return importe1Saneado(referencia, beca);
    }

    private BigDecimal importe1Saneado(BorradorCuota referencia, BigDecimal beca) {
        if (referencia.getImporte1Original() == null || referencia.getImporte1Original().signum() <= 0) {
            return nz(referencia.getImporte1Borrador());
        }
        BigDecimal becaAplicable = ReglasEmision.becaAplicable(beca, referencia.getProductoId());
        return ReglasEmision.aplicarBecaYArancel(referencia.getImporte1Original(), becaAplicable,
                porcentaje(referencia));
    }

    private String regla(BorradorCuota seleccionada, BorradorCuota referencia) {
        if (Objects.equals(seleccionada.getProductoId(), referencia.getProductoId())) {
            return REGLA_MISMO_PRODUCTO;
        }
        if (esMatricula(seleccionada) && esArancel(referencia)) {
            return REGLA_ARANCEL_50;
        }
        return REGLA_LEGACY;
    }

    private boolean esMatricula(BorradorCuota cuota) {
        return Objects.equals(cuota.getProductoId(), PRODUCTO_MATRICULA_ID);
    }

    private boolean esArancel(BorradorCuota cuota) {
        return Objects.equals(cuota.getProductoId(), PRODUCTO_ARANCEL_ID);
    }

    private BigDecimal porcentaje(BorradorCuota cuota) {
        Integer arancelTipoId = cuota.getArancelTipoId();
        if (arancelTipoId == null || cuota.getProductoId() == null) {
            return CIEN;
        }
        try {
            BigDecimal porcentaje = arancelPorcentajeService.findByUnique(arancelTipoId, cuota.getProductoId())
                    .getPorcentaje();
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
            BorradorCuota referencia,
            BigDecimal valorReferencia,
            String regla) {
    }
}
