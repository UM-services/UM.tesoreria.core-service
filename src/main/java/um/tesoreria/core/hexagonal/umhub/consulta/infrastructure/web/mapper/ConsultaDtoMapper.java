package um.tesoreria.core.hexagonal.umhub.consulta.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.model.ConsultaDeuda;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.model.ConsultaDeudaChequera;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.model.ConsultaDomicilio;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.model.ConsultaPersona;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.model.ConsultaVencimiento;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.model.TipoDocumentoConsulta;
import um.tesoreria.core.hexagonal.umhub.consulta.infrastructure.web.dto.ConsultaDeudaResponse;
import um.tesoreria.core.hexagonal.umhub.consulta.infrastructure.web.dto.ConsultaPersonaResponse;

@Component
public class ConsultaDtoMapper {

    public ConsultaPersonaResponse toPersonaResponse(ConsultaPersona domain) {
        if (domain == null) {
            return null;
        }
        return ConsultaPersonaResponse.builder()
                .numeroDocumento(domain.getNumeroDocumento() == null ? null : domain.getNumeroDocumento().toPlainString())
                .nombre(domain.getNombre())
                .apellido(domain.getApellido())
                .sexo(domain.getSexo())
                .numeroPrefijo(domain.getNumeroPrefijo())
                .numeroPosfijo(domain.getNumeroPosfijo())
                .documentos(domain.getDocumentos() == null ? null
                        : domain.getDocumentos().stream().map(this::toTipoDocumentoResponse).toList())
                .domicilio(toDomicilioResponse(domain.getDomicilio()))
                .build();
    }

    public ConsultaDeudaResponse toDeudaResponse(ConsultaDeuda domain) {
        if (domain == null) {
            return null;
        }
        return ConsultaDeudaResponse.builder()
                .numeroDocumento(domain.getNumeroDocumento() == null ? null : domain.getNumeroDocumento().toPlainString())
                .cuotas(domain.getCuotas())
                .deuda(domain.getDeuda())
                .deudas(domain.getDeudas() == null ? null
                        : domain.getDeudas().stream().map(this::toDeudaChequeraResponse).toList())
                .vencimientos(domain.getVencimientos() == null ? null
                        : domain.getVencimientos().stream().map(this::toVencimientoResponse).toList())
                .build();
    }

    private ConsultaPersonaResponse.TipoDocumentoResponse toTipoDocumentoResponse(TipoDocumentoConsulta domain) {
        return ConsultaPersonaResponse.TipoDocumentoResponse.builder()
                .documentoId(domain.getDocumentoId())
                .nombre(domain.getNombre())
                .build();
    }

    private ConsultaPersonaResponse.DomicilioResponse toDomicilioResponse(ConsultaDomicilio domain) {
        if (domain == null) {
            return null;
        }
        return ConsultaPersonaResponse.DomicilioResponse.builder()
                .calle(domain.getCalle())
                .puerta(domain.getPuerta())
                .piso(domain.getPiso())
                .dpto(domain.getDpto())
                .codigoPostal(domain.getCodigoPostal())
                .provinciaId(domain.getProvinciaId())
                .provinciaNombre(domain.getProvinciaNombre())
                .localidadId(domain.getLocalidadId())
                .localidadNombre(domain.getLocalidadNombre())
                .telefono(domain.getTelefono())
                .movil(domain.getMovil())
                .emailPersonal(domain.getEmailPersonal())
                .emailInstitucional(domain.getEmailInstitucional())
                .build();
    }

    private ConsultaDeudaResponse.DeudaChequeraResponse toDeudaChequeraResponse(ConsultaDeudaChequera domain) {
        return ConsultaDeudaResponse.DeudaChequeraResponse.builder()
                .personaId(domain.getPersonaId())
                .documentoId(domain.getDocumentoId())
                .facultadId(domain.getFacultadId())
                .facultad(domain.getFacultad())
                .tipochequeraId(domain.getTipochequeraId())
                .tipochequera(domain.getTipochequera())
                .chequeraserieId(domain.getChequeraserieId())
                .lectivoId(domain.getLectivoId())
                .lectivo(domain.getLectivo())
                .alternativaId(domain.getAlternativaId())
                .total(domain.getTotal())
                .deuda(domain.getDeuda())
                .cuotas(domain.getCuotas())
                .chequeraId(domain.getChequeraId())
                .vencimiento1(domain.getVencimiento1())
                .importe1(domain.getImporte1())
                .build();
    }

    private ConsultaDeudaResponse.VencimientoResponse toVencimientoResponse(ConsultaVencimiento domain) {
        return ConsultaDeudaResponse.VencimientoResponse.builder()
                .chequeraCuotaId(domain.getChequeraCuotaId())
                .mercadoPagoContextId(domain.getMercadoPagoContextId())
                .producto(domain.getProducto())
                .periodo(domain.getPeriodo())
                .vencimiento(domain.getVencimiento())
                .importe(domain.getImporte())
                .initPoint(domain.getInitPoint())
                .build();
    }
}
