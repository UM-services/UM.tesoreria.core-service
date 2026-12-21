package um.tesoreria.core.hexagonal.chequera.producto.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.producto.domain.model.ProductoTipoChequera;
import um.tesoreria.core.hexagonal.chequera.producto.domain.ports.out.ProductoTipoChequeraRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FindAllProductoTipoChequeraByTipoChequeraUseCaseImplTest {

    @Mock
    private ProductoTipoChequeraRepository repository;

    @Test
    void delegaLaConsultaPorFacultadLectivoYTipoDeChequera() {
        var useCase = new FindAllProductoTipoChequeraByTipoChequeraUseCaseImpl(repository);
        var esperado = ProductoTipoChequera.builder()
                .lectivototalId(14103L).productoId(1).nombre("PreUniversitario")
                .facultadId(1).lectivoId(37).tipochequeraId(1).build();
        when(repository.findAllByFacultadIdAndLectivoIdAndTipochequeraId(1, 37, 1))
                .thenReturn(List.of(esperado));

        assertThat(useCase.findAllByTipoChequera(1, 37, 1)).containsExactly(esperado);
    }

}
