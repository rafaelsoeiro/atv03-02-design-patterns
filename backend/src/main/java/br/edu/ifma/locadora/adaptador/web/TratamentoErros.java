package br.edu.ifma.locadora.adaptador.web;

import br.edu.ifma.locadora.aplicacao.RecursoNaoEncontrado;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class TratamentoErros {
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    RespostaErro entradaInvalida(IllegalArgumentException erro) {
        return new RespostaErro(erro.getMessage());
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    RespostaErro requisicaoInvalida() {
        return new RespostaErro("Confira o formato dos dados da requisição.");
    }

    @ExceptionHandler(RecursoNaoEncontrado.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    RespostaErro recursoNaoEncontrado(RecursoNaoEncontrado erro) {
        return new RespostaErro(erro.getMessage());
    }

    public record RespostaErro(String mensagem) {
    }
}
