package biblioteca.excecao;

public class RecursoNaoEncontradoException extends RegraNegocioException {

    public RecursoNaoEncontradoException(String recurso, String chave) {
        super(recurso + " não encontrado: " + chave);
    }
}
