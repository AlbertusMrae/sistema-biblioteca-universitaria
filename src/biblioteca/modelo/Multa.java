package biblioteca.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Cobrança gerada na devolução em atraso, vinculada ao membro e ao empréstimo.
 */
public class Multa {

    private final Membro membro;
    private final Emprestimo emprestimo;
    private final BigDecimal valor;
    private SituacaoPagamento situacaoPagamento;

    public Multa(Membro membro, Emprestimo emprestimo, BigDecimal valor) {
        if (membro == null || emprestimo == null || valor == null) {
            throw new IllegalArgumentException("Membro, empréstimo e valor da multa são obrigatórios.");
        }
        if (valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Valor da multa deve ser positivo.");
        }
        this.membro = membro;
        this.emprestimo = emprestimo;
        this.valor = valor.setScale(2, RoundingMode.HALF_UP);
        this.situacaoPagamento = SituacaoPagamento.PENDENTE;
    }

    public void registrarPagamento() {
        this.situacaoPagamento = SituacaoPagamento.PAGA;
    }

    public boolean estaPendente() {
        return situacaoPagamento == SituacaoPagamento.PENDENTE;
    }

    public Membro getMembro() {
        return membro;
    }

    public Emprestimo getEmprestimo() {
        return emprestimo;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public SituacaoPagamento getSituacaoPagamento() {
        return situacaoPagamento;
    }

    @Override
    public String toString() {
        return String.format("Multa R$ %.2f (%s) — %s / %s",
                valor, situacaoPagamento, membro.getMatricula(),
                emprestimo.getExemplar().getCodigoPatrimonio());
    }
}
