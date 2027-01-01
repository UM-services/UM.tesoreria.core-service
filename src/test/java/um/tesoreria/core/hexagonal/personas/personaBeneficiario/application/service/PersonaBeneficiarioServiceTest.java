package um.tesoreria.core.hexagonal.personas.personaBeneficiario.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import um.tesoreria.core.hexagonal.personas.personaBeneficiario.application.exception.PersonaBeneficiarioException;
import um.tesoreria.core.hexagonal.personas.personaBeneficiario.domain.model.PersonaBeneficiario;
import um.tesoreria.core.hexagonal.personas.personaBeneficiario.domain.model.PersonaBeneficiarioPersona;
import um.tesoreria.core.hexagonal.personas.personaBeneficiario.domain.ports.out.PersonaBeneficiarioRepository;

class PersonaBeneficiarioServiceTest {

    private PersonaBeneficiarioRepository repository;
    private PersonaBeneficiarioService service;

    @BeforeEach
    void setUp() {
        repository = mock(PersonaBeneficiarioRepository.class);
        service = new PersonaBeneficiarioService(repository);
    }

    @Test
    void findDevuelveElBeneficiarioConSuPersona() {
        PersonaBeneficiario beneficiario = PersonaBeneficiario.builder()
                .personaBeneficiarioId(1L).personaUniqueId(9L).apellidoNombre("ACOSTA, Ana").build();
        PersonaBeneficiarioPersona persona = new PersonaBeneficiarioPersona(9L, BigDecimal.ONE, "", "",
                123, "ACOSTA", "Ana", "F", (byte) 0, "20123456789", "072", null, (byte) 0, null,
                "ACOSTA, Ana");
        when(repository.findByPersonaUniqueId(9L)).thenReturn(Optional.of(beneficiario));
        when(repository.findPersonaByUniqueId(9L)).thenReturn(Optional.of(persona));

        PersonaBeneficiario result = service.findByPersonaUniqueId(9L);

        assertThat(result.getPersonaBeneficiarioId()).isEqualTo(1L);
        assertThat(result.getPersona()).isEqualTo(persona);
    }

    @Test
    void findInexistenteLanzaExcepcionConMensajeLegacy() {
        when(repository.findByPersonaUniqueId(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findByPersonaUniqueId(9L))
                .isInstanceOfSatisfying(PersonaBeneficiarioException.class,
                        e -> assertThat(e.getMessage()).isEqualTo("Cannot find PersonaBeneficiario (Persona) 9"));
    }

    @Test
    void updateReemplazaLosCamposDelBeneficiarioExistente() {
        PersonaBeneficiario existente = PersonaBeneficiario.builder().personaBeneficiarioId(1L).build();
        when(repository.findByPersonaBeneficiarioId(1L)).thenReturn(Optional.of(existente));
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        PersonaBeneficiario cambio = PersonaBeneficiario.builder().personaUniqueId(9L)
                .documento(new BigDecimal("123")).apellidoNombre("Nuevo").cuit("20-123-9").cbu("0720001").build();

        PersonaBeneficiario result = service.update(cambio, 1L);

        ArgumentCaptor<PersonaBeneficiario> captor = ArgumentCaptor.forClass(PersonaBeneficiario.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getPersonaBeneficiarioId()).isEqualTo(1L);
        assertThat(captor.getValue().getPersonaUniqueId()).isEqualTo(9L);
        assertThat(captor.getValue().getApellidoNombre()).isEqualTo("Nuevo");
        assertThat(captor.getValue().getCbu()).isEqualTo("0720001");
        assertThat(captor.getValue().getPersona()).isNull();
        assertThat(result.getCbu()).isEqualTo("0720001");
    }

    @Test
    void updateInexistenteLanzaExcepcion() {
        when(repository.findByPersonaBeneficiarioId(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(PersonaBeneficiario.builder().build(), 1L))
                .isInstanceOfSatisfying(PersonaBeneficiarioException.class,
                        e -> assertThat(e.getMessage()).isEqualTo("Cannot find PersonaBeneficiario 1"));
    }

    @Test
    void addGuardaYDeleteBorraPorPersonaUniqueId() {
        PersonaBeneficiario nuevo = PersonaBeneficiario.builder().personaUniqueId(9L).cbu("072").build();
        when(repository.save(nuevo)).thenReturn(PersonaBeneficiario.builder().personaBeneficiarioId(5L)
                .personaUniqueId(9L).cbu("072").build());

        PersonaBeneficiario result = service.add(nuevo);
        service.delete(9L);

        assertThat(result.getPersonaBeneficiarioId()).isEqualTo(5L);
        verify(repository).deleteByPersonaUniqueId(9L);
    }

}
