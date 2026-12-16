package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.EstadoTrabajoFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.PaginaTrabajosFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.ResultadoProcesamiento;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.ResumenFacturacionAutomatica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.TrabajoFacturacion;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class FacturacionElectronicaAutomaticaService {

    private final DetectorFacturacionService detector;
    private final EmisionFacturacionService emision;

    public int detectarReciente() {
        return detector.detectarReciente();
    }

    public int detectarReconciliacion() {
        return detector.detectarReconciliacion();
    }

    public int backfill(LocalDate fechaDesde, LocalDate fechaHasta, Integer limite) {
        return detector.backfill(fechaDesde, fechaHasta, limite);
    }

    public ResultadoProcesamiento procesarAhora(Integer limite) {
        return emision.procesarAhora(limite);
    }

    public int recuperarVencidos() {
        return emision.recuperarVencidos();
    }

    public ResumenFacturacionAutomatica resumen() {
        return emision.resumen();
    }

    public PaginaTrabajosFacturacion listar(EstadoTrabajoFacturacion estado, Integer page, Integer size) {
        return emision.listar(estado, page == null ? 0 : page, size == null ? 20 : size);
    }

    public TrabajoFacturacion reintentar(Long trabajoId, Long userId) {
        return emision.reintentar(trabajoId, userId);
    }

    public TrabajoFacturacion reconciliar(Long trabajoId, Long userId) {
        return emision.reconciliar(trabajoId, userId);
    }
}
