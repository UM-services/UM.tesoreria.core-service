package um.tesoreria.core.hexagonal.cobranza.payPerTic.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.application.exception.PayPerTicException;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.model.PayPerTic;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.ports.in.PayPerTicUseCase;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.ports.out.PayPerTicRepository;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class PayPerTicService implements PayPerTicUseCase {

    private final PayPerTicRepository repository;

    @Override
    public List<PayPerTic> findAllByPeriodo(OffsetDateTime desde, OffsetDateTime hasta) {
        return repository.findAllByPaymentdateBetween(desde, hasta);
    }

    @Override
    public PayPerTic findByPayperticId(String payperticId) {
        return repository.findByPayperticId(payperticId)
                .orElseThrow(() -> new PayPerTicException(payperticId));
    }

    @Override
    public PayPerTic update(PayPerTic newPaypertic, String payperticId) {
        return repository.findByPayperticId(payperticId).map(paypertic -> {
            paypertic.setExternaltransactionId(newPaypertic.getExternaltransactionId());
            paypertic.setConceptId(newPaypertic.getConceptId());
            paypertic.setConceptdescription(newPaypertic.getConceptdescription());
            paypertic.setPayername(newPaypertic.getPayername());
            paypertic.setPayeremail(newPaypertic.getPayeremail());
            paypertic.setPayernumberId(newPaypertic.getPayernumberId());
            paypertic.setUploaddate(newPaypertic.getUploaddate());
            paypertic.setDuedate(newPaypertic.getDuedate());
            paypertic.setPaymentdate(newPaypertic.getPaymentdate());
            paypertic.setAccreditationdate(newPaypertic.getAccreditationdate());
            paypertic.setAmount(newPaypertic.getAmount());
            paypertic.setArancelrecaudacion(newPaypertic.getArancelrecaudacion());
            paypertic.setIvaservicio(newPaypertic.getIvaservicio());
            paypertic.setCostomediopago(newPaypertic.getCostomediopago());
            paypertic.setCostofinanciacion(newPaypertic.getCostofinanciacion());
            paypertic.setOtroscostos(newPaypertic.getOtroscostos());
            paypertic.setImpuestosrefacturacion(newPaypertic.getImpuestosrefacturacion());
            paypertic.setTotalfactura(newPaypertic.getTotalfactura());
            paypertic.setSheet(newPaypertic.getSheet());
            paypertic.setImportado(newPaypertic.getImportado());
            repository.save(paypertic);
            log.debug("PayperTIC -> " + paypertic);
            return paypertic;
        }).orElseThrow(() -> new PayPerTicException(payperticId));
    }

    @Override
    @Transactional
    public List<PayPerTic> saveAll(List<PayPerTic> pagos) {
        return repository.saveAll(pagos);
    }

    @Override
    public List<PayPerTic> findPendientesByPeriodo(OffsetDateTime desde, OffsetDateTime hasta) {
        return repository.findAllByPaymentdateBetween(desde, hasta).stream()
                .filter(pago -> pago.getImportado() == null || pago.getImportado() == 0)
                .toList();
    }

    @Override
    public void marcarImportado(String payperticId) {
        PayPerTic pago = repository.findById(payperticId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe la rendición PayPerTIC " + payperticId));
        pago.setImportado((byte) 1);
        repository.save(pago);
    }

}
