package um.tesoreria.core.hexagonal.personas.personaBeneficiario.infrastructure.web.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import um.tesoreria.core.hexagonal.personas.personaBeneficiario.application.exception.PersonaBeneficiarioException;
import um.tesoreria.core.hexagonal.personas.personaBeneficiario.domain.model.PersonaBeneficiario;
import um.tesoreria.core.hexagonal.personas.personaBeneficiario.domain.model.PersonaBeneficiarioPersona;
import um.tesoreria.core.hexagonal.personas.personaBeneficiario.domain.ports.in.PersonaBeneficiarioUseCase;
import um.tesoreria.core.hexagonal.personas.personaBeneficiario.infrastructure.web.mapper.PersonaBeneficiarioDtoMapper;

@WebMvcTest(PersonaBeneficiarioController.class)
@Import(PersonaBeneficiarioDtoMapper.class)
class PersonaBeneficiarioControllerTest {

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private PersonaBeneficiarioUseCase service;

    private static final String BASE = "/api/tesoreria/core/personaBeneficiario";

    @Test
    void getDevuelveBeneficiarioYPersonaAnidada() {
        PersonaBeneficiario beneficiario = PersonaBeneficiario.builder()
                .personaBeneficiarioId(1L).personaUniqueId(9L).documento(new BigDecimal("123"))
                .apellidoNombre("ACOSTA, Ana").cuit("20-123-9").cbu("0720001")
                .persona(new PersonaBeneficiarioPersona(9L, BigDecimal.ONE, "", "", 123, "ACOSTA", "Ana",
                        "F", (byte) 0, "20-123-9", "072", null, (byte) 0, null, "ACOSTA, Ana"))
                .build();
        when(service.findByPersonaUniqueId(9L)).thenReturn(beneficiario);

        for (String ruta : List.of(BASE + "/9", "/personaBeneficiario/9")) {
            mockMvc.get().uri(ruta).assertThat().hasStatusOk()
                    .bodyJson().extractingPath("$.cbu").isEqualTo("0720001");
            mockMvc.get().uri(ruta).assertThat().hasStatusOk()
                    .bodyJson().extractingPath("$.persona.apellidoNombre").isEqualTo("ACOSTA, Ana");
        }
    }

    @Test
    void getInexistenteResponde400() {
        when(service.findByPersonaUniqueId(9L)).thenThrow(new PersonaBeneficiarioException(9L, true));

        mockMvc.get().uri(BASE + "/9").assertThat().hasStatus(400);
    }

    @Test
    void postYPutDevuelvenElBeneficiarioMapeado() {
        when(service.add(any())).thenReturn(PersonaBeneficiario.builder().personaBeneficiarioId(5L)
                .personaUniqueId(9L).cbu("072").build());
        when(service.update(any(), eq(5L))).thenReturn(PersonaBeneficiario.builder().personaBeneficiarioId(5L)
                .personaUniqueId(9L).cbu("073").build());
        String cuerpo = """
                {"personaUniqueId":9,"documento":123,"apellidoNombre":"ACOSTA, Ana","cuit":"20-123-9","cbu":"072"}""";

        mockMvc.post().uri(BASE + "/").contentType(MediaType.APPLICATION_JSON).content(cuerpo)
                .assertThat().hasStatusOk().bodyJson().extractingPath("$.personaBeneficiarioId").isEqualTo(5);
        mockMvc.put().uri(BASE + "/5").contentType(MediaType.APPLICATION_JSON).content(cuerpo)
                .assertThat().hasStatusOk().bodyJson().extractingPath("$.cbu").isEqualTo("073");
    }

    @Test
    void deleteResponde204() {
        mockMvc.delete().uri(BASE + "/9").assertThat().hasStatus(204);
        verify(service).delete(9L);
    }

}
