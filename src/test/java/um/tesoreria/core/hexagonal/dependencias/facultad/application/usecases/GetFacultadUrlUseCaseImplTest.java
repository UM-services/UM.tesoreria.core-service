package um.tesoreria.core.hexagonal.dependencias.facultad.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.dependencias.facultad.application.exception.FacultadException;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.Facultad;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByIdUseCase;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetFacultadUrlUseCaseImplTest {

    @Mock
    private GetFacultadByIdUseCase getFacultadByIdUseCase;

    @Test
    void armaLaUrlConElPuertoConfiguradoYCon80PorDefecto() {
        when(getFacultadByIdUseCase.getById(1)).thenReturn(Optional.of(Facultad.builder()
                .facultadId(1).apiserver("facultad").apiport(8080L).build()));
        when(getFacultadByIdUseCase.getById(2)).thenReturn(Optional.of(Facultad.builder()
                .facultadId(2).apiserver("otra").build()));
        var useCase = new GetFacultadUrlUseCaseImpl(getFacultadByIdUseCase);

        assertThat(useCase.getBaseUrl(1)).isEqualTo("http://facultad:8080");
        assertThat(useCase.getBaseUrl(2)).isEqualTo("http://otra:80");
    }

    @Test
    void rechazaFacultadInexistenteOConfiguracionInvalida() {
        when(getFacultadByIdUseCase.getById(99)).thenReturn(Optional.empty());
        when(getFacultadByIdUseCase.getById(3)).thenReturn(Optional.of(Facultad.builder()
                .facultadId(3).apiserver("").build()));
        var useCase = new GetFacultadUrlUseCaseImpl(getFacultadByIdUseCase);

        assertThatThrownBy(() -> useCase.getBaseUrl(null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> useCase.getBaseUrl(99))
                .isInstanceOf(FacultadException.class).hasMessage("Cannot find Facultad 99");
        assertThatThrownBy(() -> useCase.getBaseUrl(3))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
