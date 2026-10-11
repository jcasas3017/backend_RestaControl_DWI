package com.utp.restacontrol.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.ActiveProfiles;

import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.utp.restacontrol.service.CategoriaService;
import com.utp.restacontrol.util.JwtUtil;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import java.util.UUID;
import com.utp.restacontrol.dto.CategoriaResponse;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import com.utp.restacontrol.exception.RecursoNoEncontradoException;

@WebMvcTest(CategoriaController.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
public class CategoriaControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    private CategoriaService categoriaService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @Test
    @WithMockUser(username = "jcasas", roles = {"ADMIN"})
    public void testListarCategorias() throws Exception {

        // Simular una lista vacía de categorías
        when(categoriaService.listarCategorias())
                .thenReturn(List.of());

        // Ejecutar GET /api/categorias
        mockMvc.perform(
                MockMvcRequestBuilders.get("/api/categorias")
                        .accept(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isOk())
        .andExpect(content().json("[]"));
    }


    @Test
    @WithMockUser(username = "jcasas", roles = {"ADMIN"})
    public void testListarCategoriasContenidoNoVacio() throws Exception {

        // 1. Crear una categoría simulada
        UUID idCategoria = UUID.fromString(
                "11111111-1111-1111-1111-111111111111"
        );

        CategoriaResponse categoria = new CategoriaResponse(
                idCategoria,
                "CAT001",
                "Entradas",
                1,
                true
        );

        // 2. Simular la respuesta del servicio
        when(categoriaService.listarCategorias())
                .thenReturn(List.of(categoria));

        // 3. Ejecutar la petición GET
        mockMvc.perform(
                MockMvcRequestBuilders.get("/api/categorias")
                        .accept(MediaType.APPLICATION_JSON)
        )
        // 4. Validar los resultados
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value(idCategoria.toString()))
        .andExpect(jsonPath("$[0].codigo").value("CAT001"))
        .andExpect(jsonPath("$[0].nombre").value("Entradas"))
        .andExpect(jsonPath("$[0].orden").value(1))
        .andExpect(jsonPath("$[0].activo").value(true));
    }

    @Test
    @WithMockUser(username = "jcasas", roles = {"ADMIN"})
    public void testListarCategoriasContentTypeJson() throws Exception {

        // 1. Simular una lista vacía de categorías
        when(categoriaService.listarCategorias())
                .thenReturn(List.of());

        // 2. Ejecutar la petición GET
        mockMvc.perform(
                MockMvcRequestBuilders.get("/api/categorias")
                        .accept(MediaType.APPLICATION_JSON)
        )
        // 3. Validar código HTTP 200
        .andExpect(status().isOk())

        // 4. Validar que la respuesta sea JSON
        .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    @WithMockUser(username = "jcasas", roles = {"ADMIN"})
    public void testBuscarCategoriaPorCodigoExistente() throws Exception {

        // 1. Crear una categoría simulada
        UUID idCategoria = UUID.fromString(
                "11111111-1111-1111-1111-111111111111"
        );

        CategoriaResponse categoria = new CategoriaResponse(
                idCategoria,
                "CAT001",
                "Entradas",
                1,
                true
        );

        // 2. Simular la búsqueda en el servicio
        when(categoriaService.buscarPorCodigo("CAT001"))
                .thenReturn(categoria);

        // 3. Ejecutar GET y validar la respuesta
        mockMvc.perform(
                MockMvcRequestBuilders.get(
                        "/api/categorias/codigo/CAT001"
                )
                .accept(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.codigo").value("CAT001"))
        .andExpect(jsonPath("$.nombre").value("Entradas"));
    }

    @Test
    @WithMockUser(username = "jcasas", roles = {"ADMIN"})
    public void testBuscarCategoriaPorCodigoContenidoCorrecto() throws Exception {

        // 1. Crear una categoría simulada
        UUID idCategoria = UUID.fromString(
                "11111111-1111-1111-1111-111111111111"
        );

        CategoriaResponse categoria = new CategoriaResponse(
                idCategoria,
                "CAT002",
                "Platos principales",
                2,
                true
        );

        // 2. Simular la respuesta del servicio
        when(categoriaService.buscarPorCodigo("CAT002"))
                .thenReturn(categoria);

        // 3. Ejecutar la petición GET
        mockMvc.perform(
                MockMvcRequestBuilders.get(
                        "/api/categorias/codigo/CAT002"
                )
                .accept(MediaType.APPLICATION_JSON)
        )
        // 4. Validar la respuesta HTTP
        .andExpect(status().isOk())

        // 5. Validar todos los campos del DTO
        .andExpect(jsonPath("$.id").value(idCategoria.toString()))
        .andExpect(jsonPath("$.codigo").value("CAT002"))
        .andExpect(jsonPath("$.nombre").value("Platos principales"))
        .andExpect(jsonPath("$.orden").value(2))
        .andExpect(jsonPath("$.activo").value(true));
    }

    @Test
    @WithMockUser(username = "jcasas", roles = {"ADMIN"})
    public void testBuscarCategoriaPorCodigoNoExiste() throws Exception {

        // 1. Simular que la categoría no existe
        when(categoriaService.buscarPorCodigo("CAT999"))
                .thenThrow(
                    new RecursoNoEncontradoException(
                        "Categoría no encontrada"
                    )
                );

        // 2. Ejecutar GET y validar HTTP 404
        mockMvc.perform(
                MockMvcRequestBuilders.get(
                        "/api/categorias/codigo/CAT999"
                )
                .accept(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "jcasas", roles = {"ADMIN"})
    public void testRegistrarCategoriaCorrectamente() throws Exception {

        // 1. Crear una categoría simulada
        UUID idCategoria = UUID.fromString(
                "11111111-1111-1111-1111-111111111111"
        );

        CategoriaResponse categoria = new CategoriaResponse(
                idCategoria,
                "CAT003",
                "Bebidas",
                3,
                true
        );

        // 2. Simular el registro en el servicio
        when(categoriaService.registrarCategoria(
                org.mockito.ArgumentMatchers.any(
                        com.utp.restacontrol.dto.CategoriaRequest.class
                )
        )).thenReturn(categoria);

        // 3. Preparar los datos JSON
        String json = """
            {
                "codigo": "CAT003",
                "nombre": "Bebidas",
                "orden": 3,
                "activo": true
            }
            """;

        // 4. Ejecutar POST y validar la respuesta
        mockMvc.perform(
                MockMvcRequestBuilders.post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                        .accept(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.codigo").value("CAT003"))
        .andExpect(jsonPath("$.nombre").value("Bebidas"));
    }

    @Test
    @WithMockUser(username = "jcasas", roles = {"ADMIN"})
    public void testRegistrarCategoriaDatosCorrectos() throws Exception {

        // 1. Crear una categoría simulada
        UUID idCategoria = UUID.fromString(
                "33333333-3333-3333-3333-333333333333"
        );

        CategoriaResponse categoria = new CategoriaResponse(
                idCategoria,
                "CAT004",
                "Postres",
                4,
                true
        );

        // 2. Simular el registro en el servicio
        when(categoriaService.registrarCategoria(
                org.mockito.ArgumentMatchers.any(
                        com.utp.restacontrol.dto.CategoriaRequest.class
                )
        )).thenReturn(categoria);

        // 3. Preparar el JSON de la petición
        String json = """
            {
                "codigo": "CAT004",
                "nombre": "Postres",
                "orden": 4,
                "activo": true
            }
            """;

        // 4. Ejecutar POST y validar todos los campos
        mockMvc.perform(
                MockMvcRequestBuilders.post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                        .accept(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(idCategoria.toString()))
        .andExpect(jsonPath("$.codigo").value("CAT004"))
        .andExpect(jsonPath("$.nombre").value("Postres"))
        .andExpect(jsonPath("$.orden").value(4))
        .andExpect(jsonPath("$.activo").value(true));
    }

    @Test
    @WithMockUser(username = "jcasas", roles = {"ADMIN"})
    public void testRegistrarCategoriaRespuestaJson() throws Exception {

        // 1. Crear una categoría simulada
        UUID idCategoria = UUID.fromString(
                "44444444-4444-4444-4444-444444444444"
        );

        CategoriaResponse categoria = new CategoriaResponse(
                idCategoria,
                "CAT005",
                "Ensaladas",
                5,
                true
        );

        // 2. Simular el registro de la categoría
        when(categoriaService.registrarCategoria(
                org.mockito.ArgumentMatchers.any(
                        com.utp.restacontrol.dto.CategoriaRequest.class
                )
        )).thenReturn(categoria);

        // 3. Preparar el JSON de entrada
        String json = """
            {
                "codigo": "CAT005",
                "nombre": "Ensaladas",
                "orden": 5,
                "activo": true
            }
            """;

        // 4. Ejecutar POST y validar el formato JSON
        mockMvc.perform(
                MockMvcRequestBuilders.post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                        .accept(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isCreated())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.codigo").value("CAT005"));
    }

    @Test
    @WithMockUser(username = "jcasas", roles = {"ADMIN"})
    public void testActualizarCategoriaCorrectamente() throws Exception {

        // 1. Identificador de la categoría
        UUID idCategoria = UUID.fromString(
                "55555555-5555-5555-5555-555555555555"
        );

        // 2. Simular la categoría actualizada
        CategoriaResponse categoriaActualizada = new CategoriaResponse(
                idCategoria,
                "CAT006",
                "Bebidas actualizadas",
                6,
                true
        );

        // 3. Simular la respuesta del servicio
        when(categoriaService.actualizarCategoria(
                org.mockito.ArgumentMatchers.eq(idCategoria),
                org.mockito.ArgumentMatchers.any(
                        com.utp.restacontrol.dto.CategoriaRequest.class
                )
        )).thenReturn(categoriaActualizada);

        // 4. Preparar el JSON con los nuevos datos
        String json = """
            {
                "codigo": "CAT006",
                "nombre": "Bebidas actualizadas",
                "orden": 6,
                "activo": true
            }
            """;

        // 5. Ejecutar PUT y validar la respuesta
        mockMvc.perform(
                MockMvcRequestBuilders.put(
                        "/api/categorias/" + idCategoria
                )
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)
                .accept(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.codigo").value("CAT006"))
        .andExpect(jsonPath("$.nombre").value("Bebidas actualizadas"));
    }

    @Test
    @WithMockUser(username = "jcasas", roles = {"ADMIN"})
    public void testActualizarCategoriaDevuelveDatosActualizados() throws Exception {

        // 1. Identificador de la categoría
        UUID idCategoria = UUID.fromString(
                "66666666-6666-6666-6666-666666666666"
        );

        // 2. Crear la respuesta simulada
        CategoriaResponse categoriaActualizada = new CategoriaResponse(
                idCategoria,
                "CAT007",
                "Postres especiales",
                7,
                true
        );

        // 3. Simular la actualización en el servicio
        when(categoriaService.actualizarCategoria(
                org.mockito.ArgumentMatchers.eq(idCategoria),
                org.mockito.ArgumentMatchers.any(
                        com.utp.restacontrol.dto.CategoriaRequest.class
                )
        )).thenReturn(categoriaActualizada);

        // 4. Preparar el JSON con los datos actualizados
        String json = """
            {
                "codigo": "CAT007",
                "nombre": "Postres especiales",
                "orden": 7,
                "activo": true
            }
            """;

        // 5. Ejecutar PUT y validar todos los campos
        mockMvc.perform(
                MockMvcRequestBuilders.put(
                        "/api/categorias/" + idCategoria
                )
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)
                .accept(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(idCategoria.toString()))
        .andExpect(jsonPath("$.codigo").value("CAT007"))
        .andExpect(jsonPath("$.nombre").value("Postres especiales"))
        .andExpect(jsonPath("$.orden").value(7))
        .andExpect(jsonPath("$.activo").value(true));
    }

    @Test
    @WithMockUser(username = "jcasas", roles = {"ADMIN"})
    public void testActualizarCategoriaNoExiste() throws Exception {

        // 1. Identificador de una categoría inexistente
        UUID idCategoria = UUID.fromString(
                "99999999-9999-9999-9999-999999999999"
        );

        // 2. Simular que el servicio no encuentra la categoría
        when(categoriaService.actualizarCategoria(
                org.mockito.ArgumentMatchers.eq(idCategoria),
                org.mockito.ArgumentMatchers.any(
                        com.utp.restacontrol.dto.CategoriaRequest.class
                )
        )).thenThrow(
                new RecursoNoEncontradoException(
                        "Categoría no encontrada"
                )
        );

        // 3. Preparar el JSON
        String json = """
            {
                "codigo": "CAT999",
                "nombre": "Categoría inexistente",
                "orden": 9,
                "activo": true
            }
            """;

        // 4. Ejecutar PUT y validar HTTP 404
        mockMvc.perform(
                MockMvcRequestBuilders.put(
                        "/api/categorias/" + idCategoria
                )
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)
                .accept(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isNotFound());
    }

}
