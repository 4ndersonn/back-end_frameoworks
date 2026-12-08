package br.com.robotica.exception;

public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(Long id) {
        super("Equipamento de robótica não encontrado para o ID " + id);
    }
}
