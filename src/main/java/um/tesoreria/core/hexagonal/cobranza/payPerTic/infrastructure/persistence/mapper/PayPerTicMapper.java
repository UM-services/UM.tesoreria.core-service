package um.tesoreria.core.hexagonal.cobranza.payPerTic.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.model.CuotaDeudaPayPerTic;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.model.PayPerTic;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.infrastructure.persistence.entity.CuotaDeudaPayPerTicEntity;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.infrastructure.persistence.entity.PayPerTicEntity;

@Component
public class PayPerTicMapper {

    public PayPerTic toDomain(PayPerTicEntity entity) {
        return PayPerTic.builder().payperticId(entity.getPayperticId())
                .externaltransactionId(entity.getExternaltransactionId()).conceptId(entity.getConceptId())
                .conceptdescription(entity.getConceptdescription()).payername(entity.getPayername())
                .payeremail(entity.getPayeremail()).payernumberId(entity.getPayernumberId())
                .uploaddate(entity.getUploaddate()).duedate(entity.getDuedate())
                .paymentdate(entity.getPaymentdate()).accreditationdate(entity.getAccreditationdate())
                .amount(entity.getAmount()).arancelrecaudacion(entity.getArancelrecaudacion())
                .ivaservicio(entity.getIvaservicio()).costomediopago(entity.getCostomediopago())
                .costofinanciacion(entity.getCostofinanciacion()).otroscostos(entity.getOtroscostos())
                .impuestosrefacturacion(entity.getImpuestosrefacturacion()).totalfactura(entity.getTotalfactura())
                .sheet(entity.getSheet()).importado(entity.getImportado()).created(entity.getCreated())
                .updated(entity.getUpdated()).build();
    }

    public PayPerTicEntity toEntity(PayPerTic domain) {
        return PayPerTicEntity.builder().payperticId(domain.getPayperticId())
                .externaltransactionId(domain.getExternaltransactionId()).conceptId(domain.getConceptId())
                .conceptdescription(domain.getConceptdescription()).payername(domain.getPayername())
                .payeremail(domain.getPayeremail()).payernumberId(domain.getPayernumberId())
                .uploaddate(domain.getUploaddate()).duedate(domain.getDuedate())
                .paymentdate(domain.getPaymentdate()).accreditationdate(domain.getAccreditationdate())
                .amount(domain.getAmount()).arancelrecaudacion(domain.getArancelrecaudacion())
                .ivaservicio(domain.getIvaservicio()).costomediopago(domain.getCostomediopago())
                .costofinanciacion(domain.getCostofinanciacion()).otroscostos(domain.getOtroscostos())
                .impuestosrefacturacion(domain.getImpuestosrefacturacion()).totalfactura(domain.getTotalfactura())
                .sheet(domain.getSheet()).importado(domain.getImportado()).build();
    }

    public CuotaDeudaPayPerTic toDomain(CuotaDeudaPayPerTicEntity entity) {
        return CuotaDeudaPayPerTic.builder().chequeraCuotaId(entity.getChequeraCuotaId())
                .facultadId(entity.getFacultadId()).tipoChequeraId(entity.getTipoChequeraId())
                .chequeraSerieId(entity.getChequeraSerieId()).productoId(entity.getProductoId())
                .alternativaId(entity.getAlternativaId()).cuotaId(entity.getCuotaId())
                .mes(entity.getMes()).anho(entity.getAnho()).vencimiento1(entity.getVencimiento1())
                .importe1(entity.getImporte1()).importe1Original(entity.getImporte1Original())
                .vencimiento2(entity.getVencimiento2()).importe2(entity.getImporte2())
                .importe2Original(entity.getImporte2Original()).vencimiento3(entity.getVencimiento3())
                .importe3(entity.getImporte3()).importe3Original(entity.getImporte3Original())
                .codigoBarras(entity.getCodigoBarras()).i2Of5(entity.getI2Of5()).pagado(entity.getPagado())
                .baja(entity.getBaja()).manual(entity.getManual()).tramoId(entity.getTramoId()).build();
    }

}
