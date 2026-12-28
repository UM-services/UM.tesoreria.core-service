package um.tesoreria.core.hexagonal.build.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.build.application.service.BuildService;
import um.tesoreria.core.hexagonal.build.domain.model.Build;
import um.tesoreria.core.hexagonal.build.infrastructure.web.mapper.BuildDtoMapper;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebMvcTest(BuildController.class)
@Import(BuildDtoMapper.class)
class BuildControllerTest {

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private BuildService service;

    @Test
    void findLastReturnsLatestBuild() {
        when(service.findLast()).thenReturn(Build.builder().build(12L).build());

        mockMvc.get().uri("/build/last")
                .assertThat().hasStatusOk()
                .bodyJson().extractingPath("$.build").isEqualTo(12);
    }

    @Test
    void addCreatesNewBuild() {
        when(service.add(any())).thenReturn(Build.builder().build(13L).build());

        mockMvc.post().uri("/api/tesoreria/core/build/")
                .assertThat().hasStatusOk()
                .bodyJson().extractingPath("$.build").isEqualTo(13);
        verify(service).add(any(Build.class));
    }
}
