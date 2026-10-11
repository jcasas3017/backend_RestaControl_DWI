package com.utp.restacontrol.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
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
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.utp.restacontrol.dto.PlatoRequest;
import com.utp.restacontrol.dto.PlatoResponse;
import com.utp.restacontrol.service.PlatoService;
import com.utp.restacontrol.util.JwtUtil;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import com.utp.restacontrol.exception.RecursoNoEncontradoException;

import static org.mockito.Mockito.when;


@WebMvcTest(PlatoController.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
public class PlatoControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    private PlatoService platoService;
    @MockitoBean
    private JwtUtil jwtUtil;

    @Test
        @WithMockUser(username = "jcasas", roles = {"ADMIN"})
        public void testListarPlatos() throws Exception {

        when(platoService.listarPlatos())
                .thenReturn(List.of());

        mockMvc.perform(
                MockMvcRequestBuilders.get("/api/platos")
                        .accept(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isOk())
        .andExpect(content().json("[]"));
        }

    @Test
        @WithMockUser(username = "jcasas", roles = {"ADMIN"})
        public void testListarPlatosContenidoNoVacio() throws Exception {

        PlatoResponse plato = new PlatoResponse(
                UUID.fromString("11111111-1111-1111-1111-111111111111"),
                "PLA001",
                UUID.fromString("22222222-2222-2222-2222-222222222222"),
                "Lomo Saltado",
                "Plato típico peruano",
                new BigDecimal("30.00"),
                true,
                true
        );

        when(platoService.listarPlatos())
                .thenReturn(List.of(plato));

        mockMvc.perform(
                MockMvcRequestBuilders.get("/api/platos")
                        .accept(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].codigo").value("PLA001"))
        .andExpect(jsonPath("$[0].nombre").value("Lomo Saltado"))
        .andExpect(jsonPath("$[0].precio").value(30.00));
        }

    @Test
        @WithMockUser(username = "jcasas", roles = {"ADMIN"})
        public void testListarPlatosContentTypeJson() throws Exception {

        when(platoService.listarPlatos())
                .thenReturn(List.of());

        mockMvc.perform(
                MockMvcRequestBuilders.get("/api/platos")
                        .accept(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(
                MediaType.APPLICATION_JSON
        ));
        }


    @Test
        @WithMockUser(username = "jcasas", roles = {"ADMIN"})
        public void testBuscarPlatoPorCodigoExistente() throws Exception {

        PlatoResponse plato = new PlatoResponse(
                UUID.fromString("11111111-1111-1111-1111-111111111111"),
                "PLA001",
                UUID.fromString("22222222-2222-2222-2222-222222222222"),
                "Lomo Saltado",
                "Plato típico peruano",
                new BigDecimal("30.00"),
                true,
                true
        );

        when(platoService.buscarPorCodigo("PLA001"))
                .thenReturn(plato);

        mockMvc.perform(
                MockMvcRequestBuilders.get("/api/platos/codigo/PLA001")
                        .accept(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.codigo").value("PLA001"));
        }

    @Test
        @WithMockUser(username = "jcasas", roles = {"ADMIN"})
        public void testBuscarPlatoPorCodigoContenidoCorrecto() throws Exception {

        PlatoResponse plato = new PlatoResponse(
                UUID.fromString("11111111-1111-1111-1111-111111111111"),
                "PLA001",
                UUID.fromString("22222222-2222-2222-2222-222222222222"),
                "Lomo Saltado",
                "Plato típico peruano",
                new BigDecimal("30.00"),
                true,
                true
        );

        when(platoService.buscarPorCodigo("PLA001"))
                .thenReturn(plato);

        mockMvc.perform(
                MockMvcRequestBuilders.get("/api/platos/codigo/PLA001")
                        .accept(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.codigo").value("PLA001"))
        .andExpect(jsonPath("$.nombre").value("Lomo Saltado"))
        .andExpect(jsonPath("$.precio").value(30.00))
        .andExpect(jsonPath("$.activo").value(true));
        }

    @Test
        @WithMockUser(username = "jcasas", roles = {"ADMIN"})
        public void testBuscarPlatoPorCodigoNoExiste() throws Exception {

        // Simular que el servicio no encuentra el plato
        when(platoService.buscarPorCodigo("PLA999"))
                .thenThrow(
                        new RecursoNoEncontradoException(
                                "Plato no encontrado con código: PLA999"
                        )
                );

        // Ejecutar la petición GET
        mockMvc.perform(
                MockMvcRequestBuilders.get("/api/platos/codigo/PLA999")
                        .accept(MediaType.APPLICATION_JSON)
        )
        // Verificar que devuelve HTTP 404
        .andExpect(status().isNotFound());
        }


    @Test
        @WithMockUser(username = "jcasas", roles = {"ADMIN"})
        public void testRegistrarPlatoCorrectamente() throws Exception {

        PlatoResponse platoSimulado = new PlatoResponse(
                UUID.fromString("11111111-1111-1111-1111-111111111111"),
                "PLA003",
                UUID.fromString("22222222-2222-2222-2222-222222222222"),
                "Ají de Gallina",
                "Ají de gallina con arroz y papa",
                new BigDecimal("25.50"),
                true,
                true
        );

        when(platoService.registrarPlato(
                org.mockito.ArgumentMatchers.any(PlatoRequest.class)
        )).thenReturn(platoSimulado);

        String json = """
                {
                "idCategoria": "22222222-2222-2222-2222-222222222222",
                "nombre": "Ají de Gallina",
                "descripcion": "Ají de gallina con arroz y papa",
                "precio": 25.50,
                "disponible": true,
                "activo": true
                }
                """;

        mockMvc.perform(
                MockMvcRequestBuilders.post("/api/platos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                        .accept(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.codigo").value("PLA003"))
        .andExpect(jsonPath("$.nombre").value("Ají de Gallina"));
        }


    
    @Test
        @WithMockUser(username = "jcasas", roles = {"ADMIN"})
        public void testActualizarPlatoCorrectamente() throws Exception {

        // 1. Simular el ID de un plato existente
        UUID idPlato = UUID.fromString(
                "11111111-1111-1111-1111-111111111111"
        );

        UUID idCategoria = UUID.fromString(
                "22222222-2222-2222-2222-222222222222"
        );

        // 2. Simular el plato actualizado
        PlatoResponse platoActualizado = new PlatoResponse(
                idPlato,
                "PLA001",
                idCategoria,
                "Lomo Saltado Especial",
                "Lomo saltado actualizado",
                new BigDecimal("31.90"),
                true,
                true
        );

        // 3. Simular la respuesta del servicio
        when(platoService.actualizarPlato(
                org.mockito.ArgumentMatchers.eq(idPlato),
                org.mockito.ArgumentMatchers.any(PlatoRequest.class)
        )).thenReturn(platoActualizado);

        // 4. Preparar los datos de actualización
        String json = """
                {
                "idCategoria": "22222222-2222-2222-2222-222222222222",
                "nombre": "Lomo Saltado Especial",
                "descripcion": "Lomo saltado actualizado",
                "precio": 31.90,
                "disponible": true,
                "activo": true
                }
                """;

        // 5. Ejecutar la petición PUT
        mockMvc.perform(
                MockMvcRequestBuilders.put("/api/platos/" + idPlato)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                        .accept(MediaType.APPLICATION_JSON)
        )
        // 6. Verificar la respuesta
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.nombre").value("Lomo Saltado Especial"))
        .andExpect(jsonPath("$.precio").value(31.90));
        }

        @Test
        @WithMockUser(username = "jcasas", roles = {"ADMIN"})
        public void testActualizarPlatoDevuelveNombreActualizado() throws Exception {

        UUID idPlato = UUID.fromString(
                "11111111-1111-1111-1111-111111111111"
        );

        UUID idCategoria = UUID.fromString(
                "22222222-2222-2222-2222-222222222222"
        );

        // Simular el plato después de actualizarlo
        PlatoResponse platoActualizado = new PlatoResponse(
                idPlato,
                "PLA001",
                idCategoria,
                "Lomo Saltado Premium",
                "Versión actualizada",
                new BigDecimal("35.00"),
                true,
                true
        );

        // Simular la respuesta del servicio
        when(platoService.actualizarPlato(
                org.mockito.ArgumentMatchers.eq(idPlato),
                org.mockito.ArgumentMatchers.any(PlatoRequest.class)
        )).thenReturn(platoActualizado);

        String json = """
                {
                "idCategoria": "22222222-2222-2222-2222-222222222222",
                "nombre": "Lomo Saltado Premium",
                "descripcion": "Versión actualizada",
                "precio": 35.00,
                "disponible": true,
                "activo": true
                }
                """;

        mockMvc.perform(
                MockMvcRequestBuilders.put("/api/platos/" + idPlato)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                        .accept(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.nombre").value("Lomo Saltado Premium"))
        .andExpect(jsonPath("$.descripcion").value("Versión actualizada"))
        .andExpect(jsonPath("$.precio").value(35.00));
        }

        @Test
        @WithMockUser(username = "jcasas", roles = {"ADMIN"})
        public void testActualizarPlatoNoExiste() throws Exception {

        // 1. Simular un ID de plato inexistente
        UUID idInexistente = UUID.fromString(
                "99999999-9999-9999-9999-999999999999"
        );

        // 2. Simular que el servicio no encuentra el plato
        when(platoService.actualizarPlato(
                org.mockito.ArgumentMatchers.eq(idInexistente),
                org.mockito.ArgumentMatchers.any(PlatoRequest.class)
        )).thenThrow(
                new RecursoNoEncontradoException("Plato no encontrado")
        );

        // 3. Preparar los datos de actualización
        String json = """
                {
                "idCategoria": "22222222-2222-2222-2222-222222222222",
                "nombre": "Plato inexistente",
                "descripcion": "Prueba de actualización",
                "precio": 10.00,
                "disponible": true,
                "activo": true
                }
                """;

        // 4. Ejecutar la petición PUT y validar HTTP 404
        mockMvc.perform(
                MockMvcRequestBuilders.put("/api/platos/" + idInexistente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                        .accept(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isNotFound());
        }

        @Test
        @WithMockUser(username = "jcasas", roles = {"ADMIN"})
        public void testRegistrarPlatoDatosCorrectos() throws Exception {

        UUID idPlato = UUID.fromString(
                "11111111-1111-1111-1111-111111111111"
        );

        UUID idCategoria = UUID.fromString(
                "22222222-2222-2222-2222-222222222222"
        );

        PlatoResponse platoSimulado = new PlatoResponse(
                idPlato,
                "PLA003",
                idCategoria,
                "Ají de Gallina",
                "Ají de gallina con arroz y papa",
                new BigDecimal("25.50"),
                true,
                true
        );

        when(platoService.registrarPlato(
                org.mockito.ArgumentMatchers.any(PlatoRequest.class)
        )).thenReturn(platoSimulado);

        String json = """
                {
                "idCategoria": "22222222-2222-2222-2222-222222222222",
                "nombre": "Ají de Gallina",
                "descripcion": "Ají de gallina con arroz y papa",
                "precio": 25.50,
                "disponible": true,
                "activo": true
                }
                """;

        mockMvc.perform(
                MockMvcRequestBuilders.post("/api/platos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                        .accept(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(idPlato.toString()))
        .andExpect(jsonPath("$.codigo").value("PLA003"))
        .andExpect(jsonPath("$.nombre").value("Ají de Gallina"))
        .andExpect(jsonPath("$.precio").value(25.50))
        .andExpect(jsonPath("$.disponible").value(true))
        .andExpect(jsonPath("$.activo").value(true));
        }
        

        @Test
        @WithMockUser(username = "jcasas", roles = {"ADMIN"})
        public void testRegistrarPlatoRespuestaJson() throws Exception {

        PlatoResponse platoSimulado = new PlatoResponse(
                UUID.fromString("11111111-1111-1111-1111-111111111111"),
                "PLA003",
                UUID.fromString("22222222-2222-2222-2222-222222222222"),
                "Ají de Gallina",
                "Ají de gallina con arroz y papa",
                new BigDecimal("25.50"),
                true,
                true
        );

        when(platoService.registrarPlato(
                org.mockito.ArgumentMatchers.any(PlatoRequest.class)
        )).thenReturn(platoSimulado);

        String json = """
                {
                "idCategoria": "22222222-2222-2222-2222-222222222222",
                "nombre": "Ají de Gallina",
                "descripcion": "Ají de gallina con arroz y papa",
                "precio": 25.50,
                "disponible": true,
                "activo": true
                }
                """;

        mockMvc.perform(
                MockMvcRequestBuilders.post("/api/platos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                        .accept(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isCreated())
        .andExpect(content().contentTypeCompatibleWith(
                MediaType.APPLICATION_JSON
        ))
        .andExpect(jsonPath("$.codigo").value("PLA003"));
        }


}