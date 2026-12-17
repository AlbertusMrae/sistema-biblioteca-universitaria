package biblioteca.modelo;

/**
 * Ator administrativo: único autorizado a cadastrar/alterar acervo e membros,
 * processar empréstimos/devoluções, regularizar exemplares e gerenciar multas.
 */
public class Bibliotecario {

    private final String nome;
    private final String matricula;
    private final String registroFuncional;
    private boolean ativo;

    public Bibliotecario(String nome, String matricula, String registroFuncional) {
        this.nome = Membro.exigirTexto(nome, "nome");
        this.matricula = Membro.exigirTexto(matricula, "matrícula");
        this.registroFuncional = Membro.exigirTexto(registroFuncional, "registro funcional");
        this.ativo = true;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public boolean podeAdministrar() {
        return ativo;
    }

    public String getNome() {
        return nome;
    }

    public String getMatricula() {
        return matricula;
    }

    public String getRegistroFuncional() {
        return registroFuncional;
    }

    @Override
    public String toString() {
        return "Bibliotecário " + nome + " (matrícula " + matricula + ", RF " + registroFuncional + ")";
    }
}
