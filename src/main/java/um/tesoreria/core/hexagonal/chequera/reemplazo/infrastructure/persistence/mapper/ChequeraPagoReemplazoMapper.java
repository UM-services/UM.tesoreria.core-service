package um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraPagoReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.persistence.entity.ChequeraPagoReemplazoEntity;

@Component
public class ChequeraPagoReemplazoMapper {
    public ChequeraPagoReemplazo toDomain(ChequeraPagoReemplazoEntity e) {
        if (e == null) return null;
        return ChequeraPagoReemplazo.builder()
                .chequeraPagoReemplazoId(e.getChequeraPagoReemplazoId()).facultadId(e.getFacultadId())
                .tipoChequeraId(e.getTipoChequeraId()).chequeraSerieId(e.getChequeraSerieId())
                .productoId(e.getProductoId()).alternativaId(e.getAlternativaId()).cuotaId(e.getCuotaId())
                .orden(e.getOrden()).mes(e.getMes()).anho(e.getAnho()).fecha(e.getFecha()).acreditacion(e.getAcreditacion())
                .importe(e.getImporte()).path(e.getPath()).archivo(e.getArchivo()).observaciones(e.getObservaciones())
                .archivoBancoId(e.getArchivoBancoId()).archivoBancoIdAcreditacion(e.getArchivoBancoIdAcreditacion())
                .verificador(e.getVerificador()).tipoPagoId(e.getTipoPagoId()).build();
    }
    public ChequeraPagoReemplazoEntity toEntity(ChequeraPagoReemplazo d) {
        if (d == null) return null;
        return ChequeraPagoReemplazoEntity.builder()
                .chequeraPagoReemplazoId(d.getChequeraPagoReemplazoId()).facultadId(d.getFacultadId())
                .tipoChequeraId(d.getTipoChequeraId()).chequeraSerieId(d.getChequeraSerieId())
                .productoId(d.getProductoId()).alternativaId(d.getAlternativaId()).cuotaId(d.getCuotaId())
                .orden(d.getOrden()).mes(d.getMes()).anho(d.getAnho()).fecha(d.getFecha()).acreditacion(d.getAcreditacion())
                .importe(d.getImporte()).path(d.getPath()).archivo(d.getArchivo()).observaciones(d.getObservaciones())
                .archivoBancoId(d.getArchivoBancoId()).archivoBancoIdAcreditacion(d.getArchivoBancoIdAcreditacion())
                .verificador(d.getVerificador()).tipoPagoId(d.getTipoPagoId()).build();
    }
}
