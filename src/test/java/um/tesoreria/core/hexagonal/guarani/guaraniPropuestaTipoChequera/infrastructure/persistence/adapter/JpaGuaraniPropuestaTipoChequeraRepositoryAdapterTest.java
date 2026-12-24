package um.tesoreria.core.hexagonal.guarani.guaraniPropuestaTipoChequera.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequera;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraClase;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraGeografica;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.GetTipoChequeraByIdUseCase;
import um.tesoreria.core.hexagonal.guarani.guaraniPropuestaTipoChequera.infrastructure.persistence.entity.GuaraniPropuestaTipoChequeraEntity;
import um.tesoreria.core.hexagonal.guarani.guaraniPropuestaTipoChequera.infrastructure.persistence.mapper.GuaraniPropuestaTipoChequeraMapper;
import um.tesoreria.core.hexagonal.guarani.guaraniPropuestaTipoChequera.infrastructure.persistence.repository.JpaGuaraniPropuestaTipoChequeraRepository;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JpaGuaraniPropuestaTipoChequeraRepositoryAdapterTest {

    @Mock
    private JpaGuaraniPropuestaTipoChequeraRepository repository;
    @Mock
    private GetTipoChequeraByIdUseCase getTipoChequeraByIdUseCase;
    private final GuaraniPropuestaTipoChequeraMapper mapper = new GuaraniPropuestaTipoChequeraMapper();

    private JpaGuaraniPropuestaTipoChequeraRepositoryAdapter adapter() {
        return new JpaGuaraniPropuestaTipoChequeraRepositoryAdapter(repository, mapper, getTipoChequeraByIdUseCase);
    }

    @Test
    void enriqueceElTipoDeChequeraConSuGeograficaYClase() {
        when(repository.findByPropuestaGuaraniAndLectivoId(10, 37)).thenReturn(Optional.of(
                GuaraniPropuestaTipoChequeraEntity.builder()
                        .guaraniPropuestaTipoChequeraId(1)
                        .propuestaGuarani(10)
                        .lectivoId(37)
                        .tipoChequeraId(400)
                        .build()));
        when(getTipoChequeraByIdUseCase.getTipoChequeraById(400)).thenReturn(Optional.of(
                TipoChequera.builder()
                        .tipoChequeraId(400)
                        .nombre("Matrícula")
                        .prefijo("M")
                        .geograficaId(1)
                        .claseChequeraId(2)
                        .imprimir((byte) 1)
                        .contado((byte) 0)
                        .multiple((byte) 1)
                        .emailCopia("copia@um.edu.ar")
                        .geografica(TipoChequeraGeografica.builder()
                                .geograficaId(1).nombre("Central").sinChequera((byte) 0).build())
                        .claseChequera(TipoChequeraClase.builder()
                                .claseChequeraId(2).nombre("Grado").grado((byte) 1).build())
                        .build()));

        var result = adapter().findByPropuestaGuaraniAndLectivoId(10, 37).orElseThrow();

        assertThat(result.getPropuestaGuarani()).isEqualTo(10);
        assertThat(result.getTipoChequeraId()).isEqualTo(400);
        assertThat(result.getTipoChequera().getNombre()).isEqualTo("Matrícula");
        assertThat(result.getTipoChequera().getGeografica().getNombre()).isEqualTo("Central");
        assertThat(result.getTipoChequera().getClaseChequera().getNombre()).isEqualTo("Grado");
        assertThat(result.getTipoChequera().getClaseChequera().getGrado()).isEqualTo((byte) 1);
    }

}
