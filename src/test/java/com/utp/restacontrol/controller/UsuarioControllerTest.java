
package com.utp.restacontrol.controller;

import com.utp.restacontrol.dto.UsuarioRequest;
import com.utp.restacontrol.dto.UsuarioResponse;
import com.utp.restacontrol.exception.RecursoNoEncontradoException;
import com.utp.restacontrol.security.JwtFilter;
import com.utp.restacontrol.service.UsuarioService;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UsuarioController.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UsuarioService usuarioService;

    @MockitoBean
    private JwtFilter jwtFilter;

    @Test
    void testListarUsuarios() throws Exception {
        UsuarioResponse usuario = crearUsuario(
                "USR001", "Juan", "Perez Garcia",
                "jperez", "ADMIN", true);

        when(usuarioService.listarUsuarios())
                .thenReturn(List.of(usuario));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/usuarios")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void testListarUsuariosContenidoNoVacio() throws Exception {
        UsuarioResponse usuario = crearUsuario(
                "USR001", "Juan", "Perez Garcia",
                "jperez", "ADMIN", true);

        when(usuarioService.listarUsuarios())
                .thenReturn(List.of(usuario));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/usuarios")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").value("USR001"))
                .andExpect(jsonPath("$[0].nombres").value("Juan"))
                .andExpect(jsonPath("$[0].rol").value("ADMIN"));
    }

    @Test
    void testListarUsuariosContentTypeJson() throws Exception {
        when(usuarioService.listarUsuarios())
                .thenReturn(List.of());

        mockMvc.perform(MockMvcRequestBuilders.get("/api/usuarios")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content()
                        .contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void testRegistrarUsuario() throws Exception {
        String json = """
                {
                    "codigo": "USR100",
                    "nombres": "Pedro",
                    "apellidos": "Ramirez",
                    "username": "pedro.ramirez",
                    "password": "123456",
                    "rol": "VENDEDOR",
                    "activo": true
                }
                """;

        UsuarioResponse usuario = crearUsuario(
                "USR100", "Pedro", "Ramirez",
                "pedro.ramirez", "VENDEDOR", true);

        when(usuarioService.registrarUsuario(any(UsuarioRequest.class)))
                .thenReturn(usuario);

        mockMvc.perform(MockMvcRequestBuilders.post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").value("USR100"))
                .andExpect(jsonPath("$.nombres").value("Pedro"))
                .andExpect(jsonPath("$.username").value("pedro.ramirez"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void testRegistrarUsuarioVerificarDatos() throws Exception {
        String json = """
                {
                    "codigo": "USR002",
                    "nombres": "Maria",
                    "apellidos": "Lopez",
                    "username": "mlopez",
                    "password": "123456",
                    "rol": "ADMIN",
                    "activo": true
                }
                """;

        UUID id = UUID.randomUUID();

        UsuarioResponse usuario = new UsuarioResponse(
                id, "USR002", "Maria", "Lopez", "mlopez",
                "ADMIN", true, LocalDate.now(), LocalDate.now());

        when(usuarioService.registrarUsuario(any(UsuarioRequest.class)))
                .thenReturn(usuario);

        mockMvc.perform(MockMvcRequestBuilders.post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.codigo").value("USR002"))
                .andExpect(jsonPath("$.nombres").value("Maria"))
                .andExpect(jsonPath("$.apellidos").value("Lopez"))
                .andExpect(jsonPath("$.username").value("mlopez"))
                .andExpect(jsonPath("$.rol").value("ADMIN"))
                .andExpect(jsonPath("$.activo").value(true))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void testBuscarUsuarioPorCodigo() throws Exception {
        UsuarioResponse usuario = crearUsuario(
                "USR001", "Carlos", "Gomez",
                "cgomez", "ADMIN", true);

        when(usuarioService.buscarPorCodigo("USR001"))
                .thenReturn(usuario);

        mockMvc.perform(
                        MockMvcRequestBuilders.get("/api/usuarios/codigo/USR001")
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").value("USR001"))
                .andExpect(jsonPath("$.nombres").value("Carlos"))
                .andExpect(jsonPath("$.username").value("cgomez"))
                .andExpect(jsonPath("$.rol").value("ADMIN"));
    }

    @Test
    void testBuscarUsuarioPorId() throws Exception {
        UUID id = UUID.randomUUID();

        UsuarioResponse usuario = new UsuarioResponse(
                id, "USR003", "Luis", "Torres", "ltorres",
                "ADMIN", true, LocalDate.now(), LocalDate.now());

        when(usuarioService.buscarUsuarioPorId(id))
                .thenReturn(usuario);

        mockMvc.perform(
                        MockMvcRequestBuilders.get("/api/usuarios/{id}", id)
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.codigo").value("USR003"))
                .andExpect(jsonPath("$.nombres").value("Luis"))
                .andExpect(jsonPath("$.username").value("ltorres"))
                .andExpect(jsonPath("$.rol").value("ADMIN"));
    }

    @Test
    void testActualizarUsuario() throws Exception {
        UUID id = UUID.randomUUID();

        String json = """
                {
                    "codigo": "USR003",
                    "nombres": "Luis Alberto",
                    "apellidos": "Torres",
                    "username": "ltorres",
                    "password": "",
                    "rol": "ADMIN",
                    "activo": true
                }
                """;

        UsuarioResponse usuario = new UsuarioResponse(
                id, "USR003", "Luis Alberto", "Torres", "ltorres",
                "ADMIN", true, LocalDate.now(), LocalDate.now());

        when(usuarioService.actualizarUsuario(
                eq(id), any(UsuarioRequest.class)))
                .thenReturn(usuario);

        mockMvc.perform(
                        MockMvcRequestBuilders.put("/api/usuarios/{id}", id)
                                .contentType(MediaType.APPLICATION_JSON)
                                .accept(MediaType.APPLICATION_JSON)
                                .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.codigo").value("USR003"))
                .andExpect(jsonPath("$.nombres").value("Luis Alberto"))
                .andExpect(jsonPath("$.username").value("ltorres"))
                .andExpect(jsonPath("$.activo").value(true))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void testBuscarUsuarioPorCodigoNoEncontrado() throws Exception {
        when(usuarioService.buscarPorCodigo("NOEXISTE"))
                .thenThrow(new RecursoNoEncontradoException(
                        "Usuario no encontrado"));

        mockMvc.perform(
                        MockMvcRequestBuilders.get(
                                        "/api/usuarios/codigo/NOEXISTE")
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void testBuscarUsuarioPorIdNoEncontrado() throws Exception {
        UUID id = UUID.fromString(
                "00000000-0000-0000-0000-000000000000");

        when(usuarioService.buscarUsuarioPorId(id))
                .thenThrow(new RecursoNoEncontradoException(
                        "Usuario no encontrado"));

        mockMvc.perform(
                        MockMvcRequestBuilders.get("/api/usuarios/{id}", id)
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void testActualizarUsuarioNoEncontrado() throws Exception {
        UUID id = UUID.randomUUID();

        String json = """
                {
                    "codigo": "USR999",
                    "nombres": "Usuario",
                    "apellidos": "Inexistente",
                    "username": "noexiste",
                    "password": "",
                    "rol": "ADMIN",
                    "activo": true
                }
                """;

        when(usuarioService.actualizarUsuario(
                eq(id), any(UsuarioRequest.class)))
                .thenThrow(new RecursoNoEncontradoException(
                        "Usuario no encontrado"));

        mockMvc.perform(
                        MockMvcRequestBuilders.put("/api/usuarios/{id}", id)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json))
                .andExpect(status().isNotFound());
    }

    // PRUEBA NUEVA 1: listar usuarios activos
    @Test
    void testListarUsuariosActivos() throws Exception {
        UsuarioResponse usuario = crearUsuario(
                "USR010", "Ana", "Lopez",
                "alopez", "ADMIN", true);

        when(usuarioService.listarUsuariosActivos())
                .thenReturn(List.of(usuario));

        mockMvc.perform(
                        MockMvcRequestBuilders.get("/api/usuarios/activos")
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("alopez"))
                .andExpect(jsonPath("$[0].activo").value(true));
    }

    // PRUEBA NUEVA 2: buscar usuario por username
    @Test
    void testBuscarUsuarioPorUsername() throws Exception {
        UsuarioResponse usuario = crearUsuario(
                "USR011", "Pedro", "Diaz",
                "pdiaz", "VENDEDOR", true);

        when(usuarioService.buscarPorUsername("pdiaz"))
                .thenReturn(usuario);

        mockMvc.perform(
                        MockMvcRequestBuilders.get(
                                        "/api/usuarios/username/pdiaz")
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("pdiaz"));
    }

    // PRUEBA NUEVA 3: cambiar el estado de un usuario
    @Test
    void testActualizarEstadoUsuario() throws Exception {
        UUID id = UUID.randomUUID();

        UsuarioResponse usuario = new UsuarioResponse(
                id, "USR012", "Luis", "Torres", "ltorres",
                "ADMIN", false, LocalDate.now(), LocalDate.now());

        when(usuarioService.actualizarEstado(id, false))
                .thenReturn(usuario);

        mockMvc.perform(
                        MockMvcRequestBuilders.patch(
                                        "/api/usuarios/{id}/estado", id)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {"activo": false}
                                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activo").value(false));
    }

    private UsuarioResponse crearUsuario(
            String codigo,
            String nombres,
            String apellidos,
            String username,
            String rol,
            boolean activo) {

        return new UsuarioResponse(
                UUID.randomUUID(),
                codigo,
                nombres,
                apellidos,
                username,
                rol,
                activo,
                LocalDate.now(),
                LocalDate.now());
    }
}
