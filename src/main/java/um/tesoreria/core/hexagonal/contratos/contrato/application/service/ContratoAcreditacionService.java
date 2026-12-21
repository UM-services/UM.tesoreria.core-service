package um.tesoreria.core.hexagonal.contratos.contrato.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.Contrato;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoAcreditacion;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoBeneficiarioData;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoFactura;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoPersonaData;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.in.ContratoFacturaUseCase;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.out.ContratoExternoGateway;
import um.tesoreria.core.util.CuitTool;
import um.tesoreria.core.util.SantanderContratosLayout;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class ContratoAcreditacionService {

    private final ContratoService contratoService;
    private final ContratoFacturaUseCase contratoFacturaService;
    private final ContratoExternoGateway externo;

    public ContratoAcreditacion previsualizar(OffsetDateTime fecha, Integer envio, Integer anho, Integer mes) {
        return calcular(fecha, envio, anho, mes);
    }

    @Transactional
    public ContratoAcreditacion generar(OffsetDateTime fecha, Integer envio, Integer anho, Integer mes) {
        ContratoAcreditacion acreditacion = calcular(fecha, envio, anho, mes);
        List<String> lineas = new ArrayList<>();
        lineas.add(SantanderContratosLayout.header(envio));
        for (ContratoAcreditacion.Aceptado aceptado : acreditacion.aceptados()) {
            lineas.add(SantanderContratosLayout.detalle(aceptado.numBeneficiario(), anho, mes,
                    aceptado.apellidoNombre(), aceptado.cuil(), aceptado.cbu(),
                    fecha.toLocalDate(), aceptado.importe()));
        }
        lineas.add(SantanderContratosLayout.trailer(acreditacion.total(), acreditacion.cantidad()));
        byte[] contenido = SantanderContratosLayout.serializar(lineas);

        for (ContratoAcreditacion.Aceptado aceptado : acreditacion.aceptados()) {
            List<Long> ids = aceptado.facturas().stream().map(ContratoFactura::getContratofacturaId).toList();
            contratoFacturaService.acreditarFacturas(ids, fecha, envio, aceptado.cbuPersistido());
        }
        log.debug("Archivo Santander de contratados generado: {} líneas, total {}", acreditacion.cantidad(),
                acreditacion.total());
        return new ContratoAcreditacion(fecha, envio, anho, mes, acreditacion.aceptados(),
                acreditacion.rechazos(), acreditacion.total(), acreditacion.cantidad(), contenido);
    }

    @Transactional
    public Boolean anular(OffsetDateTime fecha, Integer envio) {
        contratoFacturaService.anularEnvio(fecha, envio);
        return true;
    }

    private ContratoAcreditacion calcular(OffsetDateTime fecha, Integer envio, Integer anho, Integer mes) {
        List<ContratoFactura> pendientes = contratoFacturaService.findAllPendiente();
        Map<Long, List<ContratoFactura>> porContrato = new HashMap<>();
        for (ContratoFactura factura : pendientes) {
            porContrato.computeIfAbsent(factura.getContratoId(), clave -> new ArrayList<>()).add(factura);
        }

        List<ContratoAcreditacion.Aceptado> aceptados = new ArrayList<>();
        List<ContratoAcreditacion.Rechazo> rechazos = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (ContratoPersonaData persona : externo.findAllPersonasSantander()) {
            List<ContratoFactura> facturas = facturasDe(persona, porContrato);
            if (facturas.isEmpty()) {
                continue;
            }
            BigDecimal importe = facturas.stream().map(ContratoFactura::getImporte)
                    .filter(valor -> valor != null).reduce(BigDecimal.ZERO, BigDecimal::add);
            boolean excluida = facturas.stream()
                    .anyMatch(factura -> factura.getExcluido() != null && factura.getExcluido() == 1);

            String apellidoNombre = (persona.apellido() == null ? "" : persona.apellido()) + ", "
                    + (persona.nombre() == null ? "" : persona.nombre());
            String motivo = motivoRechazo(excluida, importe, persona.cbu());
            if (motivo != null) {
                rechazos.add(new ContratoAcreditacion.Rechazo(persona.uniqueId(), persona.personaId(),
                        persona.documentoId(), apellidoNombre, motivo));
                continue;
            }

            ContratoBeneficiarioData beneficiario = buscarBeneficiario(persona);
            String cuitOrigen = beneficiario != null ? beneficiario.cuit() : persona.cuit();
            String cbuArchivo = beneficiario != null && notBlank(beneficiario.cbu()) ? beneficiario.cbu()
                    : persona.cbu();
            String cuil = CuitTool.paraArchivo(cuitOrigen, persona.personaId().toPlainString(), persona.sexo());
            String cbu = CuitTool.normalizar(cbuArchivo);
            String nombreArchivo = beneficiario != null && notBlank(beneficiario.apellidoNombre())
                    ? beneficiario.apellidoNombre() : apellidoNombre;
            long numBeneficiario = beneficiario != null && beneficiario.documento() != null
                    ? beneficiario.documento().longValue() : persona.personaId().longValue();

            if (cuil.length() != 11) {
                rechazos.add(new ContratoAcreditacion.Rechazo(persona.uniqueId(), persona.personaId(),
                        persona.documentoId(), apellidoNombre, "CUIT inválido"));
                continue;
            }
            if (cbu.length() != 22) {
                rechazos.add(new ContratoAcreditacion.Rechazo(persona.uniqueId(), persona.personaId(),
                        persona.documentoId(), apellidoNombre, "CBU inválido"));
                continue;
            }

            total = total.add(importe);
            aceptados.add(new ContratoAcreditacion.Aceptado(persona.uniqueId(), persona.personaId(),
                    persona.documentoId(), nombreArchivo, numBeneficiario, cuil, cbu, importe,
                    CuitTool.normalizar(persona.cbu()), List.copyOf(facturas)));
        }

        return new ContratoAcreditacion(fecha, envio, anho, mes, List.copyOf(aceptados), List.copyOf(rechazos), total,
                aceptados.size(), null);
    }

    private List<ContratoFactura> facturasDe(ContratoPersonaData persona, Map<Long, List<ContratoFactura>> porContrato) {
        List<ContratoFactura> facturas = new ArrayList<>();
        for (Contrato contrato : contratoService.getContratosByPersona(persona.personaId(), persona.documentoId())) {
            facturas.addAll(porContrato.getOrDefault(contrato.getContratoId(), List.of()));
        }
        return facturas;
    }

    private String motivoRechazo(boolean excluida, BigDecimal importe, String cbu) {
        if (excluida) return "Factura excluida";
        if (importe == null || importe.compareTo(BigDecimal.ZERO) <= 0) return "Sin importe pendiente";
        if (cbu == null || !cbu.startsWith("072")) return "CBU no Santander";
        return null;
    }

    private ContratoBeneficiarioData buscarBeneficiario(ContratoPersonaData persona) {
        if (persona.uniqueId() == null) return null;
        try {
            return externo.findBeneficiario(persona.uniqueId());
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static boolean notBlank(String valor) {
        return valor != null && !valor.isBlank();
    }
}
