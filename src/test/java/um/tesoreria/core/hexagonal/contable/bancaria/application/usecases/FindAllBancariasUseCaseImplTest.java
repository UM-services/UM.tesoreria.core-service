package um.tesoreria.core.hexagonal.contable.bancaria.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.contable.bancaria.domain.model.Bancaria;
import um.tesoreria.core.hexagonal.contable.bancaria.domain.ports.out.BancariaRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FindAllBancariasUseCaseImplTest {

    @Mock BancariaRepository repository;

    @Test
    void devuelveTodasLasCuentas() {
        Bancaria una = Bancaria.builder().bancariaId(1L).build();
        Bancaria dos = Bancaria.builder().bancariaId(2L).build();
        when(repository.findAll()).thenReturn(List.of(una, dos));

        assertThat(new FindAllBancariasUseCaseImpl(repository).findAll()).containsExactly(una, dos);
    }
}
