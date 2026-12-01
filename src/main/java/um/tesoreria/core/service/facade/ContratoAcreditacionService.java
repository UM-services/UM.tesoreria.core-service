package um.tesoreria.core.service.facade;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import um.tesoreria.core.hexagonal.contratos.contrato.application.service.ContratoService;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.Contrato;
import um.tesoreria.core.hexagonal.personas.persona.application.service.PersonaService;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.Persona;
import um.tesoreria.core.model.ContratoFactura;
import um.tesoreria.core.model.PersonaBeneficiario;
import um.tesoreria.core.service.ContratoFacturaService;
import um.tesoreria.core.service.PersonaBeneficiarioService;
import um.tesoreria.core.util.CuitTool;
import um.tesoreria.core.util.SantanderContratosLayout;

/**
 * Generación del archivo Santander de <b>contratados</b> (legacy {@code frmGenSantander} +
 * {@code clsCtlAcreditacion.generateFileSantanderAll}).
 *
 * <p>
 * Reglas replicadas del legacy:
 * </p>
 * <ul>
 * <li>Se recorren las personas con CBU Santander ({@code cbu LIKE '072%'}).</li>
 * <li>El importe a pagar es la suma de las facturas de contrato con {@code cfa_pendiente = 1}.</li>
 * <li>Si <b>alguna</b> de esas facturas está excluida, la persona no se paga.</li>
 * <li>Se emite línea sólo si hay importe y el CBU es Santander; la delegación de beneficiario
 * reemplaza documento, nombre, CUIT y CBU del archivo.</li>
 * <li>Al generar, <b>todas</b> las facturas pendientes de la persona quedan
 * {@code pendiente = 0}, con {@code acreditacion}, {@code envio} y {@code cbu} (el de la
 * persona: quirk del legacy, respetado).</li>
 * </ul>
 *
 * <p>
 * La UI trabaja en dos pasos: {@link #previsualizar} no persiste nada y {@link #generar}
 * emite el archivo y aplica los cambios. La anulación ({@link #anular}) es la del legacy.
 * </p>
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ContratoAcreditacionService {

    private final PersonaService personaService;
    private final ContratoService contratoService;
    private final ContratoFacturaService contratoFacturaService;
    private final PersonaBeneficiarioService personaBeneficiarioService;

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
            for (ContratoFactura factura : aceptado.facturas()) {
                factura.setPendiente((byte) 0);
                factura.setAcreditacion(fecha);
                factura.setEnvio(envio);
                factura.setCbu(aceptado.cbuPersistido());
            }
            contratoFacturaService.saveAll(aceptado.facturas());
        }
        log.debug("Archivo Santander de contratados generado: {} líneas, total {}", acreditacion.cantidad(),
                acreditacion.total());
        return new ContratoAcreditacion(fecha, envio, anho, mes, acreditacion.aceptados(),
                acreditacion.rechazos(), acreditacion.total(), acreditacion.cantidad(), contenido);
    }

    @Transactional
    public Boolean anular(OffsetDateTime fecha, Integer envio) {
        List<ContratoFactura> facturas = contratoFacturaService.findAllByEnvio(fecha, envio);
        for (ContratoFactura factura : facturas) {
            factura.setPendiente((byte) 1);
            factura.setAcreditacion(null);
            factura.setEnvio(0);
        }
        contratoFacturaService.saveAll(facturas);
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

        for (Persona persona : personaService.findAllSantander()) {
            List<ContratoFactura> facturas = facturasDe(persona, porContrato);
            if (facturas.isEmpty()) {
                continue;
            }
            BigDecimal importe = facturas.stream().map(ContratoFactura::getImporte)
                    .filter(valor -> valor != null).reduce(BigDecimal.ZERO, BigDecimal::add);
            boolean excluida = facturas.stream()
                    .anyMatch(factura -> factura.getExcluido() != null && factura.getExcluido() == 1);

            String apellidoNombre = (persona.getApellido() == null ? "" : persona.getApellido()) + ", "
                    + (persona.getNombre() == null ? "" : persona.getNombre());
            String motivo = motivoRechazo(excluida, importe, persona.getCbu());
            if (motivo != null) {
                rechazos.add(new ContratoAcreditacion.Rechazo(persona.getUniqueId(), persona.getPersonaId(),
                        persona.getDocumentoId(), apellidoNombre, motivo));
                continue;
            }

            PersonaBeneficiario beneficiario = buscarBeneficiario(persona);
            String cuitOrigen = beneficiario != null ? beneficiario.getCuit() : persona.getCuit();
            String cbuArchivo = beneficiario != null && notBlank(beneficiario.getCbu()) ? beneficiario.getCbu()
                    : persona.getCbu();
            String cuil = CuitTool.paraArchivo(cuitOrigen, persona.getPersonaId().toPlainString(),
                    persona.getSexo());
            String cbu = CuitTool.normalizar(cbuArchivo);
            String nombreArchivo = beneficiario != null && notBlank(beneficiario.getApellidoNombre())
                    ? beneficiario.getApellidoNombre()
                    : apellidoNombre;
            long numBeneficiario = beneficiario != null && beneficiario.getDocumento() != null
                    ? beneficiario.getDocumento().longValue()
                    : persona.getPersonaId().longValue();

            if (cuil.length() != 11) {
                rechazos.add(new ContratoAcreditacion.Rechazo(persona.getUniqueId(), persona.getPersonaId(),
                        persona.getDocumentoId(), apellidoNombre, "CUIT inválido"));
                continue;
            }
            if (cbu.length() != 22) {
                rechazos.add(new ContratoAcreditacion.Rechazo(persona.getUniqueId(), persona.getPersonaId(),
                        persona.getDocumentoId(), apellidoNombre, "CBU inválido"));
                continue;
            }

            total = total.add(importe);
            aceptados.add(new ContratoAcreditacion.Aceptado(persona.getUniqueId(), persona.getPersonaId(),
                    persona.getDocumentoId(), nombreArchivo, numBeneficiario, cuil, cbu, importe,
                    CuitTool.normalizar(persona.getCbu()), List.copyOf(facturas)));
        }

        return new ContratoAcreditacion(fecha, envio, anho, mes, List.copyOf(aceptados), List.copyOf(rechazos), total,
                aceptados.size(), null);
    }

    private List<ContratoFactura> facturasDe(Persona persona, Map<Long, List<ContratoFactura>> porContrato) {
        List<ContratoFactura> facturas = new ArrayList<>();
        for (Contrato contrato : contratoService.getContratosByPersona(persona.getPersonaId(),
                persona.getDocumentoId())) {
            facturas.addAll(porContrato.getOrDefault(contrato.getContratoId(), List.of()));
        }
        return facturas;
    }

    private String motivoRechazo(boolean excluida, BigDecimal importe, String cbu) {
        if (excluida) {
            return "Factura excluida";
        }
        if (importe == null || importe.compareTo(BigDecimal.ZERO) <= 0) {
            return "Sin importe pendiente";
        }
        if (cbu == null || !cbu.startsWith("072")) {
            return "CBU no Santander";
        }
        return null;
    }

    private PersonaBeneficiario buscarBeneficiario(Persona persona) {
        if (persona.getUniqueId() == null) {
            return null;
        }
        try {
            return personaBeneficiarioService.findByPersonaUniqueId(persona.getUniqueId());
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static boolean notBlank(String valor) {
        return valor != null && !valor.isBlank();
    }
}
