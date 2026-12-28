package um.tesoreria.core.hexagonal.chequera.envio.auditoria.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.application.exception.ChequeraMessageCheckException;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.application.service.ChequeraMessageCheckService;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.model.ChequeraMessageCheck;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WebMvcTest(ChequeraMessageCheckController.class)
class ChequeraMessageCheckControllerTest {

    @Autowired
    MockMvcTester mockMvc;
    @MockitoBean
    ChequeraMessageCheckService service;

    @Test
    void respondeOkYBadRequestComoElLegacy() {
        UUID id = UUID.randomUUID();
        when(service.findByChequeraMessageCheckId(id)).thenReturn(ChequeraMessageCheck.builder()
                .chequeraMessageCheckId(id).build());
        when(service.findByChequeraMessageCheckId(UUID.fromString("00000000-0000-0000-0000-000000000001")))
                .thenThrow(new ChequeraMessageCheckException(id));
        when(service.add(any())).thenReturn(ChequeraMessageCheck.builder().build());

        mockMvc.get().uri("/api/tesoreria/core/chequeraMessageCheck/" + id)
                .assertThat().hasStatusOk();
        mockMvc.get().uri("/chequeraMessageCheck/00000000-0000-0000-0000-000000000001")
                .assertThat().hasStatus(400);
        mockMvc.post().uri("/api/tesoreria/core/chequeraMessageCheck/")
                .contentType("application/json").content("{}")
                .assertThat().hasStatusOk();
    }
}
