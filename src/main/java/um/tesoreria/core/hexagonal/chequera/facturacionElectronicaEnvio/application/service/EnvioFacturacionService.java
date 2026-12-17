package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception.FacturacionElectronicaChequeraNotFoundException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DatosChequera;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.FacturacionElectronicaDataPort;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.SedeAccessPort;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.application.exception.EnvioFacturacionException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.EnvioFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.EstadoEnvioFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.ResumenEnvioFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.ports.out.EnvioFacturacionRepository;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EnvioFacturacionService {

    private static final int LOTE_MAXIMO = 500;
    private static final long LEASE_MAXIMO_SEGUNDOS = 3600L;

    private final EnvioFacturacionRepository repository;
    private final FacturacionElectronicaDataPort dataPort;
    private final SedeAccessPort sedeAccessPort;
    private final Clock clock;

    public List<EnvioFacturacion> reclamar(Integer lote, Long leaseSegundos) {
        int cantidad = lote == null ? 50 : lote;
        long lease = leaseSegundos == null ? 300L : leaseSegundos;
        if (cantidad <= 0 || cantidad > LOTE_MAXIMO) {
            throw new EnvioFacturacionException("El lote debe estar entre 1 y " + LOTE_MAXIMO);
        }
        if (lease <= 0 || lease > LEASE_MAXIMO_SEGUNDOS) {
            throw new EnvioFacturacionException("El lease debe estar entre 1 y " + LEASE_MAXIMO_SEGUNDOS + " segundos");
        }
        return repository.reclamar(cantidad, lease, ahoraUtc());
    }

    public EnvioFacturacion registrarResultado(Long facturacionElectronicaId, String leaseToken,
                                               EstadoEnvioFacturacion estado, String errorCodigo,
                                               String errorMensaje, OffsetDateTime proximoIntento) {
        if (facturacionElectronicaId == null) {
            throw new EnvioFacturacionException("Falta el id de facturación electrónica");
        }
        if (leaseToken == null || leaseToken.isBlank()) {
            throw new EnvioFacturacionException("Falta el token del lease");
        }
        if (estado == null) {
            throw new EnvioFacturacionException("Falta el estado del envío");
        }
        if (estado != EstadoEnvioFacturacion.ENVIADA
                && estado != EstadoEnvioFacturacion.ERROR_TRANSITORIO
                && estado != EstadoEnvioFacturacion.ERROR_DEFINITIVO) {
            throw new EnvioFacturacionException("Estado de resultado inválido: " + estado);
        }
        if (estado == EstadoEnvioFacturacion.ERROR_TRANSITORIO && proximoIntento == null) {
            throw new EnvioFacturacionException("El error transitorio debe indicar próximo intento");
        }
        return repository.registrarResultado(facturacionElectronicaId, leaseToken, estado,
                normalizar(errorCodigo, 64), normalizar(errorMensaje, 512), proximoIntento, ahoraUtc());
    }

    public EnvioFacturacion reenviar(Long userId, Long facturacionElectronicaId) {
        DatosChequera chequera = dataPort.findChequeraDeRecibo(facturacionElectronicaId)
                .orElseThrow(() -> new FacturacionElectronicaChequeraNotFoundException(
                        "No se encontró el recibo de facturación electrónica " + facturacionElectronicaId));
        sedeAccessPort.validarChequera(userId, chequera.getFacultadId(), chequera.getTipoChequeraId(),
                chequera.getChequeraSerieId());
        return repository.reenviar(facturacionElectronicaId, ahoraUtc());
    }

    public ResumenEnvioFacturacion resumen(Long userId) {
        sedeAccessPort.validarAlcanceGlobal(userId);
        return repository.resumen();
    }

    private OffsetDateTime ahoraUtc() {
        return OffsetDateTime.now(clock).withOffsetSameInstant(ZoneOffset.UTC);
    }

    private String normalizar(String valor, int maximo) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        String limpio = valor.trim();
        return limpio.length() <= maximo ? limpio : limpio.substring(0, maximo);
    }
}
