package um.tesoreria.core.hexagonal.chequera.chequera.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraCuotaData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraCuotaDetalleData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraCuotaPagoData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraPagoData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraSerieDetalleData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraStatusData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.MercadoPagoContextData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.SpoterDataData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.SpoterDataResultData;
import um.tesoreria.core.hexagonal.chequera.chequera.infrastructure.web.dto.ArancelTipoDto;
import um.tesoreria.core.hexagonal.chequera.chequera.infrastructure.web.dto.ChequeraCuotaDto;
import um.tesoreria.core.hexagonal.chequera.chequera.infrastructure.web.dto.ChequeraCuotaPagosDto;
import um.tesoreria.core.hexagonal.chequera.chequera.infrastructure.web.dto.ChequeraDetailDto;
import um.tesoreria.core.hexagonal.chequera.chequera.infrastructure.web.dto.ChequeraPagoDto;
import um.tesoreria.core.hexagonal.chequera.chequera.infrastructure.web.dto.ChequeraSerieDto;
import um.tesoreria.core.hexagonal.chequera.chequera.infrastructure.web.dto.DomicilioDto;
import um.tesoreria.core.hexagonal.chequera.chequera.infrastructure.web.dto.FacultadDto;
import um.tesoreria.core.hexagonal.chequera.chequera.infrastructure.web.dto.GeograficaDto;
import um.tesoreria.core.hexagonal.chequera.chequera.infrastructure.web.dto.LectivoDto;
import um.tesoreria.core.hexagonal.chequera.chequera.infrastructure.web.dto.MercadoPagoContextDto;
import um.tesoreria.core.hexagonal.chequera.chequera.infrastructure.web.dto.PersonaDto;
import um.tesoreria.core.hexagonal.chequera.chequera.infrastructure.web.dto.PreuniversitarioData;
import um.tesoreria.core.hexagonal.chequera.chequera.infrastructure.web.dto.ProductoDto;
import um.tesoreria.core.hexagonal.chequera.chequera.infrastructure.web.dto.SpoterDataDto;
import um.tesoreria.core.hexagonal.chequera.chequera.infrastructure.web.dto.SpoterDataResponse;
import um.tesoreria.core.hexagonal.chequera.chequera.infrastructure.web.dto.TipoChequeraDto;

import java.util.List;

@Component
public class ChequeraDtoMapper {

    public ChequeraSerieDto toSerieDto(ChequeraSerieDetalleData data) {
        if (data == null) {
            return null;
        }
        var serie = data.getSerie();
        var facultad = data.getFacultad();
        var tipoChequera = data.getTipoChequera();
        var persona = data.getPersona();
        var domicilio = data.getDomicilio();
        var lectivo = data.getLectivo();
        var arancelTipo = data.getArancelTipo();
        var geografica = data.getGeografica();
        List<ChequeraCuotaDto> cuotas = data.getCuotas() == null ? List.of()
                : data.getCuotas().stream().map(this::toCuotaDto).toList();
        return ChequeraSerieDto.builder()
                .chequeraSerieId(serie.getChequeraSerieId())
                .fecha(serie.getFecha())
                .observaciones(serie.getObservaciones() == null ? "" : serie.getObservaciones())
                .alternativaId(serie.getAlternativaId() == null ? 0 : serie.getAlternativaId())
                .facultad(facultad == null ? new FacultadDto()
                        : new FacultadDto(facultad.getFacultadId() == null ? 0 : facultad.getFacultadId(),
                        facultad.getNombre() == null ? "" : facultad.getNombre()))
                .tipoChequera(tipoChequera == null ? new TipoChequeraDto()
                        : new TipoChequeraDto(tipoChequera.getNombre() == null ? "" : tipoChequera.getNombre()))
                .persona(persona == null ? new PersonaDto()
                        : PersonaDto.builder()
                        .personaId(persona.getPersonaId())
                        .documentoId(persona.getDocumentoId())
                        .apellido(persona.getApellido() == null ? "" : persona.getApellido())
                        .nombre(persona.getNombre() == null ? "" : persona.getNombre())
                        .build())
                .mails(domicilio == null ? new DomicilioDto()
                        : DomicilioDto.builder()
                        .emailPersonal(domicilio.getEmailPersonal() == null ? "" : domicilio.getEmailPersonal())
                        .emailInstitucional(domicilio.getEmailInstitucional() == null ? ""
                                : domicilio.getEmailInstitucional())
                        .build())
                .lectivo(lectivo == null ? new LectivoDto()
                        : new LectivoDto(lectivo.getNombre() == null ? "" : lectivo.getNombre(),
                        lectivo.getFechaInicio(), lectivo.getFechaFinal()))
                .arancelTipo(arancelTipo == null ? new ArancelTipoDto()
                        : new ArancelTipoDto(arancelTipo.getDescripcion() == null ? ""
                        : arancelTipo.getDescripcion()))
                .geografica(geografica == null ? new GeograficaDto()
                        : new GeograficaDto(geografica.getNombre() == null ? "" : geografica.getNombre()))
                .chequeraCuotas(cuotas)
                .build();
    }

    public ChequeraCuotaDto toCuotaDto(ChequeraCuotaDetalleData data) {
        ChequeraCuotaData cuota = data.getCuota();
        return new ChequeraCuotaDto(
                cuota.getChequeraCuotaId() == null ? 0 : cuota.getChequeraCuotaId(),
                cuota.getCuotaId() == null ? 0 : cuota.getCuotaId(),
                cuota.getMes() == null ? 0 : cuota.getMes(),
                cuota.getAnho() == null ? 0 : cuota.getAnho(),
                cuota.getVencimiento1(), cuota.getImporte1(),
                cuota.getVencimiento2(), cuota.getImporte2(),
                cuota.getVencimiento3(), cuota.getImporte3(),
                cuota.getPagado() == null ? 0 : cuota.getPagado(),
                new ProductoDto(data.getProductoNombre() == null ? "" : data.getProductoNombre()),
                data.getPagos() == null ? List.of() : data.getPagos().stream().map(this::toPagoDto).toList(),
                data.getMercadoPagoContext() == null ? null
                        : toMercadoPagoContextDto(data.getMercadoPagoContext()));
    }

    public ChequeraPagoDto toPagoDto(ChequeraPagoData data) {
        if (data == null) {
            return null;
        }
        return ChequeraPagoDto.builder()
                .chequeraPagoId(data.getChequeraPagoId())
                .chequeraCuotaId(data.getChequeraCuotaId())
                .facultadId(data.getFacultadId())
                .tipoChequeraId(data.getTipoChequeraId())
                .chequeraSerieId(data.getChequeraSerieId())
                .productoId(data.getProductoId())
                .alternativaId(data.getAlternativaId())
                .cuotaId(data.getCuotaId())
                .orden(data.getOrden())
                .mes(data.getMes())
                .anho(data.getAnho())
                .fecha(data.getFecha())
                .acreditacion(data.getAcreditacion())
                .importe(data.getImporte())
                .path(data.getPath())
                .archivo(data.getArchivo())
                .observaciones(data.getObservaciones())
                .archivoBancoId(data.getArchivoBancoId())
                .archivoBancoIdAcreditacion(data.getArchivoBancoIdAcreditacion())
                .verificador(data.getVerificador())
                .tipoPagoId(data.getTipoPagoId())
                .idMercadoPago(data.getIdMercadoPago())
                .tipoPago(data.getTipoPago())
                .build();
    }

    public MercadoPagoContextDto toMercadoPagoContextDto(MercadoPagoContextData data) {
        if (data == null) {
            return null;
        }
        return MercadoPagoContextDto.builder()
                .mercadoPagoContextId(data.getMercadoPagoContextId())
                .chequeraCuotaId(data.getChequeraCuotaId())
                .initPoint(data.getInitPoint())
                .fechaVencimiento(data.getFechaVencimiento())
                .importe(data.getImporte() == null ? java.math.BigDecimal.ZERO : data.getImporte())
                .preferenceId(data.getPreferenceId())
                .preference(data.getPreference())
                .activo(data.getActivo() == null ? 0 : data.getActivo())
                .status(data.getStatus())
                .build();
    }

    public ChequeraCuotaPagosDto toCuotaPagosDto(ChequeraCuotaPagoData data) {
        return ChequeraCuotaPagosDto.builder()
                .chequeraCuotaId(data.getChequeraCuotaId())
                .chequeraId(data.getChequeraId())
                .facultadId(data.getFacultadId())
                .tipoChequeraId(data.getTipoChequeraId())
                .chequeraSerieId(data.getChequeraSerieId())
                .productoId(data.getProductoId())
                .alternativaId(data.getAlternativaId())
                .cuotaId(data.getCuotaId())
                .mes(data.getMes())
                .anho(data.getAnho())
                .arancelTipoId(data.getArancelTipoId())
                .vencimiento1(data.getVencimiento1())
                .importe1(data.getImporte1())
                .importe1Original(data.getImporte1Original())
                .vencimiento2(data.getVencimiento2())
                .importe2(data.getImporte2())
                .importe2Original(data.getImporte2Original())
                .vencimiento3(data.getVencimiento3())
                .importe3(data.getImporte3())
                .importe3Original(data.getImporte3Original())
                .codigoBarras(data.getCodigoBarras())
                .i2Of5(data.getI2Of5())
                .pagado(data.getPagado())
                .baja(data.getBaja())
                .manual(data.getManual())
                .compensada(data.getCompensada())
                .tramoId(data.getTramoId())
                .producto(data.getProducto())
                .chequeraPagos(data.getPagos() == null ? List.of()
                        : data.getPagos().stream().map(this::toPagoDto).toList())
                .build();
    }

    public ChequeraDetailDto toDetailDto(ChequeraStatusData data) {
        var persona = data.getPersona();
        var lectivo = data.getLectivo();
        var facultad = data.getFacultad();
        return ChequeraDetailDto.builder()
                .persona(persona == null ? null : PersonaDto.builder()
                        .personaId(persona.getPersonaId())
                        .documentoId(persona.getDocumentoId())
                        .apellido(persona.getApellido() == null ? "" : persona.getApellido())
                        .nombre(persona.getNombre() == null ? "" : persona.getNombre())
                        .build())
                .lectivo(lectivo == null ? null : new LectivoDto(
                        lectivo.getNombre() == null ? "" : lectivo.getNombre(),
                        lectivo.getFechaInicio(), lectivo.getFechaFinal()))
                .facultad(facultad == null ? null : new FacultadDto(
                        facultad.getFacultadId() == null ? 0 : facultad.getFacultadId(),
                        facultad.getNombre() == null ? "" : facultad.getNombre()))
                .chequeraSeries(data.getChequeraSeries() == null ? List.of()
                        : data.getChequeraSeries().stream().map(this::toSerieDto).toList())
                .build();
    }

    public PreuniversitarioData toPreuniversitarioData(ChequeraSerieDetalleData data) {
        return new PreuniversitarioData(toSerieDto(data));
    }

    public SpoterDataResponse toSpoterDataResponse(SpoterDataResultData data) {
        return new SpoterDataResponse(data.getStatus(), data.getMessage(), data.getFacultadId(),
                data.getTipoChequeraId(), data.getChequeraSerieId(), toSerieDto(data.getChequeraSerie()));
    }

    public SpoterDataDto toSpoterDataDto(SpoterDataData data) {
        if (data == null) {
            return null;
        }
        return SpoterDataDto.builder()
                .spoterDataId(data.getSpoterDataId())
                .personaId(data.getPersonaId())
                .documentoId(data.getDocumentoId())
                .apellido(data.getApellido() == null ? "" : data.getApellido())
                .nombre(data.getNombre() == null ? "" : data.getNombre())
                .facultadId(data.getFacultadId())
                .geograficaId(data.getGeograficaId())
                .lectivoId(data.getLectivoId())
                .planId(data.getPlanId())
                .carreraId(data.getCarreraId())
                .emailPersonal(data.getEmailPersonal() == null ? "" : data.getEmailPersonal())
                .celular(data.getCelular() == null ? "" : data.getCelular())
                .status(data.getStatus())
                .message(data.getMessage() == null ? "" : data.getMessage())
                .tipoChequeraId(data.getTipoChequeraId())
                .chequeraSerieId(data.getChequeraSerieId())
                .alternativaId(data.getAlternativaId())
                .build();
    }

    public SpoterDataData toSpoterDataData(SpoterDataDto data) {
        if (data == null) {
            return null;
        }
        return SpoterDataData.builder()
                .spoterDataId(data.getSpoterDataId())
                .personaId(data.getPersonaId())
                .documentoId(data.getDocumentoId())
                .apellido(data.getApellido())
                .nombre(data.getNombre())
                .facultadId(data.getFacultadId())
                .geograficaId(data.getGeograficaId())
                .lectivoId(data.getLectivoId())
                .planId(data.getPlanId())
                .carreraId(data.getCarreraId())
                .emailPersonal(data.getEmailPersonal())
                .celular(data.getCelular())
                .status(data.getStatus())
                .message(data.getMessage())
                .tipoChequeraId(data.getTipoChequeraId())
                .chequeraSerieId(data.getChequeraSerieId())
                .alternativaId(data.getAlternativaId())
                .build();
    }

}
