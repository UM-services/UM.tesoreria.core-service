package um.tesoreria.core.hexagonal.chequera.tipoChequeraMercadoPagoCreditCard.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.tipoChequeraMercadoPagoCreditCard.application.exception.TipoChequeraMercadoPagoCreditCardException;
import um.tesoreria.core.hexagonal.chequera.tipoChequeraMercadoPagoCreditCard.domain.model.TipoChequeraMercadoPagoCreditCard;
import um.tesoreria.core.hexagonal.chequera.tipoChequeraMercadoPagoCreditCard.domain.ports.out.TipoChequeraMercadoPagoCreditCardRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TipoChequeraMercadoPagoCreditCardServiceTest {

    @Mock
    TipoChequeraMercadoPagoCreditCardRepository repository;

    @Test
    void persisteConNuevoIdYBajaSinError() {
        UUID id = UUID.randomUUID();
        when(repository.findByTipoChequeraIdAndAlternativaId(1, 2)).thenReturn(Optional.empty());
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(repository.findAllByActive((byte) 1)).thenReturn(List.of(
                TipoChequeraMercadoPagoCreditCard.builder().id(id).build()));

        var service = new TipoChequeraMercadoPagoCreditCardService(repository);
        assertThat(service.persist(1, 2, 3)).isEqualTo("Ok");
        assertThat(service.findAllActivos()).hasSize(1);
        assertThat(service.baja(1, 2)).isEqualTo("Sin Tipo Chequera");
    }

    @Test
    void uniqueInexistenteLanzaElErrorDelSlice() {
        when(repository.findByTipoChequeraIdAndAlternativaId(1, 2)).thenReturn(Optional.empty());
        assertThat(org.assertj.core.api.Assertions.catchThrowable(() ->
                new TipoChequeraMercadoPagoCreditCardService(repository).findByUnique(1, 2)))
                .isInstanceOf(TipoChequeraMercadoPagoCreditCardException.class);
    }
}
