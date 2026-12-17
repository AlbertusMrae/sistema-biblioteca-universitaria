package biblioteca.excecao;

public class EmprestimoNaoEncontradoException extends RegraNegocioException {

    public EmprestimoNaoEncontradoException(String patrimonio) {
        super("Não há empréstimo ativo para o exemplar " + patrimonio + ".");
    }
}
