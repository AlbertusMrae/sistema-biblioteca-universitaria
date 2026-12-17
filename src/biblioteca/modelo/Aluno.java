package biblioteca.modelo;

public class Aluno extends Membro {

    private final String curso;

    public Aluno(String nome, String matricula, String curso) {
        super(nome, matricula);
        this.curso = exigirTexto(curso, "curso");
    }

    public String getCurso() {
        return curso;
    }

    @Override
    public TipoMembro getTipo() {
        return TipoMembro.ALUNO;
    }

    @Override
    public String obterDescricaoPerfil() {
        return "Aluno (" + matricula + "): " + nome + " — Curso: " + curso;
    }
}
