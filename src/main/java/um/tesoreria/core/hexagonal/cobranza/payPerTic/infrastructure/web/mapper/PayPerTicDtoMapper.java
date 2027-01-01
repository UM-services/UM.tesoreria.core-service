package um.tesoreria.core.hexagonal.cobranza.payPerTic.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.model.PayPerTic;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.infrastructure.web.dto.PayPerTicRequest;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.infrastructure.web.dto.PayPerTicResponse;

@Component
public class PayPerTicDtoMapper {

    public PayPerTic toDomain(PayPerTicRequest request) {
        return PayPerTic.builder()
                .payperticId(request.payperticId())
                .externaltransactionId(request.externaltransactionId())
                .conceptId(request.conceptId())
                .conceptdescription(request.conceptdescription())
                .payername(request.payername())
                .payeremail(request.payeremail())
                .payernumberId(request.payernumberId())
                .uploaddate(request.uploaddate())
                .duedate(request.duedate())
                .paymentdate(request.paymentdate())
                .accreditationdate(request.accreditationdate())
                .amount(request.amount())
                .arancelrecaudacion(request.arancelrecaudacion())
                .ivaservicio(request.ivaservicio())
                .costomediopago(request.costomediopago())
                .costofinanciacion(request.costofinanciacion())
                .otroscostos(request.otroscostos())
                .impuestosrefacturacion(request.impuestosrefacturacion())
                .totalfactura(request.totalfactura())
                .sheet(request.sheet())
                .importado(request.importado())
                .build();
    }

    public PayPerTicResponse toResponse(PayPerTic domain) {
        return new PayPerTicResponse(domain.getPayperticId(), domain.getExternaltransactionId(),
                domain.getConceptId(), domain.getConceptdescription(), domain.getPayername(),
                domain.getPayeremail(), domain.getPayernumberId(), domain.getUploaddate(), domain.getDuedate(),
                domain.getPaymentdate(), domain.getAccreditationdate(), domain.getAmount(),
                domain.getArancelrecaudacion(), domain.getIvaservicio(), domain.getCostomediopago(),
                domain.getCostofinanciacion(), domain.getOtroscostos(), domain.getImpuestosrefacturacion(),
                domain.getTotalfactura(), domain.getSheet(), domain.getImportado(), domain.getCreated(),
                domain.getUpdated());
    }

}
