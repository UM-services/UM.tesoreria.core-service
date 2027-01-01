package um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.DeudaExamen;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.DeudorChequera;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.Persona;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaDeuda;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaDeudaChequera;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaDatosPago;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaDomicilioPago;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaInscripcionFacultad;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaInscripcionFull;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaInscripcionPago;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaVencimiento;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.DeudaChequeraDto;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.DeudaExamenResponse;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.DeudaPersonaDto;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.DeudorChequeraResponse;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.DomicilioDto;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.InscripcionDto;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.InscripcionFullDto;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.InscripcionPagoDto;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.PersonaDto;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.PersonaRequest;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.PersonaResponse;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.VencimientoDto;

import java.util.ArrayList;
import java.util.List;

@Component
public class PersonaDtoMapper {

    public Persona toDomain(PersonaRequest request) {
        if (request == null) return null;
        return Persona.builder()
                .uniqueId(request.getUniqueId())
                .personaId(request.getPersonaId())
                .documentoId(request.getDocumentoId())
                .apellido(request.getApellido())
                .nombre(request.getNombre())
                .sexo(request.getSexo())
                .primero(request.getPrimero())
                .cuit(request.getCuit())
                .cbu(request.getCbu())
                .password(request.getPassword())
                .hpum(request.getHpum())
                .numeroPrefijo(request.getNumeroPrefijo())
                .numeroPosfijo(request.getNumeroPosfijo())
                .guaraniPersona(request.getGuaraniPersona())
                .build();
    }

    public PersonaResponse toResponse(Persona domain) {
        if (domain == null) return null;
        return PersonaResponse.builder()
                .uniqueId(domain.getUniqueId())
                .personaId(domain.getPersonaId())
                .documentoId(domain.getDocumentoId())
                .apellido(domain.getApellido())
                .nombre(domain.getNombre())
                .sexo(domain.getSexo())
                .primero(domain.getPrimero())
                .cuit(domain.getCuit())
                .cbu(domain.getCbu())
                .password(domain.getPassword())
                .hpum(domain.getHpum())
                .numeroPrefijo(domain.getNumeroPrefijo())
                .numeroPosfijo(domain.getNumeroPosfijo())
                .guaraniPersona(domain.getGuaraniPersona())
                .build();
    }

    public DeudaExamenResponse toDeudaExamenResponse(DeudaExamen domain) {
        if (domain == null) return null;
        return DeudaExamenResponse.builder()
                .autorizadoRendir(domain.getAutorizadoRendir())
                .matriculaPagada(domain.getMatriculaPagada())
                .cuotasAdeudadas(domain.getCuotasAdeudadas())
                .importeAdeudado(domain.getImporteAdeudado())
                .habilitadoTesoreria(domain.getHabilitadoTesoreria())
                .build();
    }

    public DeudaPersonaDto toDeudaPersonaDto(PersonaDeuda domain) {
        if (domain == null) return null;
        List<DeudaChequeraDto> deudas = new ArrayList<>();
        if (domain.getDeudas() != null) {
            for (PersonaDeudaChequera deuda : domain.getDeudas()) {
                deudas.add(toDeudaChequeraDto(deuda));
            }
        }
        List<VencimientoDto> vencimientos = new ArrayList<>();
        if (domain.getVencimientos() != null) {
            for (PersonaVencimiento vencimiento : domain.getVencimientos()) {
                vencimientos.add(toVencimientoDto(vencimiento));
            }
        }
        return DeudaPersonaDto.builder()
                .personaId(domain.getPersonaId())
                .documentoId(domain.getDocumentoId())
                .cuotas(domain.getCuotas())
                .deuda(domain.getDeuda())
                .deudas(deudas)
                .vencimientos(vencimientos)
                .build();
    }

    public InscripcionFullDto toInscripcionFullDto(PersonaInscripcionFull domain) {
        if (domain == null) return null;
        return InscripcionFullDto.builder()
                .inscripcion(toInscripcionDto(domain.getInscripcion()))
                .inscripcionPago(toInscripcionPagoDto(domain.getInscripcionPago()))
                .personaPago(toPersonaDto(domain.getPersonaPago()))
                .domicilioPago(toDomicilioDto(domain.getDomicilioPago()))
                .build();
    }

    public DeudorChequeraResponse toDeudorChequeraResponse(DeudorChequera domain) {
        if (domain == null) return null;
        return DeudorChequeraResponse.builder()
                .personaId(domain.getPersonaId())
                .documentoId(domain.getDocumentoId())
                .apellido(domain.getApellido())
                .nombre(domain.getNombre())
                .apellidoNombre(domain.getApellidoNombre())
                .facultadId(domain.getFacultadId())
                .tipoChequeraId(domain.getTipoChequeraId())
                .chequeraSerieId(domain.getChequeraSerieId())
                .chequeraId(domain.getChequeraId())
                .lectivoId(domain.getLectivoId())
                .geograficaId(domain.getGeograficaId())
                .cuotasDeuda(domain.getCuotasDeuda())
                .importeDeuda(domain.getImporteDeuda())
                .build();
    }

    private DeudaChequeraDto toDeudaChequeraDto(PersonaDeudaChequera deuda) {
        DeudaChequeraDto dto = new DeudaChequeraDto();
        dto.setPersonaId(deuda.getPersonaId());
        dto.setDocumentoId(deuda.getDocumentoId());
        dto.setFacultadId(deuda.getFacultadId());
        dto.setFacultad(deuda.getFacultad());
        dto.setTipochequeraId(deuda.getTipochequeraId());
        dto.setTipochequera(deuda.getTipochequera());
        dto.setChequeraserieId(deuda.getChequeraserieId());
        dto.setLectivoId(deuda.getLectivoId());
        dto.setLectivo(deuda.getLectivo());
        dto.setAlternativaId(deuda.getAlternativaId());
        dto.setTotal(deuda.getTotal());
        dto.setDeuda(deuda.getDeuda());
        dto.setCuotas(deuda.getCuotas());
        dto.setChequeraId(deuda.getChequeraId());
        dto.setVencimiento1(deuda.getVencimiento1());
        dto.setImporte1(deuda.getImporte1());
        return dto;
    }

    private VencimientoDto toVencimientoDto(PersonaVencimiento vencimiento) {
        return VencimientoDto.builder()
                .chequeraCuotaId(vencimiento.getChequeraCuotaId())
                .mercadoPagoContextId(vencimiento.getMercadoPagoContextId())
                .producto(vencimiento.getProducto())
                .periodo(vencimiento.getPeriodo())
                .vencimiento(vencimiento.getVencimiento())
                .importe(vencimiento.getImporte())
                .initPoint(vencimiento.getInitPoint())
                .build();
    }

    private InscripcionDto toInscripcionDto(PersonaInscripcionFacultad domain) {
        if (domain == null) return null;
        return InscripcionDto.builder()
                .facultadId(domain.getFacultadId())
                .personaId(domain.getPersonaId())
                .documentoId(domain.getDocumentoId())
                .lectivoId(domain.getLectivoId())
                .inscripcionId(domain.getInscripcionId())
                .fecha(domain.getFecha())
                .chequera(domain.getChequera())
                .matricula(domain.getMatricula())
                .factura(domain.getFactura())
                .curso(domain.getCurso())
                .planId(domain.getPlanId())
                .carreraId(domain.getCarreraId())
                .geograficaId(domain.getGeograficaId())
                .asentado(domain.getAsentado())
                .provisoria(domain.getProvisoria())
                .cohorte(domain.getCohorte())
                .remota(domain.getRemota())
                .imprimir(domain.getImprimir())
                .edad(domain.getEdad())
                .observaciones(domain.getObservaciones())
                .offsetpago(domain.getOffsetpago())
                .libre(domain.getLibre())
                .divisionId(domain.getDivisionId())
                .debematricula(domain.getDebematricula())
                .build();
    }

    private InscripcionPagoDto toInscripcionPagoDto(PersonaInscripcionPago domain) {
        if (domain == null) return null;
        return InscripcionPagoDto.builder()
                .inscripcionPagoId(domain.getInscripcionPagoId())
                .personaId(domain.getPersonaId())
                .documentoId(domain.getDocumentoId())
                .facultadId(domain.getFacultadId())
                .lectivoId(domain.getLectivoId())
                .personaIdPagador(domain.getPersonaIdPagador())
                .documentoIdPagador(domain.getDocumentoIdPagador())
                .build();
    }

    private PersonaDto toPersonaDto(PersonaDatosPago domain) {
        if (domain == null) return null;
        return PersonaDto.builder()
                .personaId(domain.getPersonaId())
                .documentoId(domain.getDocumentoId())
                .apellido(domain.getApellido())
                .nombre(domain.getNombre())
                .build();
    }

    private DomicilioDto toDomicilioDto(PersonaDomicilioPago domain) {
        if (domain == null) return null;
        return DomicilioDto.builder()
                .emailPersonal(domain.getEmailPersonal())
                .emailInstitucional(domain.getEmailInstitucional())
                .build();
    }
}
