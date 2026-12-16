package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.application.exception.FacturacionElectronicaAutomaticaException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.application.exception.FacturadorAfipException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.application.exception.TrabajoFacturacionNotFoundException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.ComprobanteFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.DatosFiscalesFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.EstadoIntentoFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.EstadoTrabajoFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.FacturaElectronicaRegistro;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.IntentoFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.PaginaTrabajosFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.PagoFacturable;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.PreparacionFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.RespuestaConsultaFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.RespuestaFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.ResultadoProcesamiento;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.ResumenFacturacionAutomatica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.TrabajoFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.ports.out.FacturadorAfipPort;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.ports.out.PagoFacturableRepository;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.ports.out.SerializadorFacturacionPort;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.ports.out.TrabajoFacturacionRepository;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/** Procesa la cola de facturación electrónica trabajo por trabajo, con reintentos y reconciliación. */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmisionFacturacionService {

    private static final DateTimeFormatter FORMATO_VENCIMIENTO_CAE = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final TrabajoFacturacionRepository trabajos;
    private final PagoFacturableRepository pagos;
    private final FacturadorAfipPort facturador;
    private final PreparadorFacturacion preparador;
    private final FacturacionElectronicaAutomaticaProperties properties;
    private final SerializadorFacturacionPort serializador;
    private final Clock clock;

    private final AtomicInteger fallosConsecutivos = new AtomicInteger(0);
    private final AtomicReference<OffsetDateTime> pausaHasta = new AtomicReference<>();

    public ResultadoProcesamiento procesarAhora(Integer limite) {
        int lote = limite == null || limite <= 0 ? properties.getLoteManual() : limite;
        return procesarLote(lote);
    }

    public ResultadoProcesamiento procesarLote(int limite) {
        ResultadoProcesamiento resultado = ResultadoProcesamiento.builder().build();
        if (circuitoAbierto()) {
            resultado.setCircuitOpen(true);
            return resultado;
        }
        int max = Math.max(1, limite);
        for (int i = 0; i < max; i++) {
            if (circuitoAbierto()) {
                resultado.setCircuitOpen(true);
                break;
            }
            OffsetDateTime ahora = ahoraUtc();
            Optional<TrabajoFacturacion> reclamado = trabajos.reclamarSiguiente(ahora,
                    ahora.plusMinutes(properties.getStaleMinutes()));
            if (reclamado.isEmpty()) {
                break;
            }
            TrabajoFacturacion trabajo = reclamado.get();
            ResultadoTrabajo parcial;
            try {
                parcial = procesarTrabajo(trabajo);
            } catch (RuntimeException e) {
                log.error("Facturación automática: error inesperado en trabajo {} (pago {})",
                        trabajo.getTrabajoId(), trabajo.getChequeraPagoId(), e);
                marcarRevisionSegura(trabajo, "ERROR_INTERNO", mensaje(e));
                parcial = ResultadoTrabajo.REVISION;
            }
            sumar(resultado, parcial);
            esperarTurno();
        }
        return resultado;
    }

    public TrabajoFacturacion reintentar(Long trabajoId, Long userId) {
        TrabajoFacturacion trabajo = buscar(trabajoId);
        if (trabajo.getEstado() == EstadoTrabajoFacturacion.EN_PROCESO) {
            throw new FacturacionElectronicaAutomaticaException("El trabajo está en proceso");
        }
        if (trabajo.getEstado() == EstadoTrabajoFacturacion.EMITIDA) {
            throw new FacturacionElectronicaAutomaticaException("El pago ya está facturado");
        }
        OffsetDateTime ahora = ahoraUtc();
        trabajo.setEstado(EstadoTrabajoFacturacion.PENDIENTE);
        trabajo.setIntentos(0);
        trabajo.setProximoIntento(ahora);
        trabajo.setLeaseHasta(null);
        trabajo.setHeartbeat(null);
        trabajo.setUltimoErrorCodigo(null);
        trabajo.setUltimoErrorMensaje(null);
        log.info("Facturación automática: trabajo {} reintentado manualmente por usuario {}", trabajoId, userId);
        return trabajos.save(trabajo);
    }

    public TrabajoFacturacion reconciliar(Long trabajoId, Long userId) {
        TrabajoFacturacion trabajo = buscar(trabajoId);
        if (trabajo.getEstado() != EstadoTrabajoFacturacion.REQUIERE_REVISION) {
            throw new FacturacionElectronicaAutomaticaException("Sólo se puede reconciliar un trabajo en revisión");
        }
        IntentoFacturacion intento = trabajos.findUltimoIntento(trabajoId)
                .orElseThrow(() -> new FacturacionElectronicaAutomaticaException("El trabajo no tiene intentos"));
        if (intento.getNumeroEsperado() == null) {
            throw new FacturacionElectronicaAutomaticaException("El intento no tiene número esperado para reconciliar");
        }
        ComprobanteFacturacion comprobante = pagos.findComprobante(properties.getComprobanteId())
                .orElseThrow(() -> new FacturacionElectronicaAutomaticaException("No se encontró el comprobante AFIP"));
        RespuestaConsultaFacturacion consulta;
        try {
            consulta = facturador.consultar(comprobante.getComprobanteAfipId(), comprobante.getPuntoVenta(),
                    intento.getNumeroEsperado());
        } catch (FacturadorAfipException e) {
            throw new FacturacionElectronicaAutomaticaException(
                    "No se pudo consultar AFIP para reconciliar: " + mensaje(e), e);
        }
        OffsetDateTime ahora = ahoraUtc();
        if (!consulta.isEncontrado()) {
            return actualizarRevision(trabajo, "RECONCILIACION_NO_ENCONTRADO",
                    consulta.getMensaje() == null || consulta.getMensaje().isBlank()
                            ? "AFIP no encontró el comprobante esperado " + intento.getNumeroEsperado()
                            : consulta.getMensaje());
        }
        if (!coincide(intento, consulta)) {
            return actualizarRevision(trabajo, "RECONCILIACION_NO_COINCIDE",
                    "El comprobante " + intento.getNumeroEsperado() + " de AFIP no coincide con el intento");
        }
        if (consulta.getCae() == null || consulta.getCae().isBlank()) {
            return actualizarRevision(trabajo, "RECONCILIACION_INCOMPLETA",
                    "AFIP devolvió el comprobante sin CAE para el número " + intento.getNumeroEsperado());
        }
        Optional<Long> facturaExistente = pagos.findFacturaId(trabajo.getChequeraPagoId());
        if (facturaExistente.isPresent()) {
            intento.setEstado(EstadoIntentoFacturacion.RESPUESTA_RECIBIDA);
            intento.setRespuesta(serializador.serializar(consulta));
            intento.setNumeroComprobante(consulta.getNumeroComprobante() != null
                    ? consulta.getNumeroComprobante() : intento.getNumeroEsperado());
            intento.setCae(consulta.getCae());
            intento.setVencimientoCae(parseVencimiento(consulta.getVencimientoCae()));
            intento.setResultado(consulta.getResultado());
            intento.setFechaRespuesta(ahora);
            trabajos.saveIntento(intento);
            return marcarEmitida(trabajo, facturaExistente.get(), ahora);
        }
        PagoFacturable pago = pagos.findPago(trabajo.getChequeraPagoId())
                .orElseThrow(() -> new FacturacionElectronicaAutomaticaException("No se encontró el pago del trabajo"));
        DatosFiscalesFacturacion fiscal = pagos.findDatosFiscales(pago.getChequeraId()).orElse(null);
        LocalDate fechaNegocio = intento.getFechaSolicitud() == null
                ? LocalDate.now(clock)
                : LocalDate.ofInstant(intento.getFechaSolicitud().toInstant(), ZoneId.of(properties.getZona()));
        PreparacionFacturacion preparacion = preparador.preparar(pago, fiscal, comprobante, fechaNegocio);
        OffsetDateTime vencimiento = parseVencimiento(consulta.getVencimientoCae());
        Long numero = consulta.getNumeroComprobante() != null
                ? consulta.getNumeroComprobante() : intento.getNumeroEsperado();
        FacturaElectronicaRegistro registro = FacturaElectronicaRegistro.builder()
                .chequeraPagoId(trabajo.getChequeraPagoId())
                .comprobanteId(preparacion.getComprobanteId())
                .numeroComprobante(numero)
                .personaId(preparacion.getPersonaId())
                .tipoDocumento(preparacion.getTipoDocumento())
                .apellido(preparacion.getApellido())
                .nombre(preparacion.getNombre())
                .cuit(preparacion.getCuit())
                .condicionIva(preparacion.getCondicionIva())
                .importe(preparacion.getImporte())
                .cae(consulta.getCae())
                .fechaRecibo(preparacion.getFechaRecibo())
                .fechaVencimientoCae(vencimiento)
                .build();
        FacturaElectronicaRegistro guardada = pagos.guardarFactura(registro);
        intento.setEstado(EstadoIntentoFacturacion.RESPUESTA_RECIBIDA);
        intento.setRespuesta(serializador.serializar(consulta));
        intento.setNumeroComprobante(numero);
        intento.setCae(consulta.getCae());
        intento.setVencimientoCae(vencimiento);
        intento.setResultado(consulta.getResultado());
        intento.setErrorCodigo(null);
        intento.setErrorMensaje(null);
        intento.setFechaRespuesta(ahora);
        trabajos.saveIntento(intento);
        log.info("Facturación automática: trabajo {} reconciliado manualmente por usuario {}", trabajoId, userId);
        return marcarEmitida(trabajo, guardada.getFacturacionElectronicaId(), ahora);
    }

    public int recuperarVencidos() {
        OffsetDateTime ahora = ahoraUtc();
        OffsetDateTime limite = ahora.minusMinutes(properties.getStaleMinutes());
        List<TrabajoFacturacion> vencidos = trabajos.findEnProcesoConLeaseVencido(limite);
        int recuperados = 0;
        for (TrabajoFacturacion trabajo : vencidos) {
            Optional<IntentoFacturacion> ultimo = trabajos.findUltimoIntento(trabajo.getTrabajoId());
            boolean incierto = ultimo.isPresent() && (ultimo.get().getEstado() == EstadoIntentoFacturacion.ENVIADO
                    || ultimo.get().getEstado() == EstadoIntentoFacturacion.RESPUESTA_RECIBIDA
                    || ultimo.get().getEstado() == EstadoIntentoFacturacion.INDETERMINADO);
            if (incierto) {
                trabajo.setEstado(EstadoTrabajoFacturacion.REQUIERE_REVISION);
                trabajo.setUltimoErrorCodigo("LEASE_VENCIDO");
                trabajo.setUltimoErrorMensaje("El worker perdió el lease durante la emisión; requiere reconciliación");
                trabajo.setProximoIntento(null);
            } else {
                trabajo.setEstado(EstadoTrabajoFacturacion.PENDIENTE);
                trabajo.setProximoIntento(ahora);
            }
            trabajo.setLeaseHasta(null);
            trabajo.setHeartbeat(null);
            trabajos.save(trabajo);
            recuperados++;
        }
        if (recuperados > 0) {
            log.warn("Facturación automática: {} trabajo(s) vencido(s) recuperado(s)", recuperados);
        }
        return recuperados;
    }

    public ResumenFacturacionAutomatica resumen() {
        return ResumenFacturacionAutomatica.builder()
                .total(trabajos.count())
                .pendientes(trabajos.countByEstado(EstadoTrabajoFacturacion.PENDIENTE))
                .enProceso(trabajos.countByEstado(EstadoTrabajoFacturacion.EN_PROCESO))
                .emitidas(trabajos.countByEstado(EstadoTrabajoFacturacion.EMITIDA))
                .errorTransitorio(trabajos.countByEstado(EstadoTrabajoFacturacion.ERROR_TRANSITORIO))
                .rechazadas(trabajos.countByEstado(EstadoTrabajoFacturacion.RECHAZADA))
                .requiereRevision(trabajos.countByEstado(EstadoTrabajoFacturacion.REQUIERE_REVISION))
                .ultimoEmitido(trabajos.findUltimoEmitido().map(TrabajoFacturacion::getEmitido).orElse(null))
                .build();
    }

    public PaginaTrabajosFacturacion listar(EstadoTrabajoFacturacion estado, int page, int size) {
        int pagina = Math.max(0, page);
        int tamano = Math.min(100, Math.max(1, size));
        long total = estado == null ? trabajos.count() : trabajos.countByEstado(estado);
        List<TrabajoFacturacion> contenido = trabajos.findPagina(estado, pagina * tamano, tamano);
        int totalPaginas = total == 0 ? 0 : (int) Math.ceil((double) total / tamano);
        return PaginaTrabajosFacturacion.builder()
                .trabajos(contenido)
                .page(pagina)
                .size(tamano)
                .totalElements(total)
                .totalPages(totalPaginas)
                .build();
    }

    public TrabajoFacturacion buscar(Long trabajoId) {
        return trabajos.findByTrabajoId(trabajoId)
                .orElseThrow(() -> new TrabajoFacturacionNotFoundException("No se encontró el trabajo " + trabajoId));
    }

    private ResultadoTrabajo procesarTrabajo(TrabajoFacturacion trabajo) {
        Long pagoId = trabajo.getChequeraPagoId();
        Optional<Long> facturaExistente = pagos.findFacturaId(pagoId);
        if (facturaExistente.isPresent()) {
            marcarEmitida(trabajo, facturaExistente.get(), ahoraUtc());
            return ResultadoTrabajo.OMITIDA;
        }
        Optional<PagoFacturable> pagoOpt = pagos.findPago(pagoId);
        if (pagoOpt.isEmpty()) {
            return rechazar(trabajo, "PAGO_INEXISTENTE", "No se encontró el pago " + pagoId, null);
        }
        PagoFacturable pago = pagoOpt.get();
        Optional<ComprobanteFacturacion> comprobanteOpt = pagos.findComprobante(properties.getComprobanteId());
        if (comprobanteOpt.isEmpty() || comprobanteOpt.get().getFacturacionElectronica() == 0) {
            return rechazar(trabajo, "COMPROBANTE_NO_ELECTRONICO",
                    "No hay comprobante electrónico configurado", null);
        }
        ComprobanteFacturacion comprobante = comprobanteOpt.get();
        DatosFiscalesFacturacion fiscal = pagos.findDatosFiscales(pago.getChequeraId()).orElse(null);
        LocalDate fechaNegocio = LocalDate.now(clock);
        PreparacionFacturacion preparacion;
        try {
            preparacion = preparador.preparar(pago, fiscal, comprobante, fechaNegocio);
        } catch (RuntimeException e) {
            return rechazar(trabajo, "DATOS_INVALIDOS", mensaje(e), null);
        }

        OffsetDateTime ahora = ahoraUtc();
        Long numeroEsperado = pagos.findUltimoNumeroComprobante(comprobante.getComprobanteId())
                .map(numero -> numero + 1)
                .orElse(1L);
        int numeroIntento = (int) trabajos.countIntentosByTrabajoId(trabajo.getTrabajoId()) + 1;
        IntentoFacturacion intento = trabajos.saveIntento(IntentoFacturacion.builder()
                .trabajoId(trabajo.getTrabajoId())
                .chequeraPagoId(pagoId)
                .numeroIntento(numeroIntento)
                .estado(EstadoIntentoFacturacion.ENVIADO)
                .numeroEsperado(numeroEsperado)
                .importe(preparacion.getSolicitud().getTotal())
                .documento(preparacion.getSolicitud().getDocumento())
                .solicitud(serializador.serializar(preparacion.getSolicitud()))
                .fechaSolicitud(ahora)
                .build());

        RespuestaFacturacion respuesta;
        try {
            respuesta = facturador.emitir(preparacion.getSolicitud());
        } catch (FacturadorAfipException e) {
            return manejarErrorAfip(trabajo, intento, e);
        } catch (RuntimeException e) {
            return manejarErrorAfip(trabajo, intento, new FacturadorAfipException(
                    FacturadorAfipException.Tipo.INCIERTO, "ERROR_INESPERADO", mensaje(e), e));
        }

        intento.setRespuesta(serializador.serializar(respuesta));
        intento.setResultado(respuesta.getResultado());
        intento.setCae(respuesta.getCae());
        intento.setNumeroComprobante(respuesta.getNumeroComprobante());
        intento.setFechaRespuesta(ahoraUtc());
        if (!"A".equalsIgnoreCase(respuesta.getResultado())) {
            intento.setEstado(EstadoIntentoFacturacion.RESPUESTA_RECIBIDA);
            intento.setErrorCodigo("AFIP_RECHAZO");
            intento.setErrorMensaje("AFIP respondió resultado=" + respuesta.getResultado());
            trabajos.saveIntento(intento);
            return rechazar(trabajo, "AFIP_RECHAZO",
                    "AFIP rechazó el comprobante con resultado " + respuesta.getResultado(), null);
        }
        if (respuesta.getCae() == null || respuesta.getCae().isBlank() || respuesta.getNumeroComprobante() == null) {
            return manejarErrorAfip(trabajo, intento, new FacturadorAfipException(
                    FacturadorAfipException.Tipo.INCIERTO, "RESPUESTA_INCOMPLETA",
                    "AFIP autorizó pero no informó CAE y número de comprobante"));
        }

        OffsetDateTime vencimiento = parseVencimiento(respuesta.getVencimientoCae());
        intento.setVencimientoCae(vencimiento);
        FacturaElectronicaRegistro registro = FacturaElectronicaRegistro.builder()
                .chequeraPagoId(pagoId)
                .comprobanteId(preparacion.getComprobanteId())
                .numeroComprobante(respuesta.getNumeroComprobante())
                .personaId(preparacion.getPersonaId())
                .tipoDocumento(preparacion.getTipoDocumento())
                .apellido(preparacion.getApellido())
                .nombre(preparacion.getNombre())
                .cuit(preparacion.getCuit())
                .condicionIva(preparacion.getCondicionIva())
                .importe(preparacion.getImporte())
                .cae(respuesta.getCae())
                .fechaRecibo(preparacion.getFechaRecibo())
                .fechaVencimientoCae(vencimiento)
                .build();
        FacturaElectronicaRegistro guardada;
        try {
            guardada = pagos.guardarFactura(registro);
        } catch (RuntimeException e) {
            Optional<Long> existente = pagos.findFacturaId(pagoId);
            if (existente.isPresent()) {
                intento.setEstado(EstadoIntentoFacturacion.RESPUESTA_RECIBIDA);
                intento.setErrorCodigo(null);
                intento.setErrorMensaje(null);
                trabajos.saveIntento(intento);
                marcarEmitida(trabajo, existente.get(), ahoraUtc());
                return ResultadoTrabajo.EMITIDA;
            }
            intento.setEstado(EstadoIntentoFacturacion.RESPUESTA_RECIBIDA);
            intento.setErrorCodigo("PERSISTENCIA");
            intento.setErrorMensaje(recortar(mensaje(e)));
            trabajos.saveIntento(intento);
            actualizarRevision(trabajo, "PERSISTENCIA",
                    "AFIP autorizó el comprobante pero falló el guardado: " + mensaje(e));
            return ResultadoTrabajo.REVISION;
        }
        intento.setEstado(EstadoIntentoFacturacion.RESPUESTA_RECIBIDA);
        intento.setErrorCodigo(null);
        intento.setErrorMensaje(null);
        trabajos.saveIntento(intento);
        marcarEmitida(trabajo, guardada.getFacturacionElectronicaId(), ahoraUtc());
        reiniciarCircuito();
        return ResultadoTrabajo.EMITIDA;
    }

    private ResultadoTrabajo manejarErrorAfip(TrabajoFacturacion trabajo, IntentoFacturacion intento,
                                               FacturadorAfipException e) {
        OffsetDateTime ahora = ahoraUtc();
        String mensaje = recortar(mensaje(e));
        intento.setErrorCodigo(e.getCodigo());
        intento.setErrorMensaje(mensaje);
        intento.setFechaRespuesta(ahora);
        switch (e.getTipo()) {
            case RECHAZO -> {
                intento.setEstado(EstadoIntentoFacturacion.ERROR);
                trabajos.saveIntento(intento);
                trabajo.setEstado(EstadoTrabajoFacturacion.RECHAZADA);
                trabajo.setUltimoErrorCodigo(e.getCodigo());
                trabajo.setUltimoErrorMensaje(mensaje);
                trabajo.setProximoIntento(null);
                limpiarLease(trabajo);
                trabajos.save(trabajo);
                return ResultadoTrabajo.RECHAZADA;
            }
            case INCIERTO -> {
                intento.setEstado(EstadoIntentoFacturacion.INDETERMINADO);
                trabajos.saveIntento(intento);
                trabajo.setEstado(EstadoTrabajoFacturacion.REQUIERE_REVISION);
                trabajo.setUltimoErrorCodigo(e.getCodigo());
                trabajo.setUltimoErrorMensaje(mensaje);
                trabajo.setProximoIntento(null);
                limpiarLease(trabajo);
                trabajos.save(trabajo);
                registrarFalloCircuito(ahora);
                return ResultadoTrabajo.REVISION;
            }
            case TRANSITORIO -> {
                intento.setEstado(EstadoIntentoFacturacion.ERROR);
                trabajos.saveIntento(intento);
                registrarFalloCircuito(ahora);
                if (trabajo.getIntentos() >= properties.getMaxIntentos()) {
                    trabajo.setEstado(EstadoTrabajoFacturacion.REQUIERE_REVISION);
                    trabajo.setProximoIntento(null);
                    return guardarRevision(trabajo, "MAX_INTENTOS", mensaje);
                }
                trabajo.setEstado(EstadoTrabajoFacturacion.ERROR_TRANSITORIO);
                trabajo.setUltimoErrorCodigo(e.getCodigo());
                trabajo.setUltimoErrorMensaje(mensaje);
                trabajo.setProximoIntento(ahora.plusMinutes(properties.backoffMinutosPara(trabajo.getIntentos())));
                limpiarLease(trabajo);
                trabajos.save(trabajo);
                return ResultadoTrabajo.TRANSITORIA;
            }
            default -> {
                throw new IllegalStateException("Tipo de error AFIP desconocido");
            }
        }
    }

    private ResultadoTrabajo rechazar(TrabajoFacturacion trabajo, String codigo, String mensaje,
                                      IntentoFacturacion intento) {
        trabajo.setEstado(EstadoTrabajoFacturacion.RECHAZADA);
        trabajo.setUltimoErrorCodigo(codigo);
        trabajo.setUltimoErrorMensaje(recortar(mensaje));
        trabajo.setProximoIntento(null);
        limpiarLease(trabajo);
        return guardarRechazo(trabajo);
    }

    private ResultadoTrabajo guardarRechazo(TrabajoFacturacion trabajo) {
        trabajos.save(trabajo);
        return ResultadoTrabajo.RECHAZADA;
    }

    private ResultadoTrabajo guardarRevision(TrabajoFacturacion trabajo, String codigo, String mensaje) {
        trabajo.setEstado(EstadoTrabajoFacturacion.REQUIERE_REVISION);
        trabajo.setUltimoErrorCodigo(codigo);
        trabajo.setUltimoErrorMensaje(recortar(mensaje));
        trabajo.setProximoIntento(null);
        limpiarLease(trabajo);
        trabajos.save(trabajo);
        return ResultadoTrabajo.REVISION;
    }

    private TrabajoFacturacion actualizarRevision(TrabajoFacturacion trabajo, String codigo, String mensaje) {
        trabajo.setEstado(EstadoTrabajoFacturacion.REQUIERE_REVISION);
        trabajo.setUltimoErrorCodigo(codigo);
        trabajo.setUltimoErrorMensaje(recortar(mensaje));
        trabajo.setProximoIntento(null);
        limpiarLease(trabajo);
        return trabajos.save(trabajo);
    }

    private void marcarRevisionSegura(TrabajoFacturacion trabajo, String codigo, String mensaje) {
        try {
            actualizarRevision(trabajo, codigo, mensaje);
        } catch (RuntimeException e) {
            log.error("Facturación automática: no se pudo marcar en revisión el trabajo {}",
                    trabajo.getTrabajoId(), e);
        }
    }

    private TrabajoFacturacion marcarEmitida(TrabajoFacturacion trabajo, Long facturacionElectronicaId,
                                              OffsetDateTime ahora) {
        trabajo.setEstado(EstadoTrabajoFacturacion.EMITIDA);
        trabajo.setFacturacionElectronicaId(facturacionElectronicaId);
        trabajo.setUltimoErrorCodigo(null);
        trabajo.setUltimoErrorMensaje(null);
        trabajo.setProximoIntento(null);
        trabajo.setEmitido(ahora);
        limpiarLease(trabajo);
        return trabajos.save(trabajo);
    }

    private void limpiarLease(TrabajoFacturacion trabajo) {
        trabajo.setLeaseHasta(null);
        trabajo.setHeartbeat(null);
    }

    private boolean coincide(IntentoFacturacion intento, RespuestaConsultaFacturacion consulta) {
        if (consulta.getResultado() != null && !consulta.getResultado().isBlank()
                && !"A".equalsIgnoreCase(consulta.getResultado())) {
            return false;
        }
        if (consulta.getDocumento() != null && !consulta.getDocumento().isBlank()
                && intento.getDocumento() != null && !intento.getDocumento().isBlank()
                && !normalizarDocumento(consulta.getDocumento()).equals(normalizarDocumento(intento.getDocumento()))) {
            return false;
        }
        return consulta.getImporte() == null || intento.getImporte() == null
                || consulta.getImporte().compareTo(intento.getImporte()) == 0;
    }

    private String normalizarDocumento(String valor) {
        String limpio = valor.replaceAll("[^0-9A-Za-z]", "");
        String sinCeros = limpio.replaceFirst("^0+", "");
        return sinCeros.isEmpty() ? limpio : sinCeros;
    }

    private OffsetDateTime parseVencimiento(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return OffsetDateTime.of(LocalDate.parse(valor.trim(), FORMATO_VENCIMIENTO_CAE),
                    LocalTime.MIDNIGHT, ZoneOffset.UTC);
        } catch (DateTimeParseException ignored) {
            try {
                return OffsetDateTime.of(LocalDate.parse(valor.trim()), LocalTime.MIDNIGHT, ZoneOffset.UTC);
            } catch (DateTimeParseException e) {
                return null;
            }
        }
    }

    private boolean circuitoAbierto() {
        OffsetDateTime pausa = pausaHasta.get();
        if (pausa == null) {
            return false;
        }
        if (!ahoraUtc().isBefore(pausa)) {
            pausaHasta.compareAndSet(pausa, null);
            fallosConsecutivos.set(0);
            return false;
        }
        return true;
    }

    private void registrarFalloCircuito(OffsetDateTime ahora) {
        int fallos = fallosConsecutivos.incrementAndGet();
        if (fallos >= properties.getCircuitBreakerFallos()) {
            pausaHasta.set(ahora.plusMinutes(properties.getCircuitBreakerPausaMinutos()));
            log.warn("Facturación automática: circuit breaker abierto por {} fallo(s) consecutivo(s)",
                    fallos);
        }
    }

    private void reiniciarCircuito() {
        fallosConsecutivos.set(0);
        pausaHasta.set(null);
    }

    private void esperarTurno() {
        if (properties.getThrottleMs() <= 0) {
            return;
        }
        try {
            Thread.sleep(properties.getThrottleMs());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void sumar(ResultadoProcesamiento resultado, ResultadoTrabajo parcial) {
        resultado.setProcesados(resultado.getProcesados() + 1);
        switch (parcial) {
            case EMITIDA -> resultado.setEmitidas(resultado.getEmitidas() + 1);
            case RECHAZADA -> resultado.setRechazadas(resultado.getRechazadas() + 1);
            case TRANSITORIA -> resultado.setTransitorias(resultado.getTransitorias() + 1);
            case REVISION -> resultado.setRevision(resultado.getRevision() + 1);
            case OMITIDA -> resultado.setOmitidas(resultado.getOmitidas() + 1);
        }
    }

    private OffsetDateTime ahoraUtc() {
        return OffsetDateTime.now(clock).withOffsetSameInstant(ZoneOffset.UTC);
    }

    private String mensaje(Throwable e) {
        return e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
    }

    private String recortar(String valor) {
        if (valor == null) {
            return null;
        }
        return valor.length() <= 500 ? valor : valor.substring(0, 500);
    }

    private enum ResultadoTrabajo {
        EMITIDA,
        RECHAZADA,
        TRANSITORIA,
        REVISION,
        OMITIDA
    }
}
