package um.tesoreria.core.hexagonal.chequera.carreraChequera.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.application.exception.CarreraChequeraException;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.application.service.CarreraChequeraService;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.domain.model.CarreraChequera;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.infrastructure.web.mapper.CarreraChequeraDtoMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebMvcTest(CarreraChequeraController.class)
@Import(CarreraChequeraDtoMapper.class)
class CarreraChequeraControllerTest {

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private CarreraChequeraService service;

    @Test
    void findAllByCursoReturnsList() {
        when(service.findAllByFacultadIdAndLectivoIdAndGeograficaIdAndClaseChequeraIdAndCurso(1, 37, 2, 3, 4))
                .thenReturn(List.of(CarreraChequera.builder().carreraChequeraId(5L).facultadId(1).build()));

        mockMvc.get().uri("/api/tesoreria/core/carrerachequera/curso/1/37/2/3/4")
                .assertThat().hasStatusOk()
                .bodyJson().extractingPath("$[0].carreraChequeraId").isEqualTo(5);
    }

    @Test
    void findByUniqueNotFoundReturns400() {
        when(service.findByUnique(1, 37, 2, 3, 4, 5, 6))
                .thenThrow(new CarreraChequeraException(1, 37, 2, 3, 5, 6));

        mockMvc.get().uri("/carrerachequera/unique/1/37/2/3/4/5/6")
                .assertThat().hasStatus(400);
    }

    @Test
    void addMapsRequestToDomain() {
        when(service.add(any())).thenAnswer(inv -> {
            CarreraChequera domain = inv.getArgument(0);
            domain.setCarreraChequeraId(11L);
            return domain;
        });

        mockMvc.post().uri("/api/tesoreria/core/carrerachequera/")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"facultadId":1,"lectivoId":37,"planId":2,"carreraId":3,
                         "claseChequeraId":4,"curso":5,"geograficaId":6,"tipoChequeraId":7}
                        """)
                .assertThat().hasStatusOk()
                .bodyJson().extractingPath("$.carreraChequeraId").isEqualTo(11);

        ArgumentCaptor<CarreraChequera> captor = ArgumentCaptor.forClass(CarreraChequera.class);
        verify(service).add(captor.capture());
        assertThat(captor.getValue().getTipoChequeraId()).isEqualTo(7);
        assertThat(captor.getValue().getCurso()).isEqualTo(5);
    }

    @Test
    void updatePassesPathId() {
        when(service.update(any(), org.mockito.ArgumentMatchers.eq(9L)))
                .thenReturn(CarreraChequera.builder().carreraChequeraId(9L).facultadId(1).build());

        mockMvc.put().uri("/carrerachequera/9")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"facultadId\":1}")
                .assertThat().hasStatusOk()
                .bodyJson().extractingPath("$.carreraChequeraId").isEqualTo(9);
    }
}
