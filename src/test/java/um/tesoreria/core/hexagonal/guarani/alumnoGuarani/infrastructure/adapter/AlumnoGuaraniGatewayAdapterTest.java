package um.tesoreria.core.hexagonal.guarani.alumnoGuarani.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.guarani.alumnoGuarani.domain.model.PersonalesDomicilio;
import um.tesoreria.core.hexagonal.guarani.alumnoGuarani.domain.model.PersonalesPersona;
import um.tesoreria.core.hexagonal.personas.documento.domain.model.Documento;
import um.tesoreria.core.hexagonal.personas.documento.domain.ports.in.GetDocumentoByGuaraniTipoDocumentoUseCase;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.model.Domicilio;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in.CreateDomicilioUseCase;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in.GetDomicilioByUniqueUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.Persona;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByUniqueUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.SavePersonaUseCase;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AlumnoGuaraniGatewayAdapterTest {

    private final GetDocumentoByGuaraniTipoDocumentoUseCase documento =
            mock(GetDocumentoByGuaraniTipoDocumentoUseCase.class);
    private final GetPersonaByUniqueUseCase getPersona = mock(GetPersonaByUniqueUseCase.class);
    private final SavePersonaUseCase savePersona = mock(SavePersonaUseCase.class);
    private final GetDomicilioByUniqueUseCase getDomicilio = mock(GetDomicilioByUniqueUseCase.class);
    private final CreateDomicilioUseCase createDomicilio = mock(CreateDomicilioUseCase.class);

    private final AlumnoGuaraniGatewayAdapter adapter = new AlumnoGuaraniGatewayAdapter(
            documento, getPersona, savePersona, getDomicilio, createDomicilio);

    @Test
    void mapeaDocumentoPersonaYDomicilio() {
        BigDecimal personaId = new BigDecimal("1234567");
        when(documento.getDocumentoByGuaraniTipoDocumento(9))
                .thenReturn(Optional.of(Documento.builder().documentoId(2).build()));
        when(getPersona.findOptionalByUnique(personaId, 2)).thenReturn(Optional.of(Persona.builder()
                .uniqueId(77L).personaId(personaId).documentoId(2).apellido("García").nombre("Juan")
                .numeroPrefijo("AA").numeroPosfijo("B").build()));
        when(savePersona.create(any(SavePersonaUseCase.PersonaSaveRequest.class)))
                .thenAnswer(inv -> {
                    SavePersonaUseCase.PersonaSaveRequest r = inv.getArgument(0);
                    return Persona.builder().uniqueId(r.uniqueId()).personaId(r.personaId())
                            .documentoId(r.documentoId()).apellido(r.apellido()).nombre(r.nombre())
                            .numeroPrefijo(r.numeroPrefijo()).numeroPosfijo(r.numeroPosfijo())
                            .guaraniPersona(r.guaraniPersona()).build();
                });
        when(getDomicilio.findOptionalByUnique(personaId, 2)).thenReturn(Optional.of(Domicilio.builder()
                .domicilioId(10L).personaId(personaId).documentoId(2)
                .emailPersonal("juan@test.um").movil("123").build()));
        when(createDomicilio.createDomicilio(any(CreateDomicilioUseCase.DomicilioSaveRequest.class)))
                .thenAnswer(inv -> {
                    CreateDomicilioUseCase.DomicilioSaveRequest r = inv.getArgument(0);
                    return Domicilio.builder().domicilioId(r.domicilioId()).personaId(r.personaId())
                            .documentoId(r.documentoId()).fecha(r.fecha()).emailPersonal(r.emailPersonal())
                            .movil(r.movil()).build();
                });

        assertThat(adapter.findDocumentoIdByGuaraniTipoDocumento(9)).isEqualTo(2);
        PersonalesPersona persona = adapter.findPersonaByUnique(personaId, 2).orElseThrow();
        assertThat(persona.getUniqueId()).isEqualTo(77L);
        assertThat(persona.getNumeroPrefijo()).isEqualTo("AA");
        PersonalesPersona guardada = adapter.savePersona(PersonalesPersona.builder()
                .uniqueId(77L).personaId(personaId).documentoId(2).apellido("García").nombre("Juan")
                .numeroPrefijo("AA").numeroPosfijo("B").guaraniPersona(4500L).build());
        assertThat(guardada.getGuaraniPersona()).isEqualTo(4500L);
        PersonalesDomicilio domicilio = adapter.findDomicilioByUnique(personaId, 2).orElseThrow();
        assertThat(domicilio.getDomicilioId()).isEqualTo(10L);
        assertThat(domicilio.getEmailPersonal()).isEqualTo("juan@test.um");
        PersonalesDomicilio domicilioGuardado = adapter.saveDomicilio(PersonalesDomicilio.builder()
                .domicilioId(10L).personaId(personaId).documentoId(2).movil("456").build());
        assertThat(domicilioGuardado.getMovil()).isEqualTo("456");
        verify(savePersona).create(any(SavePersonaUseCase.PersonaSaveRequest.class));
        verify(createDomicilio).createDomicilio(any(CreateDomicilioUseCase.DomicilioSaveRequest.class));
    }

}
