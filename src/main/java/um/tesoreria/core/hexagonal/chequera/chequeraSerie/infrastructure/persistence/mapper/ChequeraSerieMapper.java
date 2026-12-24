package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieEstadoUsuario;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieFacultad;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSeriePersona;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieTipoChequera;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity.ChequeraSerieEntity;

import java.math.BigDecimal;

@Component
public class ChequeraSerieMapper {

    public ChequeraSerie toDomainModel(ChequeraSerieEntity entity) {
        if (entity == null) return null;
        ChequeraSerie domain = ChequeraSerie.builder()
                .chequeraId(entity.getChequeraId())
                .facultadId(entity.getFacultadId())
                .tipoChequeraId(entity.getTipoChequeraId())
                .chequeraSerieId(entity.getChequeraSerieId())
                .personaId(entity.getPersonaId())
                .documentoId(entity.getDocumentoId())
                .lectivoId(entity.getLectivoId())
                .arancelTipoId(entity.getArancelTipoId())
                .cursoId(entity.getCursoId())
                .asentado(entity.getAsentado())
                .geograficaId(entity.getGeograficaId())
                .fecha(entity.getFecha())
                .cuotasPagadas(entity.getCuotasPagadas())
                .observaciones(entity.getObservaciones())
                .alternativaId(entity.getAlternativaId())
                .algoPagado(entity.getAlgoPagado())
                .tipoImpresionId(entity.getTipoImpresionId())
                .flagPayperTic(entity.getFlagPayperTic() != null ? entity.getFlagPayperTic() : (byte) 0)
                .usuarioId(entity.getUsuarioId())
                .enviado(entity.getEnviado() != null ? entity.getEnviado() : (byte) 0)
                .retenida(entity.getRetenida() != null ? entity.getRetenida() : (byte) 0)
                .version(entity.getVersion())
                .hpum(entity.getHpum() != null ? entity.getHpum() : (byte) 0)
                .becaPorcentaje(entity.getBecaPorcentaje() != null ? entity.getBecaPorcentaje() : BigDecimal.ZERO)
                .becaResolucion(entity.getBecaResolucion())
                .becaFecha(entity.getBecaFecha())
                .becaUserId(entity.getBecaUserId())
                .cuotasDeuda(entity.getCuotasDeuda())
                .importeDeuda(entity.getImporteDeuda() != null ? entity.getImporteDeuda() : BigDecimal.ZERO)
                .ultimoEnvio(entity.getUltimoEnvio())
                .build();
        domain.setAudit(entity.getCreated(), entity.getUpdated());
        return domain;
    }

    public ChequeraSerie toDomainFromEstadoUsuario(ChequeraSerieEstadoUsuario row) {
        if (row == null) return null;
        return ChequeraSerie.builder()
                .chequeraId(row.getChequeraId())
                .facultadId(row.getFacultadId())
                .tipoChequeraId(row.getTipoChequeraId())
                .chequeraSerieId(row.getChequeraSerieId())
                .personaId(row.getPersonaId())
                .documentoId(row.getDocumentoId())
                .lectivoId(row.getLectivoId())
                .geograficaId(row.getGeograficaId())
                .alternativaId(row.getAlternativaId())
                .becaPorcentaje(row.getBecaPorcentaje() != null ? row.getBecaPorcentaje() : BigDecimal.ZERO)
                .hpum(row.getHpum() != null ? row.getHpum() : (byte) 0)
                .asentado(row.getAsentado())
                .enviado(row.getEnviado())
                .retenida(row.getRetenida())
                .facultad(row.getFacultadNombre() == null ? null : ChequeraSerieFacultad.builder()
                        .nombre(row.getFacultadNombre()).build())
                .tipoChequera(row.getTipoChequeraNombre() == null ? null : ChequeraSerieTipoChequera.builder()
                        .nombre(row.getTipoChequeraNombre()).build())
                .persona(row.getPersonaApellido() == null && row.getPersonaNombre() == null ? null
                        : ChequeraSeriePersona.builder()
                        .apellido(row.getPersonaApellido())
                        .nombre(row.getPersonaNombre()).build())
                .build();
    }

    public ChequeraSerie toEstadoUsuarioDomain(ChequeraSerieEntity entity) {
        if (entity == null) return null;
        return ChequeraSerie.builder()
                .chequeraId(entity.getChequeraId())
                .facultadId(entity.getFacultadId())
                .tipoChequeraId(entity.getTipoChequeraId())
                .chequeraSerieId(entity.getChequeraSerieId())
                .personaId(entity.getPersonaId())
                .documentoId(entity.getDocumentoId())
                .lectivoId(entity.getLectivoId())
                .geograficaId(entity.getGeograficaId())
                .alternativaId(entity.getAlternativaId())
                .becaPorcentaje(entity.getBecaPorcentaje() != null ? entity.getBecaPorcentaje() : BigDecimal.ZERO)
                .hpum(entity.getHpum() != null ? entity.getHpum() : (byte) 0)
                .asentado(entity.getAsentado())
                .enviado(entity.getEnviado())
                .retenida(entity.getRetenida())
                .build();
    }

    public ChequeraSerieEntity toEntity(ChequeraSerie domain) {
        if (domain == null) return null;
        ChequeraSerieEntity.ChequeraSerieEntityBuilder builder = ChequeraSerieEntity.builder()
                .chequeraId(domain.getChequeraId())
                .facultadId(domain.getFacultadId())
                .tipoChequeraId(domain.getTipoChequeraId())
                .chequeraSerieId(domain.getChequeraSerieId())
                .personaId(domain.getPersonaId())
                .documentoId(domain.getDocumentoId())
                .lectivoId(domain.getLectivoId())
                .arancelTipoId(domain.getArancelTipoId())
                .cursoId(domain.getCursoId())
                .asentado(domain.getAsentado())
                .geograficaId(domain.getGeograficaId())
                .fecha(domain.getFecha())
                .cuotasPagadas(domain.getCuotasPagadas())
                .observaciones(domain.getObservaciones())
                .alternativaId(domain.getAlternativaId())
                .algoPagado(domain.getAlgoPagado())
                .tipoImpresionId(domain.getTipoImpresionId())
                .usuarioId(domain.getUsuarioId())
                .version(domain.getVersion())
                .becaResolucion(domain.getBecaResolucion())
                .becaFecha(domain.getBecaFecha())
                .becaUserId(domain.getBecaUserId())
                .ultimoEnvio(domain.getUltimoEnvio());

        if (domain.getFlagPayperTic() != null) builder.flagPayperTic(domain.getFlagPayperTic());
        if (domain.getEnviado() != null) builder.enviado(domain.getEnviado());
        if (domain.getRetenida() != null) builder.retenida(domain.getRetenida());
        if (domain.getHpum() != null) builder.hpum(domain.getHpum());
        if (domain.getBecaPorcentaje() != null) builder.becaPorcentaje(domain.getBecaPorcentaje());
        builder.cuotasDeuda(domain.getCuotasDeuda());
        if (domain.getImporteDeuda() != null) builder.importeDeuda(domain.getImporteDeuda());

        return builder.build();
    }
}
