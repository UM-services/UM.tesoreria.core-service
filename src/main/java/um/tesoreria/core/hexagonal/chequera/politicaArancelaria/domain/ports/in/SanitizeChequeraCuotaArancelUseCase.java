package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaCuota;

import java.math.BigDecimal;

public interface SanitizeChequeraCuotaArancelUseCase {

    /**
     * Sanea los importes de una cuota aplicando la beca y el porcentaje de arancel correspondientes
     * ({@code importeN = importe{N}Original * (1 - beca) * porcentaje / 100}), modificando la cuota en
     * memoria y emitiendo además el diagnóstico de consistencia contra {@code lectivo_cuota}.
     *
     * @param chequeraCuota      cuota a sanear (se modifica en memoria)
     * @param serieArancelTipoId arancel tipo de la serie (fallback si la cuota no lo trae)
     * @param lectivoId          lectivo de la serie (para el cross-check con lectivo_cuota)
     * @param becaPorcentaje     beca de la serie como fracción ({@code 0.50} = 50 %); {@code null}/0 = sin beca.
     *                           El producto 2 (matrícula) nunca lleva beca.
     * @return {@code true} si algún importe fue corregido (el cálculo no correspondía); {@code false} si ya estaba bien
     */
    boolean sanitize(PoliticaArancelariaCuota chequeraCuota, Integer serieArancelTipoId, Integer lectivoId,
                     BigDecimal becaPorcentaje);

}
