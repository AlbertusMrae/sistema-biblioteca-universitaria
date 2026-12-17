package biblioteca.excecao;

public class ExemplarIndisponivelException extends RegraNegocioException {

    public ExemplarIndisponivelException(String patrimonio) {
        super("Exemplar " + patrimonio + " não está disponível para empréstimo.");
    }
}
