package um.tesoreria.core.hexagonal.contable.lectivoTotal.infrastructure.web.controller;

import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import um.tesoreria.core.hexagonal.contable.lectivoTotal.application.exception.LectivoTotalException;
import um.tesoreria.core.hexagonal.contable.lectivoTotal.domain.model.LectivoTotal;
import um.tesoreria.core.hexagonal.contable.lectivoTotal.domain.ports.in.LectivoTotalUseCase;
import um.tesoreria.core.hexagonal.contable.lectivoTotal.infrastructure.web.mapper.LectivoTotalDtoMapper;

@WebMvcTest(LectivoTotalController.class)
@Import(LectivoTotalDtoMapper.class)
class LectivoTotalControllerTest {

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private LectivoTotalUseCase service;

    private static final LectivoTotal TOTAL = LectivoTotal.builder().lectivoTotalId(1L).facultadId(2)
            .lectivoId(38).tipoChequeraId(3).productoId(4).total(new BigDecimal("3000.00")).build();

    @Test
    void listadoPorTipoYBusquedaPorProductoConservanRutasYJson() {
        when(service.findAllByTipo(2, 38, 3)).thenReturn(List.of(TOTAL));
        when(service.findByProducto(2, 38, 3, 4)).thenReturn(TOTAL);

        for (String ruta : new String[] {"/lectivototal/tipo/2/38/3",
                "/api/tesoreria/core/lectivototal/tipo/2/38/3"}) {
            mockMvc.get().uri(ruta).assertThat().hasStatusOk()
                    .bodyJson().extractingPath("$[0].total").isEqualTo(3000.0);
        }
        mockMvc.get().uri("/api/tesoreria/core/lectivototal/producto/2/38/3/4")
                .assertThat().hasStatusOk().bodyJson().extractingPath("$.productoId").isEqualTo(4);
    }

    @Test
    void productoInexistenteResponde404() {
        when(service.findByProducto(2, 38, 3, 99))
                .thenThrow(new LectivoTotalException(2, 38, 3, 99));

        mockMvc.get().uri("/api/tesoreria/core/lectivototal/producto/2/38/3/99")
                .assertThat().hasStatus(404);
    }

}
