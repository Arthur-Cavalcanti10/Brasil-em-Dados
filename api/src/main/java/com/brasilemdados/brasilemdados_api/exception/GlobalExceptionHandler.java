package com.brasilemdados.brasilemdados_api.exception;

import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.brasilemdados.brasilemdados_api.dto.ErroDTO;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Padroniza os erros da API em JSON. Erros inesperados nao sao tratados aqui de proposito:
 * seguem para o tratamento padrao do Spring (500 sem detalhes internos).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroDTO> naoEncontrado(RecursoNaoEncontradoException ex, HttpServletRequest req) {
        return montar(HttpStatus.NOT_FOUND, ex.getMessage(), req);
    }

    @ExceptionHandler(ParametroInvalidoException.class)
    public ResponseEntity<ErroDTO> parametroInvalido(ParametroInvalidoException ex, HttpServletRequest req) {
        return montar(HttpStatus.BAD_REQUEST, ex.getMessage(), req);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroDTO> tipoIncorreto(MethodArgumentTypeMismatchException ex, HttpServletRequest req) {
        String mensagem = "Valor invalido para o parametro '" + ex.getName() + "'.";
        return montar(HttpStatus.BAD_REQUEST, mensagem, req);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErroDTO> parametroAusente(MissingServletRequestParameterException ex, HttpServletRequest req) {
        String mensagem = "Parametro obrigatorio ausente: '" + ex.getParameterName() + "'.";
        return montar(HttpStatus.BAD_REQUEST, mensagem, req);
    }

    private ResponseEntity<ErroDTO> montar(HttpStatus status, String mensagem, HttpServletRequest req) {
        ErroDTO corpo = new ErroDTO(Instant.now(), status.value(), status.getReasonPhrase(),
                mensagem, req.getRequestURI());
        return ResponseEntity.status(status).body(corpo);
    }
}
