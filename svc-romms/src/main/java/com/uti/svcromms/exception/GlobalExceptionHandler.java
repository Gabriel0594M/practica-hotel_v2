package com.uti.svcromms.exception;


import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {


    //Manejo de 404 - ResourceNotFoundException
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handlerResourceFoundException(
            ResourceNotFoundException ex,
            HttpServletRequest request){


        log.warn("Recurso no encontrado: {} - Path: {}", ex.getMessage(), request.getRequestURI());

        ErrorResponse errorResponse = new ErrorResponse.ErrorResponseBuilder()
              .timestamp(LocalDateTime.now())
              .status(HttpStatus.NOT_FOUND.value())
              .error(HttpStatus.NOT_FOUND.getReasonPhrase())
              .message(ex.getMessage())
              .path(request.getRequestURI())
              .build();

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

//Manejo de 409 - DuplicateResourceException ISBN
     @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErrorResponse> handlerDuplicateResourceException(
            DuplicateResourceException ex,
            HttpServletRequest request){


        log.warn("El Recurso duplicado: {} - Path: {}", ex.getMessage(), request.getRequestURI());

        ErrorResponse errorResponse = new ErrorResponse.ErrorResponseBuilder()
              .timestamp(LocalDateTime.now())
              .status(HttpStatus.CONFLICT.value())
              .error(HttpStatus.CONFLICT.getReasonPhrase())
              .message(ex.getMessage())
              .path(request.getRequestURI())
              .build();

        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

    //Manejo 402 de violaciones de reglas de negocio|

  @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ErrorResponse> handlerBusinessRuleException(
            BusinessRuleException  ex,
            HttpServletRequest request){


        log.warn("Violación de la regla de negocio: {} - Path: {}", ex.getMessage(), request.getRequestURI());

        ErrorResponse errorResponse = new ErrorResponse.ErrorResponseBuilder()
              .timestamp(LocalDateTime.now())
              .status(HttpStatus.UNPROCESSABLE_CONTENT.value())
              .error(HttpStatus.UNPROCESSABLE_CONTENT.getReasonPhrase())
              .message(ex.getMessage())
              .path(request.getRequestURI())
              .build();

        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(errorResponse);
    }


 //Manejo de errores de validaciones (@NotBank, @Size, @Min, etc.) y otros errores de validación
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        log.warn("Error de validación en : {} - Path: {}", ex.getMessage(), request.getRequestURI());

       Map<String, String> validationErrors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> {
          String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            validationErrors.put(fieldName, errorMessage);
          
        });


        ErrorResponse errorResponse = new ErrorResponse.ErrorResponseBuilder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .message("Error de validación: " + validationErrors)
                .path(request.getRequestURI())
                //.validationErrors(validationErrors)
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    // Manejo de cuerpo JSON vacío o mal formado
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException ex,
            HttpServletRequest request) {

        log.warn("Cuerpo de la solicitud inválido: {} - Path: {}", ex.getMessage(), request.getRequestURI());

        ErrorResponse errorResponse = new ErrorResponse.ErrorResponseBuilder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .message("El cuerpo JSON es obligatorio y debe tener formato válido")
                .path(request.getRequestURI())
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }


      //Manejo de cualquier excepción no controlada

  @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception  ex,
            HttpServletRequest request){


        log.warn("Error inesperado : {} - Path: {} - Error: {}", request.getRequestURI(), ex.getMessage(), ex);

        ErrorResponse errorResponse = new ErrorResponse.ErrorResponseBuilder()
              .timestamp(LocalDateTime.now())
              .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
              .error(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase())
              .message("Error inesperado. Por favor intente mas tarde.")
              .path(request.getRequestURI())
              .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }




}
