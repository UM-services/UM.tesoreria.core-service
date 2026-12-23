package um.tesoreria.core.hexagonal.pagos.pago.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.pagos.pago.domain.model.ItemAsiento;
import um.tesoreria.core.hexagonal.pagos.pago.domain.model.Pago;
import um.tesoreria.core.hexagonal.pagos.pago.domain.model.PagoMercadoPago;
import um.tesoreria.core.hexagonal.pagos.pago.domain.ports.in.PagoConsultaUseCase;
import um.tesoreria.core.hexagonal.pagos.pago.domain.ports.out.PagoGateway;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class PagoService implements PagoConsultaUseCase {

    private static final int TIPO_MERCADO_PAGO = 18;

    private final PagoGateway gateway;

    @Override
    public List<Pago> getPagos(Integer tipoPagoId, OffsetDateTime fecha) {
        List<PagoGateway.PagoData> pagos = tipoPagoId != TIPO_MERCADO_PAGO
                ? gateway.findPagosByTipoPagoAndFechaAcreditacion(tipoPagoId, fecha)
                : gateway.findPagosByTipoPagoAndFechaPago(tipoPagoId, fecha);

        List<Pago> pagosUnificados = new ArrayList<>(pagos.stream()
                .map(pago -> Pago.builder()
                        .facultadId(pago.facultadId())
                        .tipoChequeraId(pago.tipoChequeraId())
                        .chequeraSerieId(pago.chequeraSerieId())
                        .productoId(pago.productoId())
                        .alternativaId(pago.alternativaId())
                        .cuotaId(pago.cuotaId())
                        .orden(pago.orden())
                        .fecha(tipoPagoId != TIPO_MERCADO_PAGO ? pago.acreditacion() : pago.fecha())
                        .importePagado(pago.importe())
                        .reemplazo((byte) 0)
                        .chequeraPagoId(pago.chequeraPagoId())
                        .chequeraPagoReemplazoId(null)
                        .tipoPagoId(pago.tipoPagoId())
                        .build())
                .toList());

        List<PagoGateway.ReemplazoData> reemplazos = gateway
                .findReemplazosByTipoPagoAndFechaAcreditacion(tipoPagoId, fecha);
        pagosUnificados.addAll(reemplazos.stream()
                .map(reemplazo -> Pago.builder()
                        .facultadId(reemplazo.facultadId())
                        .tipoChequeraId(reemplazo.tipoChequeraId())
                        .chequeraSerieId(reemplazo.chequeraSerieId())
                        .productoId(reemplazo.productoId())
                        .alternativaId(reemplazo.alternativaId())
                        .cuotaId(reemplazo.cuotaId())
                        .orden(reemplazo.orden())
                        .fecha(reemplazo.acreditacion())
                        .importePagado(reemplazo.importe())
                        .reemplazo((byte) 1)
                        .chequeraPagoId(null)
                        .chequeraPagoReemplazoId(reemplazo.chequeraPagoReemplazoId())
                        .tipoPagoId(reemplazo.tipoPagoId())
                        .build())
                .toList());
        return pagosUnificados;
    }

    @Override
    public List<ItemAsiento> getItems(Integer tipoPagoId, OffsetDateTime fecha) {
        List<PagoGateway.AsientoData> asientos = gateway.findAsientosByTipoPagoAndFecha(tipoPagoId, fecha);
        return asientos.stream()
                .collect(Collectors.groupingBy(
                        asiento -> new AsientoKey(asiento.fecha(), asiento.cuenta(), asiento.debita()),
                        Collectors.reducing(BigDecimal.ZERO, PagoGateway.AsientoData::importe, BigDecimal::add)))
                .entrySet().stream()
                .map(entry -> ItemAsiento.builder()
                        .fecha(entry.getKey().fecha())
                        .numeroCuenta(entry.getKey().cuenta())
                        .debita(entry.getKey().debita())
                        .importe(entry.getValue())
                        .build())
                .sorted(Comparator.comparing(ItemAsiento::getFecha)
                        .thenComparing(ItemAsiento::getNumeroCuenta)
                        .thenComparing(ItemAsiento::getDebita))
                .toList();
    }

    @Override
    @Transactional
    public PagoMercadoPago registraPagoMP(Long mercadoPagoContextId) {
        log.debug("Processing PagoService.registraPagoMP");
        PagoGateway.MercadoPagoContextData context = gateway.findMercadoPagoContext(mercadoPagoContextId);
        if (context.idMercadoPago() == null || context.idMercadoPago().isBlank()) {
            throw new IllegalArgumentException("No se puede registrar un pago de Mercado Pago sin idMercadoPago (contexto "
                    + mercadoPagoContextId + ")");
        }

        PagoGateway.PagoData existente = gateway.findPagoByIdMercadoPago(context.idMercadoPago()).orElse(null);
        if (existente != null) {
            log.info("Pago MP {} ya registrado (chequeraPagoId={}): no-op",
                    context.idMercadoPago(), existente.chequeraPagoId());
            return toPagoMP(existente);
        }

        PagoGateway.ChequeraCuotaData cuota = gateway.findChequeraCuota(context.chequeraCuotaId());
        if (Byte.valueOf((byte) 1).equals(cuota.pagado())) {
            log.warn("La cuota {} ya estaba pagada y llega un pago de Mercado Pago distinto ({}): se registra un segundo pago (posible doble pago)",
                    cuota.chequeraCuotaId(), context.idMercadoPago());
        }

        Integer nextOrder = gateway.nextOrden(cuota.facultadId(), cuota.tipoChequeraId(),
                cuota.chequeraSerieId(), cuota.productoId(), cuota.alternativaId(), cuota.cuotaId());
        OffsetDateTime fechaAcreditacion = LocalDate.now().isAfter(LocalDate.of(2025, 9, 1).minusDays(1))
                ? context.fechaPago()
                : context.fechaAcreditacion();

        PagoGateway.PagoData creado = gateway.createPago(new PagoGateway.PagoCreateData(
                cuota.chequeraCuotaId(), cuota.facultadId(), cuota.tipoChequeraId(),
                cuota.chequeraSerieId(), cuota.productoId(), cuota.alternativaId(), cuota.cuotaId(),
                nextOrder, cuota.mes(), cuota.anho(), context.fechaPago().minusHours(3),
                fechaAcreditacion.minusHours(3), context.importePagado(), TIPO_MERCADO_PAGO,
                context.idMercadoPago(), "MercadoPago"));

        gateway.updateMercadoPagoContextChequeraPago(mercadoPagoContextId, creado.chequeraPagoId());
        gateway.marcarPago(cuota.facultadId(), cuota.tipoChequeraId(), cuota.chequeraSerieId(),
                cuota.productoId(), cuota.alternativaId(), cuota.cuotaId());
        return toPagoMP(creado);
    }

    private PagoMercadoPago toPagoMP(PagoGateway.PagoData p) {
        return PagoMercadoPago.builder()
                .chequeraPagoId(p.chequeraPagoId())
                .chequeraCuotaId(p.chequeraCuotaId())
                .facultadId(p.facultadId())
                .tipoChequeraId(p.tipoChequeraId())
                .chequeraSerieId(p.chequeraSerieId())
                .productoId(p.productoId())
                .alternativaId(p.alternativaId())
                .cuotaId(p.cuotaId())
                .orden(p.orden())
                .mes(p.mes())
                .anho(p.anho())
                .fecha(p.fecha())
                .acreditacion(p.acreditacion())
                .importe(p.importe())
                .path(p.path())
                .archivo(p.archivo())
                .observaciones(p.observaciones())
                .archivoBancoId(p.archivoBancoId())
                .archivoBancoIdAcreditacion(p.archivoBancoIdAcreditacion())
                .verificador(p.verificador())
                .tipoPagoId(p.tipoPagoId())
                .idMercadoPago(p.idMercadoPago())
                .build();
    }

    public void marcarPago(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                           Integer productoId, Integer alternativaId, Integer cuotaId) {
        gateway.marcarPago(facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId, cuotaId);
    }

    private record AsientoKey(OffsetDateTime fecha, BigDecimal cuenta, Byte debita) {
    }
}
