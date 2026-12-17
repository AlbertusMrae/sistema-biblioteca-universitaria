package biblioteca.modelo;

public class Funcionario extends Membro {

    private final String setor;

    public Funcionario(String nome, String matricula, String setor) {
        super(nome, matricula);
        this.setor = exigirTexto(setor, "setor");
    }

    public String getSetor() {
        return setor;
    }

    @Override
    public TipoMembro getTipo() {
        return TipoMembro.FUNCIONARIO;
    }

    @Override
    public String obterDescricaoPerfil() {
        return "Funcionário (" + matricula + "): " + nome + " — Setor: " + setor;
    }
}
