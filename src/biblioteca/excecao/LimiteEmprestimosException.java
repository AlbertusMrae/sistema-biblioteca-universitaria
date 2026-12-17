package biblioteca.excecao;

public class LimiteEmprestimosException extends RegraNegocioException {

    public LimiteEmprestimosException(String matricula, int limite) {
        super("Membro " + matricula + " já possui " + limite + " empréstimos ativos.");
    }
}
