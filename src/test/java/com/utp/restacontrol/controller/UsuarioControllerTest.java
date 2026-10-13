package com.utp.restacontrol.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import com.utp.restacontrol.service.UsuarioService;
import static org.mockito.Mockito.when;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import com.utp.restacontrol.security.JwtFilter;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.utp.restacontrol.dto.UsuarioRequest;
import com.utp.restacontrol.dto.UsuarioResponse;
import com.utp.restacontrol.exception.RecursoNoEncontradoException;

@WebMvcTest(UsuarioController.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
public class UsuarioControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    private UsuarioService usuarioService;
    @MockitoBean
        private JwtFilter jwtFilter;


        @Test
        public void testListarUsuarios() throws Exception {

                UsuarioResponse usuario = new UsuarioResponse(
                        UUID.randomUUID(),
                        "USR001",
                        "Juan",
                        "Perez Garcia",
                        "jperez",
                        "ADMIN",
                        true,
                        LocalDate.now(),
                        LocalDate.now()
                );

                when(usuarioService.listarUsuarios())
                        .thenReturn(List.of(usuario));

                mockMvc.perform(
                        MockMvcRequestBuilders.get("/api/usuarios")
                                .accept(MediaType.APPLICATION_JSON)
                )
                .andExpect(
                        MockMvcResultMatchers.status().isOk()
                );
        }


        @Test
        public void testListarUsuariosContenidoNoVacio() throws Exception {

                UsuarioResponse usuario = new UsuarioResponse(
                        UUID.randomUUID(),
                        "USR001",
                        "Juan",
                        "Perez Garcia",
                        "jperez",
                        "ADMIN",
                        true,
                        LocalDate.now(),
                        LocalDate.now()
                );

                when(usuarioService.listarUsuarios())
                        .thenReturn(List.of(usuario));

                mockMvc.perform(
                        MockMvcRequestBuilders.get("/api/usuarios")
                                .accept(MediaType.APPLICATION_JSON)
                )
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].codigo").value("USR001"))
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].nombres").value("Juan"))
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].rol").value("ADMIN"));
        }


        @Test
        public void testListarUsuariosContentTypeJson() throws Exception {

                when(usuarioService.listarUsuarios())
                        .thenReturn(List.of());

                mockMvc.perform(
                        MockMvcRequestBuilders.get("/api/usuarios")
                                .accept(MediaType.APPLICATION_JSON)
                )
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(
                        MockMvcResultMatchers.content()
                                .contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
                );
        }


        @Test
        public void testRegistrarUsuario() throws Exception {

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

                UsuarioResponse usuario = new UsuarioResponse(
                        UUID.randomUUID(),
                        "USR100",
                        "Pedro",
                        "Ramirez",
                        "pedro.ramirez",
                        "VENDEDOR",
                        true,
                        LocalDate.now(),
                        LocalDate.now()
                );

                when(usuarioService.registrarUsuario(
                        org.mockito.ArgumentMatchers.any(UsuarioRequest.class)
                )).thenReturn(usuario);

                mockMvc.perform(
                        MockMvcRequestBuilders.post("/api/usuarios")
                                .contentType(MediaType.APPLICATION_JSON)
                                .accept(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.codigo").value("USR100"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.nombres").value("Pedro"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.username").value("pedro.ramirez"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.password").doesNotExist());
        }


        @Test
        public void testRegistrarUsuarioVerificarDatos() throws Exception {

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
                        id,
                        "USR002",
                        "Maria",
                        "Lopez",
                        "mlopez",
                        "ADMIN",
                        true,
                        LocalDate.now(),
                        LocalDate.now()
                );

                when(usuarioService.registrarUsuario(
                        org.mockito.ArgumentMatchers.any(UsuarioRequest.class)
                )).thenReturn(usuario);

                mockMvc.perform(
                        MockMvcRequestBuilders.post("/api/usuarios")
                                .contentType(MediaType.APPLICATION_JSON)
                                .accept(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(id.toString()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.codigo").value("USR002"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.nombres").value("Maria"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.apellidos").value("Lopez"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.username").value("mlopez"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.rol").value("ADMIN"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.activo").value(true))
                .andExpect(MockMvcResultMatchers.jsonPath("$.password").doesNotExist());
        }


        @Test
        public void testBuscarUsuarioPorCodigo() throws Exception {

                UsuarioResponse usuario = new UsuarioResponse(
                        UUID.randomUUID(),
                        "USR001",
                        "Carlos",
                        "Gomez",
                        "cgomez",
                        "ADMIN",
                        true,
                        LocalDate.now(),
                        LocalDate.now()
                );

                when(usuarioService.buscarPorCodigo("USR001"))
                        .thenReturn(usuario);

                mockMvc.perform(
                        MockMvcRequestBuilders.get("/api/usuarios/codigo/USR001")
                                .accept(MediaType.APPLICATION_JSON)
                )
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.codigo").value("USR001"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.nombres").value("Carlos"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.username").value("cgomez"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.rol").value("ADMIN"));
        }


        @Test
        public void testBuscarUsuarioPorId() throws Exception {

                UUID id = UUID.randomUUID();

                UsuarioResponse usuario = new UsuarioResponse(
                        id,
                        "USR003",
                        "Luis",
                        "Torres",
                        "ltorres",
                        "ADMIN",
                        true,
                        LocalDate.now(),
                        LocalDate.now()
                );

                when(usuarioService.buscarUsuarioPorId(id))
                        .thenReturn(usuario);

                mockMvc.perform(
                        MockMvcRequestBuilders.get("/api/usuarios/{id}", id)
                                .accept(MediaType.APPLICATION_JSON)
                )
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(id.toString()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.codigo").value("USR003"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.nombres").value("Luis"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.username").value("ltorres"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.rol").value("ADMIN"));
        }


        @Test
        public void testActualizarUsuario() throws Exception {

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

                UsuarioResponse usuarioActualizado = new UsuarioResponse(
                        id,
                        "USR003",
                        "Luis Alberto",
                        "Torres",
                        "ltorres",
                        "ADMIN",
                        true,
                        LocalDate.now(),
                        LocalDate.now()
                );

                when(usuarioService.actualizarUsuario(
                        org.mockito.ArgumentMatchers.eq(id),
                        org.mockito.ArgumentMatchers.any(UsuarioRequest.class)
                )).thenReturn(usuarioActualizado);

                mockMvc.perform(
                        MockMvcRequestBuilders.put("/api/usuarios/{id}", id)
                                .contentType(MediaType.APPLICATION_JSON)
                                .accept(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(id.toString()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.codigo").value("USR003"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.nombres").value("Luis Alberto"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.username").value("ltorres"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.activo").value(true))
                .andExpect(MockMvcResultMatchers.jsonPath("$.password").doesNotExist());
        }


        @Test
        public void testBuscarUsuarioPorCodigoNoEncontrado() throws Exception {

                when(usuarioService.buscarPorCodigo("NOEXISTE"))
                        .thenThrow(new RecursoNoEncontradoException(
                                "Usuario no encontrado"
                        ));

                mockMvc.perform(
                        MockMvcRequestBuilders.get("/api/usuarios/codigo/NOEXISTE")
                                .accept(MediaType.APPLICATION_JSON)
                )
                .andExpect(MockMvcResultMatchers.status().isNotFound());
        }

        @Test
        public void testBuscarUsuarioPorIdNoEncontrado() throws Exception {

                UUID id = UUID.fromString(
                        "00000000-0000-0000-0000-000000000000"
                );

                when(usuarioService.buscarUsuarioPorId(id))
                        .thenThrow(new RecursoNoEncontradoException(
                                "Usuario no encontrado"
                        ));

                mockMvc.perform(
                        MockMvcRequestBuilders.get("/api/usuarios/{id}", id)
                                .accept(MediaType.APPLICATION_JSON)
                )
                .andExpect(MockMvcResultMatchers.status().isNotFound());
        }

        @Test
        public void testActualizarUsuarioNoEncontrado() throws Exception {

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
                        org.mockito.ArgumentMatchers.eq(id),
                        org.mockito.ArgumentMatchers.any(UsuarioRequest.class)
                )).thenThrow(
                        new RecursoNoEncontradoException("Usuario no encontrado")
                );

                mockMvc.perform(
                        MockMvcRequestBuilders.put("/api/usuarios/{id}", id)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(MockMvcResultMatchers.status().isNotFound());
        }
}