package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.FacultadSedeChequera;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieDomicilio;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieLectivoDatos;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieResumen;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.web.dto.ChequeraSerieDomicilioResponse;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.web.dto.ChequeraSerieLectivoResponse;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.web.dto.ChequeraSerieRequest;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.web.dto.ChequeraSerieResponse;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.web.dto.FacultadSedeChequeraResponse;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.web.dto.ChequeraSerieResumenResponse;

@Component
public class ChequeraSerieDtoMapper {

    public ChequeraSerie toDomain(ChequeraSerieRequest request) {
        if (request == null) return null;
        return ChequeraSerie.builder()
                .chequeraId(request.getChequeraId())
                .facultadId(request.getFacultadId())
                .tipoChequeraId(request.getTipoChequeraId())
                .chequeraSerieId(request.getChequeraSerieId())
                .personaId(request.getPersonaId())
                .documentoId(request.getDocumentoId())
                .lectivoId(request.getLectivoId())
                .arancelTipoId(request.getArancelTipoId())
                .cursoId(request.getCursoId())
                .asentado(request.getAsentado())
                .geograficaId(request.getGeograficaId())
                .fecha(request.getFecha())
                .cuotasPagadas(request.getCuotasPagadas())
                .observaciones(request.getObservaciones())
                .alternativaId(request.getAlternativaId())
                .algoPagado(request.getAlgoPagado())
                .tipoImpresionId(request.getTipoImpresionId())
                .flagPayperTic(request.getFlagPayperTic())
                .usuarioId(request.getUsuarioId())
                .enviado(request.getEnviado())
                .retenida(request.getRetenida())
                .version(request.getVersion())
                .hpum(request.getHpum())
                .becaPorcentaje(request.getBecaPorcentaje())
                .becaResolucion(request.getBecaResolucion())
                .becaFecha(request.getBecaFecha())
                .becaUserId(request.getBecaUserId())
                .build();
    }

    public ChequeraSerieResponse toResponse(ChequeraSerie domain) {
        if (domain == null) return null;
        return ChequeraSerieResponse.builder()
                .chequeraId(domain.getChequeraId())
                .facultadId(domain.getFacultadId())
                .tipoChequeraId(domain.getTipoChequeraId())
                .chequeraSerieId(domain.getChequeraSerieId())
                .personaId(domain.getPersonaId())
                .documentoId(domain.getDocumentoId())
                .lectivoId(domain.getLectivoId())
                .arancelTipoId(domain.getArancelTipoId())
                .arancelTipo(domain.getArancelTipo())
                .domicilio(toDomicilioResponse(domain.getDomicilio()))
                .facultad(domain.getFacultad())
                .lectivo(toLectivoResponse(domain.getLectivo()))
                .persona(domain.getPersona())
                .tipoChequera(domain.getTipoChequera())
                .geografica(domain.getGeografica())
                .cursoId(domain.getCursoId())
                .asentado(domain.getAsentado())
                .geograficaId(domain.getGeograficaId())
                .fecha(domain.getFecha())
                .cuotasPagadas(domain.getCuotasPagadas())
                .observaciones(domain.getObservaciones())
                .alternativaId(domain.getAlternativaId())
                .algoPagado(domain.getAlgoPagado())
                .tipoImpresionId(domain.getTipoImpresionId())
                .flagPayperTic(domain.getFlagPayperTic())
                .usuarioId(domain.getUsuarioId())
                .enviado(domain.getEnviado())
                .retenida(domain.getRetenida())
                .version(domain.getVersion())
                .hpum(domain.getHpum())
                .becaPorcentaje(domain.getBecaPorcentaje())
                .becaResolucion(domain.getBecaResolucion())
                .becaFecha(domain.getBecaFecha())
                .becaUserId(domain.getBecaUserId())
                .cuotasDeuda(domain.getCuotasDeuda())
                .importeDeuda(domain.getImporteDeuda())
                .ultimoEnvio(domain.getUltimoEnvio())
                .build();
    }

    public ChequeraSerieResumenResponse toResponse(ChequeraSerieResumen resumen) {
        if (resumen == null) {
            return null;
        }
        return new ChequeraSerieResumenResponse(
                resumen.chequeraId(),
                resumen.facultadId(),
                resumen.tipoChequeraId(),
                resumen.chequeraSerieId(),
                resumen.personaId(),
                resumen.documentoId(),
                resumen.lectivoId(),
                resumen.alternativaId(),
                resumen.facultadNombre(),
                resumen.tipoChequeraNombre(),
                resumen.arancelTipoDescripcion(),
                resumen.geograficaNombre(),
                resumen.lectivoNombre(),
                resumen.personaNombre(),
                resumen.baja(),
                resumen.bajaFecha(),
                resumen.cuotasDeuda(),
                resumen.importeDeuda());
    }

    public FacultadSedeChequeraResponse toResumenLectivoResponse(FacultadSedeChequera domain) {
        if (domain == null) return null;
        return new FacultadSedeChequeraResponse(domain.getFacultadId(), domain.getFacultad(),
                domain.getGeograficaId(), domain.getGeografica(), domain.getCantidad());
    }

    private ChequeraSerieDomicilioResponse toDomicilioResponse(ChequeraSerieDomicilio domain) {
        if (domain == null) return null;
        return ChequeraSerieDomicilioResponse.builder()
                .domicilioId(domain.getDomicilioId())
                .personaId(domain.getPersonaId())
                .documentoId(domain.getDocumentoId())
                .fecha(domain.getFecha())
                .calle(domain.getCalle())
                .puerta(domain.getPuerta())
                .piso(domain.getPiso())
                .dpto(domain.getDpto())
                .telefono(domain.getTelefono())
                .movil(domain.getMovil())
                .observaciones(domain.getObservaciones())
                .codigoPostal(domain.getCodigoPostal())
                .facultadId(domain.getFacultadId())
                .provinciaId(domain.getProvinciaId())
                .localidadId(domain.getLocalidadId())
                .emailPersonal(domain.getEmailPersonal())
                .emailInstitucional(domain.getEmailInstitucional())
                .laboral(domain.getLaboral())
                .emailPagador(domain.getEmailPagador())
                .build();
    }

    private ChequeraSerieLectivoResponse toLectivoResponse(ChequeraSerieLectivoDatos domain) {
        if (domain == null) return null;
        return ChequeraSerieLectivoResponse.builder()
                .lectivoId(domain.getLectivoId())
                .nombre(domain.getNombre())
                .fechaInicio(domain.getFechaInicio())
                .fechaFinal(domain.getFechaFinal())
                .build();
    }
}
