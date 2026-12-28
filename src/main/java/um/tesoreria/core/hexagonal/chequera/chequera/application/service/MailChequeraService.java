package um.tesoreria.core.hexagonal.chequera.chequera.application.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import um.tesoreria.core.event.CorreoPayload;
import um.tesoreria.core.event.Remitente;
import um.tesoreria.core.event.SendChequeraEvent;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraCuotaData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraSerieData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.DomicilioData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.SpoterDataData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.SpoterDataResultData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.ports.in.MailChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.ports.out.ChequeraGateway;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.ports.out.LegacyChequeraGateway;
import um.tesoreria.core.util.Tool;

@Service
@Slf4j
@RequiredArgsConstructor
public class MailChequeraService implements MailChequeraUseCase {

    private static final String REPLY_TO = "no-reply@um.edu.ar";

    private final ChequeraGateway gateway;
    private final LegacyChequeraGateway legacyGateway;
    private final ChequeraService chequeraService;
    private final CorreoEventPublisher correoEventPublisher;

    @Override
    public String sendChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                               Integer alternativaId, Boolean copiaInformes, Boolean incluyeMatricula,
                               Boolean codigoBarras) {
        return sendChequera(facultadId, tipoChequeraId, chequeraSerieId, alternativaId, copiaInformes,
                incluyeMatricula, codigoBarras, false, false);
    }

    @Override
    public String sendChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                               Integer alternativaId, Boolean copiaInformes, Boolean incluyeMatricula,
                               Boolean codigoBarras, Boolean bulk, Boolean actualizarCodigosBarras) {
        return sendChequera(facultadId, tipoChequeraId, chequeraSerieId, alternativaId, copiaInformes,
                incluyeMatricula, codigoBarras, bulk, actualizarCodigosBarras, null);
    }

    @Override
    public String sendChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                               Integer alternativaId, Boolean copiaInformes, Boolean incluyeMatricula,
                               Boolean codigoBarras, Boolean bulk, Boolean actualizarCodigosBarras, Long jobId) {
        log.debug("\n\nProcessing MailChequeraService.sendChequera\n\n");
        ChequeraSerieData serie = gateway.findSerieByUnique(facultadId, tipoChequeraId, chequeraSerieId);
        var creacion = gateway.crearEnvioSolicitud(serie, jobId, jobId == null ? "MANUAL" : "JOB");
        if (!creacion.isPublicar()) {
            log.debug("Envío chequera: solicitud {} no se publica", creacion.getSolicitudId());
            return creacion.isYaEnviada() ? MENSAJE_YA_ENVIADA : MENSAJE_EN_CURSO;
        }
        if (alternativaId != null && !Objects.equals(serie.getAlternativaId(), alternativaId)) {
            Integer anterior = serie.getAlternativaId();
            gateway.updateSerieAlternativa(facultadId, tipoChequeraId, chequeraSerieId, alternativaId);
            log.debug("Envío chequera {}/{}/{}: alternativa actualizada de {} a {}",
                    facultadId, tipoChequeraId, chequeraSerieId, anterior, alternativaId);
        }
        var event = SendChequeraEvent.builder()
                .solicitudId(creacion.getSolicitudId().toString())
                .chequeraId(serie.getChequeraId())
                .jobId(jobId)
                .facultadId(facultadId)
                .tipoChequeraId(tipoChequeraId)
                .chequeraSerieId(chequeraSerieId)
                .alternativaId(alternativaId)
                .copiaInformes(copiaInformes)
                .incluyeMatricula(incluyeMatricula)
                .codigoBarras(codigoBarras)
                .bulk(bulk)
                .actualizarCodigosBarras(actualizarCodigosBarras)
                .build();
        log.debug("Publishing SendChequeraEvent: {}", event);
        correoEventPublisher.publicarChequera(event);
        return MENSAJE_ENVIO;
    }

    @Override
    public String sendCuota(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId,
                            Integer productoId, Integer cuotaId, Boolean copiaInformes, Boolean incluyeMatricula) {
        log.debug("mail_chequera_service.send_cuota");
        Long chequeraCuotaId = gateway.findCuotaByUnique(facultadId, tipoChequeraId, chequeraSerieId,
                productoId, alternativaId, cuotaId).getChequeraCuotaId();
        correoEventPublisher.publicarCuota(chequeraCuotaId);
        return MENSAJE_ENVIO;
    }

    @Override
    public SpoterDataResultData sendChequeraPreSpoter(SpoterDataData spoterData, Boolean updateMailPersonal,
                                                      Boolean responseSinEnvio) {
        log.debug("Processing MailChequeraService.sendChequeraPreSpoter");
        OffsetDateTime ahora = Tool.dateAbsoluteArgentina();
        var lectivo = gateway.findLectivoByFecha(ahora);
        Integer lectivoId = lectivo.getLectivoId();
        log.debug("Lectivo={}", lectivo);
        OffsetDateTime referenciaHasta = lectivo.getFechaFinal();
        assert referenciaHasta != null;
        OffsetDateTime referenciaDesde = referenciaHasta.minusYears(1).withMonth(8).withDayOfMonth(1);
        if (ahora.isAfter(referenciaDesde) && ahora.isBefore(referenciaHasta)) {
            lectivo = gateway.findLectivo(lectivoId + 1);
            lectivoId = lectivo.getLectivoId();
        }
        log.debug("Lectivo={}", lectivo);

        if (Boolean.TRUE.equals(updateMailPersonal)) {
            var domicilio = gateway.updateEmailInstitucional(spoterData.getPersonaId(),
                    spoterData.getDocumentoId(), spoterData.getEmailPersonal());
            if (domicilio.isEmpty()) {
                log.debug("Persona SIN Domicilio para Actualizar");
            }
        }

        log.debug("Verificando si existe chequera asociada");
        var existente = gateway.findSpoterData(spoterData.getPersonaId(), spoterData.getDocumentoId(),
                spoterData.getFacultadId(), spoterData.getGeograficaId(), lectivoId);
        if (existente.isPresent()) {
            SpoterDataData data = existente.get();
            log.debug("SporterData leído");
            var serie = gateway.findSerieByUnique(data.getFacultadId(), data.getTipoChequeraId(),
                    data.getChequeraSerieId());
            var chequeraSerie = chequeraService.constructChequeraData(serie);
            String messageSender = "Response Sin Envío";
            if (!Boolean.TRUE.equals(responseSinEnvio)) {
                messageSender = this.sendChequera(data.getFacultadId(), data.getTipoChequeraId(),
                        data.getChequeraSerieId(), data.getAlternativaId(), false, false, false);
            }
            return new SpoterDataResultData(true, messageSender, data.getFacultadId(), data.getTipoChequeraId(),
                    data.getChequeraSerieId(), chequeraSerie);
        }

        Integer cursoId = gateway.findCursoIdByClaseChequera(1);
        if (!gateway.existsCarreraChequera(spoterData.getFacultadId(), lectivoId, spoterData.getPlanId(),
                spoterData.getCarreraId(), 1, cursoId, spoterData.getGeograficaId())) {
            log.debug("SIN Tipo Chequera ASIGNADA");
            return new SpoterDataResultData(false, "SIN Tipo Chequera ASIGNADA", null, null, null, null);
        }
        var chequeraSerie = legacyGateway.makeChequeraSpoter(spoterData, lectivoId, cursoId)
                .orElse(null);
        if (chequeraSerie == null) {
            return new SpoterDataResultData(false, "SIN Tipo Chequera ASIGNADA", null, null, null, null);
        }
        log.debug("ChequeraSerie={}", chequeraSerie);

        String message = this.sendChequera(chequeraSerie.getFacultadId(), chequeraSerie.getTipoChequeraId(),
                chequeraSerie.getChequeraSerieId(), chequeraSerie.getAlternativaId(), false, false, false);
        log.debug("MailChequeraService.sendChequeraPreSpoter - message -> {}", message);
        spoterData.setLectivoId(lectivoId);
        spoterData.setStatus(MENSAJE_ENVIO.equals(message) ? (byte) 1 : (byte) 0);
        spoterData.setMessage(message);
        spoterData.setTipoChequeraId(chequeraSerie.getTipoChequeraId());
        spoterData.setChequeraSerieId(chequeraSerie.getChequeraSerieId());
        spoterData.setAlternativaId(chequeraSerie.getAlternativaId());
        spoterData = gateway.addSpoterData(spoterData);
        log.debug("SpoterData={}", spoterData);
        var chequeraSerieDTO = chequeraService.constructChequeraData(chequeraSerie);
        return new SpoterDataResultData(spoterData.getStatus() == (byte) 1, spoterData.getMessage(),
                spoterData.getFacultadId(), spoterData.getTipoChequeraId(), spoterData.getChequeraSerieId(),
                chequeraSerieDTO);
    }

    @Override
    public String notificaDeudor(BigDecimal personaId, Integer documentoId) {
        DomicilioData domicilio;
        var optionalDomicilio = gateway.findDomicilio(personaId, documentoId);
        if (optionalDomicilio.isEmpty()) {
            return "ERROR: Sin correos para ENVIAR";
        }
        domicilio = optionalDomicilio.get();

        StringBuilder data = new StringBuilder();
        data.append("Estimad@ Estudiante:").append((char) 10);
        data.append((char) 10);
        data.append("Le informamos que debido a que en nuestros registros consta una deuda previa,").append((char) 10);
        data.append("dejaremos en suspenso la matriculación solicitada para el presente ciclo lectivo").append((char) 10);
        data.append("hasta tanto pueda regularizar su situación.").append((char) 10);
        data.append((char) 10);
        data.append("Le pedimos que se comunique a la mayor brevedad al correo tesoreria@um.edu.ar").append((char) 10);
        data.append((char) 10);
        data.append("Atentamente.").append((char) 10);
        data.append((char) 10);
        data.append("Universidad de Mendoza").append((char) 10);
        data.append((char) 10);
        data.append((char) 10)
                .append("Por favor no responda este mail, fue generado automáticamente. Su respuesta no será leída.")
                .append((char) 10);

        List<String> addresses = destinatarios(domicilio);
        if (addresses.isEmpty()) {
            return MENSAJE_SIN_CORREOS;
        }
        correoEventPublisher.publicar(CorreoPayload.builder()
                .remitente(Remitente.NOTIFICACION)
                .para(addresses)
                .replyTo(REPLY_TO)
                .asunto("Notificación por Deuda")
                .cuerpo(data.toString())
                .build());
        return MENSAJE_ENVIO;
    }

    @Override
    public String notificaDeudorChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        ChequeraSerieData serie = gateway.findSerieByUnique(facultadId, tipoChequeraId, chequeraSerieId);
        var optionalDomicilio = gateway.findDomicilio(serie.getPersonaId(), serie.getDocumentoId());
        if (optionalDomicilio.isEmpty()) {
            return MENSAJE_SIN_CORREOS;
        }
        DomicilioData domicilio = optionalDomicilio.get();
        String data = notaDeudorChequera(facultadId, tipoChequeraId, chequeraSerieId);
        List<String> addresses = destinatarios(domicilio);
        if (addresses.isEmpty()) {
            return MENSAJE_SIN_CORREOS;
        }
        correoEventPublisher.publicar(CorreoPayload.builder()
                .remitente(Remitente.NOTIFICACION)
                .para(addresses)
                .replyTo(REPLY_TO)
                .asunto("Notificación por Deuda")
                .cuerpo(data)
                .build());
        return MENSAJE_ENVIO;
    }

    @Override
    public String notaDeudorChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        ChequeraSerieData serie = gateway.findSerieByUnique(facultadId, tipoChequeraId, chequeraSerieId);
        var facultad = gateway.findFacultad(facultadId);
        var persona = gateway.findPersona(serie.getPersonaId(), serie.getDocumentoId());

        StringBuilder data = new StringBuilder("" + (char) 10);
        data.append("UNIVERSIDAD DE MENDOZA" + (char) 10);
        data.append("Rectorado - Arístides Villanueva 794 (5500) Mendoza" + (char) 10);
        data.append((char) 10);
        data.append(persona.getApellido()).append(", ").append(persona.getNombre()).append(" (")
                .append(persona.getPersonaId()).append(")").append((char) 10);
        data.append(facultad.getNombre()).append((char) 10);
        data.append((char) 10);
        data.append("De nuestra mayor consideración:" + (char) 10);
        data.append("         Tenemos el agrado de dirigirnos a Ud. a efectos de llevar a su conocimiento que" + (char) 10);
        data.append("al ").append(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).format(OffsetDateTime.now()))
                .append(" figuran en nuestros registros pendientes de cancelación las").append((char) 10);
        data.append("siguientes cuotas. Por tal motivo le rogamos tenga a bien regularizar su situación arancelaria," + (char) 10);
        data.append("para lo cual podrá dirigir un e-mail a tesoreria@um.edu.ar a efectos de generar la chequera" + (char) 10);
        data.append("de pago correspondiente." + (char) 10);
        data.append((char) 10);
        data.append("                   Detalle DEUDA Chequera: ").append(serie.getFacultadId()).append("/")
                .append(serie.getTipoChequeraId()).append("/").append(serie.getChequeraSerieId()).append((char) 10);
        data.append((char) 10);
        for (ChequeraCuotaData cuota : gateway.findCuotasDebidas(facultadId, tipoChequeraId, chequeraSerieId,
                serie.getAlternativaId(), OffsetDateTime.now())) {
            data.append("         Período: ").append(String.format("%02d/%04d", cuota.getMes(), cuota.getAnho()))
                    .append("     Vencimiento: ").append(DateTimeFormatter.ofPattern("dd/MM/yyyy")
                            .format(Objects.requireNonNull(cuota.getVencimiento1())
                                    .withOffsetSameInstant(ZoneOffset.UTC)))
                    .append("     Importe: ").append(cuota.getImporte1().setScale(2, RoundingMode.HALF_UP))
                    .append((char) 10);
        }
        data.append((char) 10);
        data.append("         Del mismo modo deseamos recordarle que, a fin de poder acceder a las próximas" + (char) 10);
        data.append("Mesas de Exámenes, deberá encontrarse al día con sus pagos." + (char) 10);
        data.append((char) 10);
        data.append("         Por último le recordamos que, si ha decidido no continuar sus estudios durante" + (char) 10);
        data.append("el presente Ciclo Lectivo, debe comunicar esta decisión lo antes posible a la Secretaría" + (char) 10);
        data.append("de su Facultad, de modo de no continuar generando deuda." + (char) 10);
        data.append((char) 10);
        data.append("         Si al recibir la presente, su deuda estuviese cancelada, le pedimos disculpas y" + (char) 10);
        data.append("le solicitamos remitir un e-mail a tesoreria@um.edu.ar a fin de tomar nota de los pagos" + (char) 10);
        data.append("realizados." + (char) 10);
        data.append((char) 10);
        data.append("         Le saludamos cordialmente." + (char) 10);
        data.append((char) 10);
        data.append((char) 10);
        data.append("Por favor no responda este mail, fue generado automáticamente. Su respuesta no será leída." + (char) 10);
        return data.toString();
    }

    private List<String> destinatarios(DomicilioData domicilio) {
        List<String> direcciones = new ArrayList<>();
        if (domicilio.getEmailPersonal() != null && !domicilio.getEmailPersonal().isEmpty()) {
            direcciones.add(domicilio.getEmailPersonal());
        }
        if (domicilio.getEmailInstitucional() != null && !domicilio.getEmailInstitucional().isEmpty()) {
            direcciones.add(domicilio.getEmailInstitucional());
        }
        return direcciones;
    }

}
