package biblioteca.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Membro da comunidade acadêmica (classe abstrata).
 * Subclasses concretas: Aluno, Professor e Funcionario.
 */
public abstract class Membro {

    protected final String nome;
    protected final String matricula;
    protected boolean cadastroValido;
    private final List<Multa> multasNotificadas = new ArrayList<>();

    protected Membro(String nome, String matricula) {
        this.nome = exigirTexto(nome, "nome");
        this.matricula = exigirTexto(matricula, "matrícula");
        this.cadastroValido = true;
    }

    public abstract TipoMembro getTipo();

    public abstract String obterDescricaoPerfil();

    public boolean isCadastroValido() {
        return cadastroValido;
    }

    public void validarCadastro() {
        this.cadastroValido = nome != null && !nome.isBlank()
                && matricula != null && !matricula.isBlank();
    }

    public void setCadastroValido(boolean cadastroValido) {
        this.cadastroValido = cadastroValido;
    }

    public void notificarMultaPendente(Multa multa) {
        if (multa == null) {
            throw new IllegalArgumentException("Multa é obrigatória.");
        }
        multasNotificadas.add(multa);
    }

    public List<Multa> getMultasNotificadas() {
        return Collections.unmodifiableList(multasNotificadas);
    }

    public String getNome() {
        return nome;
    }

    public String getMatricula() {
        return matricula;
    }

    protected static String exigirTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("O campo " + campo + " é obrigatório.");
        }
        return valor.trim();
    }

    @Override
    public String toString() {
        return getTipo() + " " + matricula + " - " + nome
                + (cadastroValido ? "" : " [CADASTRO INVÁLIDO]");
    }
}
