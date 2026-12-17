package biblioteca.modelo;

public class Professor extends Membro {

    private final String departamento;

    public Professor(String nome, String matricula, String departamento) {
        super(nome, matricula);
        this.departamento = exigirTexto(departamento, "departamento");
    }

    public String getDepartamento() {
        return departamento;
    }

    @Override
    public TipoMembro getTipo() {
        return TipoMembro.PROFESSOR;
    }

    @Override
    public String obterDescricaoPerfil() {
        return "Professor (" + matricula + "): " + nome + " — Departamento: " + departamento;
    }
}
