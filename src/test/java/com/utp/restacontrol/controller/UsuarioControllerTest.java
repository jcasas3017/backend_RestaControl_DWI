
package com.utp.restacontrol.controller;

import com.utp.restacontrol.dto.UsuarioRequest;
import com.utp.restacontrol.dto.UsuarioResponse;
import com.utp.restacontrol.exception.RecursoNoEncontradoException;
import com.utp.restacontrol.service.UsuarioService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.security.test.context.support.WithMockUser;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "jcasas", roles = {"ADMIN"})
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UsuarioService usuarioService;

    private final UUID id = UUID.fromString(
            "11111111-1111-1111-1111-111111111111"
    );

    private UsuarioResponse usuarioEjemplo() {
        return new UsuarioResponse(
                id,
                "USR900",
                "Juan",
                "Perez",
                "juan.perez",
                null,
                "VENDEDOR",
                true,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 1, 1)
        );
    }

    private String jsonUsuario(String codigo, String username) {
        return """
                {
                    "codigo": "%s",
                    "nombres": "Juan",
                    "apellidos": "Perez",
                    "username": "%s",
                    "password": "123456",
                    "rol": "VENDEDOR",
                    "activo": true
                }
                """.formatted(codigo, username);
    }

    @Test
    void testListarUsuarios() throws Exception {
        when(usuarioService.listarUsuarios())
                .thenReturn(List.of(usuarioEjemplo()));

        mockMvc.perform(get("/api/usuarios")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void testListarUsuariosContenidoNoVacio() throws Exception {
        when(usuarioService.listarUsuarios())
                .thenReturn(List.of(usuarioEjemplo()));

        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString(
                        "juan.perez"
                )));
    }

    @Test
    void testListarUsuariosContentTypeJson() throws Exception {
        when(usuarioService.listarUsuarios())
                .thenReturn(List.of(usuarioEjemplo()));

        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ));
    }

    @Test
    void testRegistrarUsuario() throws Exception {
        when(usuarioService.registrarUsuario(any(UsuarioRequest.class)))
                .thenReturn(usuarioEjemplo());

        mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonUsuario("USR900", "juan.perez")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").value("USR900"))
                .andExpect(jsonPath("$.username").value("juan.perez"));
    }

    @Test
    void testRegistrarUsuarioVerificarDatos() throws Exception {
        when(usuarioService.registrarUsuario(any(UsuarioRequest.class)))
                .thenReturn(usuarioEjemplo());

        mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonUsuario("USR900", "juan.perez")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombres").value("Juan"))
                .andExpect(jsonPath("$.apellidos").value("Perez"))
                .andExpect(jsonPath("$.rol").value("VENDEDOR"))
                .andExpect(jsonPath("$.activo").value(true));
    }

    @Test
    void testBuscarUsuarioPorCodigo() throws Exception {
        when(usuarioService.buscarPorCodigo("USR900"))
                .thenReturn(usuarioEjemplo());

        mockMvc.perform(get("/api/usuarios/codigo/USR900"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").value("USR900"))
                .andExpect(jsonPath("$.nombres").value("Juan"));
    }

    @Test
    void testBuscarUsuarioPorId() throws Exception {
        when(usuarioService.buscarUsuarioPorId(id))
                .thenReturn(usuarioEjemplo());

        mockMvc.perform(get("/api/usuarios/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.codigo").value("USR900"));
    }

    @Test
    void testActualizarUsuario() throws Exception {
        when(usuarioService.actualizarUsuario(
                eq(id),
                any(UsuarioRequest.class)
        )).thenReturn(new UsuarioResponse(
                id,
                "USR900",
                "Juan Alberto",
                "Perez",
                "juan.alberto",
                null,
                "ADMIN",
                true,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 10, 13)
        ));

        mockMvc.perform(put("/api/usuarios/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "codigo": "USR900",
                                    "nombres": "Juan Alberto",
                                    "apellidos": "Perez",
                                    "username": "juan.alberto",
                                    "password": "",
                                    "rol": "ADMIN",
                                    "activo": true
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombres").value("Juan Alberto"))
                .andExpect(jsonPath("$.username").value("juan.alberto"))
                .andExpect(jsonPath("$.rol").value("ADMIN"));
    }

    @Test
    void testBuscarUsuarioPorCodigoNoEncontrado() throws Exception {
        when(usuarioService.buscarPorCodigo("NO_EXISTE"))
                .thenThrow(new RecursoNoEncontradoException(
                        "Usuario no encontrado"
                ));

        mockMvc.perform(get("/api/usuarios/codigo/NO_EXISTE"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testBuscarUsuarioPorIdNoEncontrado() throws Exception {
        UUID idInexistente = UUID.fromString(
                "00000000-0000-0000-0000-000000000000"
        );

        when(usuarioService.buscarUsuarioPorId(idInexistente))
                .thenThrow(new RecursoNoEncontradoException(
                        "Usuario no encontrado"
                ));

        mockMvc.perform(get("/api/usuarios/" + idInexistente))
                .andExpect(status().isNotFound());
    }
}
