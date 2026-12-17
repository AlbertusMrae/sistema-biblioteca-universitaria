package biblioteca.excecao;

public class OperacaoNaoAutorizadaException extends RegraNegocioException {

    public OperacaoNaoAutorizadaException() {
        super("Somente o bibliotecário/administrador pode executar esta operação.");
    }
}
