package biblioteca.excecao;

public class MembroInvalidoException extends RegraNegocioException {

    public MembroInvalidoException(String matricula) {
        super("Membro sem cadastro válido: " + matricula);
    }
}
