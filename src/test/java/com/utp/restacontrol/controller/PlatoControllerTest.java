package com.utp.restacontrol.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.URI;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.security.test.context.support.WithMockUser;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "jcasas", roles = {"ADMIN"})
public class PlatoControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    public void testListarPlatos() throws Exception {

        URI uri = new URI("/api/platos");

        MockHttpServletRequestBuilder req =
                MockMvcRequestBuilders
                        .get(uri)
                        .accept(MediaType.APPLICATION_JSON);

        MvcResult result = mockMvc.perform(req).andReturn();

        assertEquals(
                HttpStatus.OK.value(),
                result.getResponse().getStatus()
        );
    }

    @Test
    public void testListarPlatosContenidoNoVacio() throws Exception {

        URI uri = new URI("/api/platos");

        MockHttpServletRequestBuilder req =
                MockMvcRequestBuilders
                        .get(uri)
                        .accept(MediaType.APPLICATION_JSON);

        MvcResult result = mockMvc.perform(req).andReturn();

        String contenido = result.getResponse().getContentAsString();

        assertEquals(false, contenido.isEmpty());
    }

    @Test
    public void testListarPlatosContentTypeJson() throws Exception {

        URI uri = new URI("/api/platos");

        MockHttpServletRequestBuilder req =
                MockMvcRequestBuilders
                        .get(uri)
                        .accept(MediaType.APPLICATION_JSON);

        MvcResult result = mockMvc.perform(req).andReturn();

        String contentType = result.getResponse().getContentType();

        assertEquals("application/json", contentType);
    }


    @Test
    public void testBuscarPlatoPorCodigoExistente() throws Exception {

        URI uri = new URI("/api/platos/codigo/PLA001");

        MockHttpServletRequestBuilder req =
                MockMvcRequestBuilders
                        .get(uri)
                        .accept(MediaType.APPLICATION_JSON);

        MvcResult result = mockMvc.perform(req).andReturn();

        assertEquals(
                HttpStatus.OK.value(),
                result.getResponse().getStatus()
        );
    }

    @Test
    public void testBuscarPlatoPorCodigoContenidoCorrecto() throws Exception {

        URI uri = new URI("/api/platos/codigo/PLA001");

        MockHttpServletRequestBuilder req =
                MockMvcRequestBuilders
                        .get(uri)
                        .accept(MediaType.APPLICATION_JSON);

        MvcResult result = mockMvc.perform(req).andReturn();

        String contenido = result.getResponse().getContentAsString();

        assertEquals(
                true,
                contenido.contains("\"codigo\":\"PLA001\"")
        );
    }

    @Test
    public void testBuscarPlatoPorCodigoNoExiste() throws Exception {

        URI uri = new URI("/api/platos/codigo/PLA999");

        MockHttpServletRequestBuilder req =
                MockMvcRequestBuilders
                        .get(uri)
                        .accept(MediaType.APPLICATION_JSON);

        MvcResult result = mockMvc.perform(req).andReturn();

        assertEquals(
                HttpStatus.NOT_FOUND.value(),
                result.getResponse().getStatus()
        );
    }


    @Test
    public void testRegistrarPlatoCorrectamente() throws Exception {

        String json = """
            {
            "codigo": "PLA003",
            "idCategoria": "fc380e58-4425-4d8d-a89e-a879d388a600",
            "nombre": "Ají de Gallina",
            "descripcion": "Ají de gallina con arroz y papa",
            "precio": 25.50,
            "disponible": true,
            "activo": true
            }
            """;

        URI uri = new URI("/api/platos");

        MockHttpServletRequestBuilder req =
                MockMvcRequestBuilders
                        .post(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                        .accept(MediaType.APPLICATION_JSON);

        MvcResult result = mockMvc.perform(req).andReturn();

        assertEquals(
                HttpStatus.CREATED.value(),
                result.getResponse().getStatus()
        );
    }

    @Test
    public void testRegistrarPlatoDevuelveCodigoCorrecto() throws Exception {

        String json = """
            {
            "codigo": "PLA004",
            "idCategoria": "fc380e58-4425-4d8d-a89e-a879d388a600",
            "nombre": "Causa Limeña",
            "descripcion": "Causa rellena de pollo",
            "precio": 18.50,
            "disponible": true,
            "activo": true
            }
            """;

        URI uri = new URI("/api/platos");

        MockHttpServletRequestBuilder req =
                MockMvcRequestBuilders
                        .post(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                        .accept(MediaType.APPLICATION_JSON);

        MvcResult result = mockMvc.perform(req).andReturn();

        String contenido =
                result.getResponse().getContentAsString();

        assertEquals(
                true,
                contenido.contains("\"codigo\":\"PLA004\"")
        );
    }
    @Test
    public void testRegistrarPlatoContentTypeJson() throws Exception {

        String json = """
            {
            "codigo": "PLA005",
            "idCategoria": "fc380e58-4425-4d8d-a89e-a879d388a600",
            "nombre": "Seco de Res",
            "descripcion": "Seco de res con frejoles y arroz",
            "precio": 29.90,
            "disponible": true,
            "activo": true
            }
            """;

        URI uri = new URI("/api/platos");

        MockHttpServletRequestBuilder req =
                MockMvcRequestBuilders
                        .post(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                        .accept(MediaType.APPLICATION_JSON);

        MvcResult result = mockMvc.perform(req).andReturn();

        assertEquals(
                "application/json",
                result.getResponse().getContentType()
        );
    }


    @Test
    public void testActualizarPlatoCorrectamente() throws Exception {

        // 1. Obtener la lista de platos
        URI uriLista = new URI("/api/platos");

        MockHttpServletRequestBuilder reqLista =
                MockMvcRequestBuilders
                        .get(uriLista)
                        .accept(MediaType.APPLICATION_JSON);

        MvcResult resultLista =
                mockMvc.perform(reqLista).andReturn();

        String contenidoLista =
                resultLista.getResponse().getContentAsString();

        // Tomamos el primer id de forma simple
        String id = contenidoLista
                .split("\"id\":\"")[1]
                .split("\"")[0];

        String json = """
            {
            "codigo": "PLA001",
            "idCategoria": "fc380e58-4425-4d8d-a89e-a879d388a600",
            "nombre": "Lomo Saltado Especial",
            "descripcion": "Lomo saltado actualizado",
            "precio": 31.90,
            "disponible": true,
            "activo": true
            }
            """;

        URI uri = new URI("/api/platos/" + id);

        MockHttpServletRequestBuilder req =
                MockMvcRequestBuilders
                        .put(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                        .accept(MediaType.APPLICATION_JSON);

        MvcResult result =
                mockMvc.perform(req).andReturn();

        assertEquals(
                HttpStatus.OK.value(),
                result.getResponse().getStatus()
        );
    }

    @Test
    public void testActualizarPlatoDevuelveNombreActualizado() throws Exception {

        URI uriLista = new URI("/api/platos");

        MvcResult resultLista =
                mockMvc.perform(
                        MockMvcRequestBuilders
                                .get(uriLista)
                                .accept(MediaType.APPLICATION_JSON)
                ).andReturn();

        String contenidoLista =
                resultLista.getResponse().getContentAsString();

        String id = contenidoLista
                .split("\"id\":\"")[1]
                .split("\"")[0];

        String json = """
            {
            "codigo": "PLA001",
            "idCategoria": "fc380e58-4425-4d8d-a89e-a879d388a600",
            "nombre": "Lomo Saltado Premium",
            "descripcion": "Versión actualizada",
            "precio": 35.00,
            "disponible": true,
            "activo": true
            }
            """;

        URI uri = new URI("/api/platos/" + id);

        MvcResult result =
                mockMvc.perform(
                        MockMvcRequestBuilders
                                .put(uri)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                                .accept(MediaType.APPLICATION_JSON)
                ).andReturn();

        String contenido =
                result.getResponse().getContentAsString();

        assertEquals(
                true,
                contenido.contains("\"nombre\":\"Lomo Saltado Premium\"")
        );
    }

    @Test
    public void testActualizarPlatoNoExiste() throws Exception {

        String idInexistente =
                "11111111-1111-1111-1111-111111111111";

        String json = """
            {
            "codigo": "PLA999",
            "idCategoria": "fc380e58-4425-4d8d-a89e-a879d388a600",
            "nombre": "Plato inexistente",
            "descripcion": "Prueba",
            "precio": 10.00,
            "disponible": true,
            "activo": true
            }
            """;

        URI uri =
                new URI("/api/platos/" + idInexistente);

        MvcResult result =
                mockMvc.perform(
                        MockMvcRequestBuilders
                                .put(uri)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                                .accept(MediaType.APPLICATION_JSON)
                ).andReturn();

        assertEquals(
                HttpStatus.NOT_FOUND.value(),
                result.getResponse().getStatus()
        );
    }

    @Test
        @WithMockUser(username = "torres", roles = {"USER"})
        public void testRegistrarPlatoSinPermisos() throws Exception {

        String json = """
                {
                "codigo": "PLA005",
                "nombre": "Causa Limeña",
                "precio": 18.50,
                "disponible": true,
                "activo": true
                }
                """;

        mockMvc.perform(
                MockMvcRequestBuilders.post("/api/platos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)
        )
        .andExpect(status().isForbidden());
        }
 


}