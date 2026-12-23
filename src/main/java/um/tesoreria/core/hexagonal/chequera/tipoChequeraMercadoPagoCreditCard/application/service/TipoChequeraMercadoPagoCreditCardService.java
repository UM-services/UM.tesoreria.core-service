package um.tesoreria.core.hexagonal.chequera.tipoChequeraMercadoPagoCreditCard.application.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.tipoChequeraMercadoPagoCreditCard.application.exception.TipoChequeraMercadoPagoCreditCardException;
import um.tesoreria.core.hexagonal.chequera.tipoChequeraMercadoPagoCreditCard.domain.model.TipoChequeraMercadoPagoCreditCard;
import um.tesoreria.core.hexagonal.chequera.tipoChequeraMercadoPagoCreditCard.domain.ports.out.TipoChequeraMercadoPagoCreditCardRepository;

import java.util.List;
import java.util.UUID;

@Service
@Slf4j
public class TipoChequeraMercadoPagoCreditCardService {

    private final TipoChequeraMercadoPagoCreditCardRepository repository;

    public TipoChequeraMercadoPagoCreditCardService(TipoChequeraMercadoPagoCreditCardRepository repository) {
        this.repository = repository;
    }

    public List<TipoChequeraMercadoPagoCreditCard> findAllActivos() {
        return repository.findAllByActive((byte) 1);
    }

    public TipoChequeraMercadoPagoCreditCard findByUnique(Integer tipoChequeraId, Integer alternativaId) {
        return repository.findByTipoChequeraIdAndAlternativaId(tipoChequeraId, alternativaId)
                .orElseThrow(() -> new TipoChequeraMercadoPagoCreditCardException(tipoChequeraId, alternativaId));
    }

    public String persist(Integer tipoChequeraId, Integer alternativaId, Integer cuotas) {
        UUID id;
        try {
            id = findByUnique(tipoChequeraId, alternativaId).getId();
        } catch (TipoChequeraMercadoPagoCreditCardException e) {
            id = UUID.randomUUID();
        }
        repository.save(TipoChequeraMercadoPagoCreditCard.builder()
                .id(id)
                .tipoChequeraId(tipoChequeraId)
                .alternativaId(alternativaId)
                .installments(cuotas)
                .defaultInstallments(cuotas)
                .active((byte) 1)
                .build());
        return "Ok";
    }

    public String baja(Integer tipoChequeraId, Integer alternativaId) {
        try {
            var card = findByUnique(tipoChequeraId, alternativaId);
            card.setActive((byte) 0);
            repository.save(card);
            return "Ok";
        } catch (TipoChequeraMercadoPagoCreditCardException e) {
            return "Sin Tipo Chequera";
        }
    }

    public String bajaId(UUID id) {
        try {
            var card = repository.findById(id).orElse(null);
            if (card != null) {
                card.setActive((byte) 0);
                repository.save(card);
                return "Ok";
            }
        } catch (TipoChequeraMercadoPagoCreditCardException e) {
            log.debug("Sin Registro -> {}", e.getMessage());
        }
        return "Sin Tipo Chequera";
    }
}
