package biblioteca.excecao;

/**
 * Superclasse das violações de regra de negócio da biblioteca.
 */
public class RegraNegocioException extends Exception {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
