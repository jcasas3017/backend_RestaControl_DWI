package com.utp.restacontrol.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.security.test.context.support.WithMockUser;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "jcasas", roles = {"ADMIN"})
public class UsuarioControllerTest {

    @Autowired
    MockMvc mockMvc;


    @Test
    public void testListarUsuarios() throws Exception {

        URI uri = new URI("/api/usuarios");

        MockHttpServletRequestBuilder req =
                MockMvcRequestBuilders
                        .get(uri)
                        .accept(MediaType.APPLICATION_JSON);

        MvcResult result =
                mockMvc.perform(req).andReturn();

        assertEquals(
                HttpStatus.OK.value(),
                result.getResponse().getStatus()
        );
    }


    @Test
    public void testListarUsuariosContenidoNoVacio() throws Exception {

        String json = """
                {
                    "codigo": "USR001",
                    "nombres": "Juan",
                    "apellidos": "Perez",
                    "username": "juan.perez",
                    "password": "123456",
                    "rol": "VENDEDOR",
                    "activo": true
                }
                """;

        MockHttpServletRequestBuilder registrar =
                MockMvcRequestBuilders
                        .post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json);

        mockMvc.perform(registrar).andReturn();


        URI uri = new URI("/api/usuarios");

        MockHttpServletRequestBuilder req =
                MockMvcRequestBuilders
                        .get(uri)
                        .accept(MediaType.APPLICATION_JSON);

        MvcResult result =
                mockMvc.perform(req).andReturn();

        String contenido =
                result.getResponse().getContentAsString();

        assertFalse(contenido.isEmpty());
    }


    @Test
    public void testListarUsuariosContentTypeJson() throws Exception {

        URI uri = new URI("/api/usuarios");

        MockHttpServletRequestBuilder req =
                MockMvcRequestBuilders
                        .get(uri)
                        .accept(MediaType.APPLICATION_JSON);

        MvcResult result =
                mockMvc.perform(req).andReturn();

        String contentType =
                result.getResponse().getContentType();

        assertTrue(
                contentType != null &&
                contentType.startsWith("application/json")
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

        MockHttpServletRequestBuilder req =
                MockMvcRequestBuilders
                        .post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(json);

        MvcResult result =
                mockMvc.perform(req).andReturn();

        assertEquals(
                HttpStatus.CREATED.value(),
                result.getResponse().getStatus()
        );
    }


    @Test
    public void testRegistrarUsuarioVerificarDatos() throws Exception {

        String json = """
                {
                    "codigo": "USR101",
                    "nombres": "Luis",
                    "apellidos": "Garcia",
                    "username": "luis.garcia",
                    "password": "123456",
                    "rol": "ADMIN",
                    "activo": true
                }
                """;

        MockHttpServletRequestBuilder req =
                MockMvcRequestBuilders
                        .post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(json);

        MvcResult result =
                mockMvc.perform(req).andReturn();

        String contenido =
                result.getResponse().getContentAsString();

        assertEquals(
                HttpStatus.CREATED.value(),
                result.getResponse().getStatus()
        );

        assertTrue(
                contenido.contains("\"codigo\":\"USR101\"")
        );

        assertTrue(
                contenido.contains("\"nombres\":\"Luis\"")
        );

        assertTrue(
                contenido.contains("\"apellidos\":\"Garcia\"")
        );

        assertTrue(
                contenido.contains("\"username\":\"luis.garcia\"")
        );

        assertTrue(
                contenido.contains("\"rol\":\"ADMIN\"")
        );

        assertTrue(
                contenido.contains("\"activo\":true")
        );
    }


    @Test
    public void testBuscarUsuarioPorCodigo() throws Exception {

        String json = """
                {
                    "codigo": "USR102",
                    "nombres": "Carlos",
                    "apellidos": "Torres",
                    "username": "carlos.torres",
                    "password": "123456",
                    "rol": "VENDEDOR",
                    "activo": true
                }
                """;

        MockHttpServletRequestBuilder registrar =
                MockMvcRequestBuilders
                        .post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json);

        mockMvc.perform(registrar).andReturn();


        URI uri =
                new URI("/api/usuarios/codigo/USR102");

        MockHttpServletRequestBuilder buscar =
                MockMvcRequestBuilders
                        .get(uri)
                        .accept(MediaType.APPLICATION_JSON);

        MvcResult result =
                mockMvc.perform(buscar).andReturn();

        String contenido =
                result.getResponse().getContentAsString();

        assertEquals(
                HttpStatus.OK.value(),
                result.getResponse().getStatus()
        );

        assertTrue(
                contenido.contains("\"codigo\":\"USR102\"")
        );

        assertTrue(
                contenido.contains("\"nombres\":\"Carlos\"")
        );
    }


    @Test
    public void testBuscarUsuarioPorId() throws Exception {

        String json = """
                {
                    "codigo": "USR103",
                    "nombres": "Ana",
                    "apellidos": "Lopez",
                    "username": "ana.lopez",
                    "password": "123456",
                    "rol": "VENDEDOR",
                    "activo": true
                }
                """;

        MockHttpServletRequestBuilder registrar =
                MockMvcRequestBuilders
                        .post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(json);

        MvcResult registro =
                mockMvc.perform(registrar).andReturn();

        String contenidoRegistro =
                registro.getResponse().getContentAsString();

        assertEquals(
                HttpStatus.CREATED.value(),
                registro.getResponse().getStatus()
        );

        String id =
                contenidoRegistro
                        .split("\"id\":\"")[1]
                        .split("\"")[0];

        MockHttpServletRequestBuilder buscar =
                MockMvcRequestBuilders
                        .get("/api/usuarios/" + id)
                        .accept(MediaType.APPLICATION_JSON);

        MvcResult resultado =
                mockMvc.perform(buscar).andReturn();

        String contenido =
                resultado.getResponse().getContentAsString();

        assertEquals(
                HttpStatus.OK.value(),
                resultado.getResponse().getStatus()
        );

        assertTrue(
                contenido.contains("\"id\":\"" + id + "\"")
        );

        assertTrue(
                contenido.contains("\"codigo\":\"USR103\"")
        );
    }


    @Test
    public void testActualizarUsuario() throws Exception {

        String jsonRegistro = """
                {
                    "codigo": "USR104",
                    "nombres": "Luis",
                    "apellidos": "Perez",
                    "username": "luis.perez",
                    "password": "123456",
                    "rol": "VENDEDOR",
                    "activo": true
                }
                """;

        MockHttpServletRequestBuilder registrar =
                MockMvcRequestBuilders
                        .post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(jsonRegistro);

        MvcResult registro =
                mockMvc.perform(registrar).andReturn();

        String contenidoRegistro =
                registro.getResponse().getContentAsString();

        assertEquals(
                HttpStatus.CREATED.value(),
                registro.getResponse().getStatus()
        );

        String id =
                contenidoRegistro
                        .split("\"id\":\"")[1]
                        .split("\"")[0];


        String jsonActualizacion = """
                {
                    "codigo": "USR104",
                    "nombres": "Luis Alberto",
                    "apellidos": "Perez",
                    "username": "luis.alberto",
                    "password": "654321",
                    "rol": "ADMIN",
                    "activo": true
                }
                """;

        MockHttpServletRequestBuilder actualizar =
                MockMvcRequestBuilders
                        .put("/api/usuarios/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(jsonActualizacion);

        MvcResult resultado =
                mockMvc.perform(actualizar).andReturn();

        String contenidoActualizado =
                resultado.getResponse().getContentAsString();

        assertEquals(
                HttpStatus.OK.value(),
                resultado.getResponse().getStatus()
        );

        assertTrue(
                contenidoActualizado
                        .contains("\"nombres\":\"Luis Alberto\"")
        );

        assertTrue(
                contenidoActualizado
                        .contains("\"rol\":\"ADMIN\"")
        );

        assertTrue(
                contenidoActualizado
                        .contains("\"username\":\"luis.alberto\"")
        );
    }


    @Test
    public void testBuscarUsuarioPorCodigoNoEncontrado()
            throws Exception {

        MockHttpServletRequestBuilder req =
                MockMvcRequestBuilders
                        .get("/api/usuarios/codigo/NO_EXISTE")
                        .accept(MediaType.APPLICATION_JSON);

        MvcResult result =
                mockMvc.perform(req).andReturn();

        assertEquals(
                HttpStatus.NOT_FOUND.value(),
                result.getResponse().getStatus()
        );
    }


    @Test
    public void testBuscarUsuarioPorIdNoEncontrado()
            throws Exception {

        String id =
                "00000000-0000-0000-0000-000000000000";

        MockHttpServletRequestBuilder req =
                MockMvcRequestBuilders
                        .get("/api/usuarios/" + id)
                        .accept(MediaType.APPLICATION_JSON);

        MvcResult result =
                mockMvc.perform(req).andReturn();

        assertEquals(
                HttpStatus.NOT_FOUND.value(),
                result.getResponse().getStatus()
        );
    }
}