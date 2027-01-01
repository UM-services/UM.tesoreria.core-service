package um.tesoreria.core.hexagonal.chequera.baja.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.baja.application.exception.BajaException;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.DatosBaja;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.DebitoBaja;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.ResultadoAnulacionBaja;
import um.tesoreria.core.hexagonal.chequera.baja.domain.ports.out.AnulacionBajaGateway;
import um.tesoreria.core.hexagonal.chequera.baja.domain.ports.out.DebitoBajaRepository;
import um.tesoreria.core.hexagonal.chequera.baja.domain.ports.out.SeguroBajaRepository;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Anulación completa de una baja: borra la fila de {@code baja}, desmarca las cuotas, limpia la
 * fecha de baja de los débitos, resetea el seguro y recalcula los totales, todo en una transacción.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AnularBajaService {

    private final BajaService bajaService;
    private final AnulacionBajaGateway anulacionBajaGateway;
    private final DebitoBajaRepository debitoBajaRepository;
    private final SeguroBajaRepository seguroBajaRepository;

    @Transactional
    public ResultadoAnulacionBaja anular(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        DatosBaja baja = bajaService.findDatosByUnique(facultadId, tipoChequeraId, chequeraSerieId)
                .orElseThrow(() -> new BajaException(facultadId, tipoChequeraId, chequeraSerieId));

        var cuotas = anulacionBajaGateway.findCuotas(facultadId, tipoChequeraId, chequeraSerieId);
        Set<ClaveProducto> productos = new LinkedHashSet<>();
        int debitosActualizados = 0;
        for (var cuota : cuotas) {
            anulacionBajaGateway.marcarCuotaActiva(cuota.chequeraCuotaId());
            productos.add(new ClaveProducto(cuota.productoId(), cuota.alternativaId()));
            for (DebitoBaja debito : debitoBajaRepository.findAllAsociados(cuota.facultadId(),
                    cuota.tipoChequeraId(), cuota.chequeraSerieId(), cuota.productoId(),
                    cuota.alternativaId(), cuota.cuotaId())) {
                debitoBajaRepository.limpiarFechaBaja(debito.getDebitoId());
                debitosActualizados++;
            }
        }

        seguroBajaRepository.resetBaja(baja.documentoId(), baja.personaId(), baja.lectivoId());
        productos.forEach(clave -> anulacionBajaGateway.recalcularTotal(facultadId, tipoChequeraId, chequeraSerieId,
                clave.productoId(), clave.alternativaId()));
        bajaService.deleteByUnique(facultadId, tipoChequeraId, chequeraSerieId);

        return new ResultadoAnulacionBaja(cuotas.size(), debitosActualizados, true);
    }

    private record ClaveProducto(Integer productoId, Integer alternativaId) {
    }

}
