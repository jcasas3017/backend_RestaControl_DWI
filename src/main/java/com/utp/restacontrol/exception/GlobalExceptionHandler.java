package com.utp.restacontrol.exception;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.http.HttpStatus;


@RestControllerAdvice
public class GlobalExceptionHandler {

    /** Recurso inexistente -> 404 Not Found. */
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> manejarRecursoNoEncontrado(
            RecursoNoEncontradoException ex,
            HttpServletRequest peticion) {

        return construirRespuesta(HttpStatus.NOT_FOUND, ex.getMessage(), peticion);
    }


    /** Recurso duplicado -> 409 Conflict. */
    @ExceptionHandler(RecursoDuplicadoException.class)
    public ResponseEntity<Map<String, Object>> manejarRecursoDuplicado(
            RecursoDuplicadoException ex,
            HttpServletRequest peticion) {

        return construirRespuesta(
                HttpStatus.CONFLICT,
                ex.getMessage(),
                peticion
        );
    }

    /** Datos de entrada invalidos -> 400 Bad Request. */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> manejarArgumentoInvalido(
            IllegalArgumentException ex,
            HttpServletRequest peticion) {

        return construirRespuesta(HttpStatus.BAD_REQUEST, ex.getMessage(), peticion);
    }

    /** Cuerpo JSON ausente o mal formado -> 400 Bad Request. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> manejarJsonIlegible(
            HttpMessageNotReadableException ex,
            HttpServletRequest peticion) {

        return construirRespuesta(
                HttpStatus.BAD_REQUEST,
                "El cuerpo de la peticion es invalido o esta mal formado",
                peticion);
    }

    /** Cualquier otro error no controlado -> 500 Internal Server Error. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> manejarErrorInterno(
            Exception ex,
            HttpServletRequest peticion) {

        return construirRespuesta(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocurrio un error inesperado en el servidor",
                peticion);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> manejarAccesoDenegado(
            AccessDeniedException ex,
            HttpServletRequest peticion) {

        return construirRespuesta(
                HttpStatus.FORBIDDEN,
                "No tiene permisos para realizar esta operación",
                peticion
        );
    }

    /**
     * Arma el cuerpo de la respuesta de error con una estructura homogenea.
     *
     * @param estado   codigo HTTP a devolver
     * @param mensaje  descripcion legible del error
     * @param peticion peticion HTTP en curso, para obtener la ruta
     * @return respuesta con el estado indicado y el cuerpo JSON del error
     */
    private ResponseEntity<Map<String, Object>> construirRespuesta(
            HttpStatus estado,
            String mensaje,
            HttpServletRequest peticion) {

        Map<String, Object> cuerpo = new LinkedHashMap<>();

        cuerpo.put("timestamp", OffsetDateTime.now().toString());
        cuerpo.put("status", estado.value());
        cuerpo.put("error", estado.getReasonPhrase());
        cuerpo.put("mensaje", mensaje);
        cuerpo.put("ruta", peticion.getRequestURI());

        return ResponseEntity.status(estado).body(cuerpo);
    }
}
