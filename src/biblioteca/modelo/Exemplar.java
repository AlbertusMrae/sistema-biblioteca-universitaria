package biblioteca.modelo;

/**
 * Exemplar físico de um {@link Livro}.
 * Só pode ser emprestado quando disponível e em estado de conservação BOM.
 */
public class Exemplar {

    private final String codigoPatrimonio;
    private EstadoConservacao estadoConservacao;
    private boolean disponivel;
    private final Livro livro;

    public Exemplar(String codigoPatrimonio, EstadoConservacao estadoConservacao, Livro livro) {
        this.codigoPatrimonio = Membro.exigirTexto(codigoPatrimonio, "código de patrimônio");
        if (estadoConservacao == null) {
            throw new IllegalArgumentException("Estado de conservação é obrigatório.");
        }
        if (livro == null) {
            throw new IllegalArgumentException("Exemplar deve pertencer a um livro.");
        }
        this.estadoConservacao = estadoConservacao;
        this.disponivel = true;
        this.livro = livro;
    }

    public boolean podeSerEmprestado() {
        return disponivel && estadoConservacao == EstadoConservacao.BOM;
    }

    public void marcarIndisponivel() {
        if (!podeSerEmprestado()) {
            throw new IllegalStateException("Exemplar " + codigoPatrimonio + " não pode ser emprestado.");
        }
        this.disponivel = false;
    }

    public void marcarDisponivel() {
        this.disponivel = true;
    }

    public void regularizarCondicao(EstadoConservacao novoEstado) {
        if (novoEstado == null) {
            throw new IllegalArgumentException("Novo estado de conservação é obrigatório.");
        }
        this.estadoConservacao = novoEstado;
    }

    public boolean isDisponivel() {
        return disponivel;
    }

    public EstadoConservacao getEstadoConservacao() {
        return estadoConservacao;
    }

    public String getCodigoPatrimonio() {
        return codigoPatrimonio;
    }

    public Livro getLivro() {
        return livro;
    }

    @Override
    public String toString() {
        return codigoPatrimonio + " [" + estadoConservacao + "] "
                + (disponivel ? "disponível" : "emprestado");
    }
}
