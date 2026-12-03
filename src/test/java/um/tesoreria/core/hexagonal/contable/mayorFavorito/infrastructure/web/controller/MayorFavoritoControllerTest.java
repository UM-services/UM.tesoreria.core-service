package um.tesoreria.core.hexagonal.contable.mayorFavorito.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.application.exception.MayorFavoritoDuplicadoException;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.application.exception.MayorFavoritoNoEncontradoException;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.domain.model.MayorFavorito;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.domain.ports.in.CreateMayorFavoritoUseCase;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.domain.ports.in.DeleteMayorFavoritoUseCase;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.domain.ports.in.ListMayorFavoritosUseCase;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.infrastructure.web.mapper.MayorFavoritoDtoMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebMvcTest(MayorFavoritoController.class)
@Import(MayorFavoritoDtoMapper.class)
class MayorFavoritoControllerTest {

    private static final String BASE = "/api/tesoreria/core/balance/mayor/favorito";
    private static final String USUARIO = "X-User-Id";

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private ListMayorFavoritosUseCase listUseCase;
    @MockitoBean
    private CreateMayorFavoritoUseCase createUseCase;
    @MockitoBean
    private DeleteMayorFavoritoUseCase deleteUseCase;

    @Test
    void listaLosFavoritosDelUsuarioDelHeader() {
        when(listUseCase.listar(5L)).thenReturn(List.of(MayorFavorito.builder().favoritoId(1L).usuarioId(5L)
                .nombre("Disponibilidades").cuentas(List.of(11101010001L, 11102020002L)).build()));

        var respuesta = mockMvc.get().uri(BASE).header(USUARIO, "5").exchange();

        assertThat(respuesta).hasStatusOk();
        assertThat(respuesta).bodyJson().extractingPath("$.length()").isEqualTo(1);
        assertThat(respuesta).bodyJson().extractingPath("$[0].nombre").isEqualTo("Disponibilidades");
        assertThat(respuesta).bodyJson().extractingPath("$[0].cuentas.length()").isEqualTo(2);
    }

    @Test
    void sinIdentidadDelUsuarioResponde403() {
        var respuesta = mockMvc.get().uri(BASE).exchange();

        assertThat(respuesta).hasStatus(HttpStatus.FORBIDDEN);
        verify(listUseCase, never()).listar(any());
    }

    @Test
    void creaElFavoritoYResponde201() {
        when(createUseCase.crear(eq(5L), eq("Grupo"), any())).thenReturn(MayorFavorito.builder()
                .favoritoId(9L).usuarioId(5L).nombre("Grupo").cuentas(List.of(11101010001L)).build());

        var respuesta = mockMvc.post().uri(BASE).header(USUARIO, "5")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Grupo\",\"cuentas\":[11101010001]}")
                .exchange();

        assertThat(respuesta).hasStatus(HttpStatus.CREATED);
        assertThat(respuesta).bodyJson().extractingPath("$.favoritoId").isEqualTo(9);
        ArgumentCaptor<List<Long>> cuentas = ArgumentCaptor.forClass(List.class);
        verify(createUseCase).crear(eq(5L), eq("Grupo"), cuentas.capture());
        assertThat(cuentas.getValue()).containsExactly(11101010001L);
    }

    @Test
    void unNombreRepetidoResponde409() {
        when(createUseCase.crear(any(), any(), any())).thenThrow(new MayorFavoritoDuplicadoException("Grupo"));

        var respuesta = mockMvc.post().uri(BASE).header(USUARIO, "5")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Grupo\",\"cuentas\":[11101010001]}")
                .exchange();

        assertThat(respuesta).hasStatus(HttpStatus.CONFLICT);
    }

    @Test
    void unPedidoInvalidoResponde400() {
        when(createUseCase.crear(any(), any(), any()))
                .thenThrow(new IllegalArgumentException("El favorito necesita al menos una cuenta"));

        var respuesta = mockMvc.post().uri(BASE).header(USUARIO, "5")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Grupo\",\"cuentas\":[]}")
                .exchange();

        assertThat(respuesta).hasStatus(HttpStatus.BAD_REQUEST);
    }

    @Test
    void eliminaElFavoritoYResponde204() {
        var respuesta = mockMvc.delete().uri(BASE + "/9").header(USUARIO, "5").exchange();

        assertThat(respuesta).hasStatus(HttpStatus.NO_CONTENT);
        verify(deleteUseCase).eliminar(5L, 9L);
    }

    @Test
    void eliminarUnFavoritoAjenoOInexistenteResponde404() {
        doThrow(new MayorFavoritoNoEncontradoException(9L)).when(deleteUseCase).eliminar(5L, 9L);

        var respuesta = mockMvc.delete().uri(BASE + "/9").header(USUARIO, "5").exchange();

        assertThat(respuesta).hasStatus(HttpStatus.NOT_FOUND);
    }
}