package biblioteca.modelo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Circulação de um exemplar. Encerrar registra a data efetiva de devolução
 * e permite calcular os dias corridos de atraso.
 */
public class Emprestimo {

    private final Exemplar exemplar;
    private final Membro membro;
    private final LocalDate dataRetirada;
    private final LocalDate prazoDevolucao;
    private LocalDate dataEfetivaDevolucao;

    public Emprestimo(Exemplar exemplar, Membro membro, LocalDate dataRetirada, LocalDate prazoDevolucao) {
        if (exemplar == null || membro == null || dataRetirada == null || prazoDevolucao == null) {
            throw new IllegalArgumentException("Exemplar, membro e datas do empréstimo são obrigatórios.");
        }
        if (prazoDevolucao.isBefore(dataRetirada)) {
            throw new IllegalArgumentException("Prazo de devolução anterior à retirada.");
        }
        this.exemplar = exemplar;
        this.membro = membro;
        this.dataRetirada = dataRetirada;
        this.prazoDevolucao = prazoDevolucao;
    }

    public boolean estaAtivo() {
        return dataEfetivaDevolucao == null;
    }

    public void encerrar(LocalDate dataDevolucao) {
        if (!estaAtivo()) {
            throw new IllegalStateException("Empréstimo já foi encerrado.");
        }
        if (dataDevolucao == null) {
            throw new IllegalArgumentException("Data efetiva de devolução é obrigatória.");
        }
        if (dataDevolucao.isBefore(dataRetirada)) {
            throw new IllegalArgumentException("Devolução não pode ser anterior à retirada.");
        }
        this.dataEfetivaDevolucao = dataDevolucao;
    }

    public long calcularDiasAtraso(LocalDate dataReferencia) {
        if (dataReferencia == null || !dataReferencia.isAfter(prazoDevolucao)) {
            return 0L;
        }
        return ChronoUnit.DAYS.between(prazoDevolucao, dataReferencia);
    }

    public boolean estaEmAtraso(LocalDate dataReferencia) {
        return calcularDiasAtraso(dataReferencia) > 0;
    }

    public Exemplar getExemplar() {
        return exemplar;
    }

    public Membro getMembro() {
        return membro;
    }

    public LocalDate getDataRetirada() {
        return dataRetirada;
    }

    public LocalDate getPrazoDevolucao() {
        return prazoDevolucao;
    }

    public LocalDate getDataEfetivaDevolucao() {
        return dataEfetivaDevolucao;
    }

    @Override
    public String toString() {
        String situacao = estaAtivo() ? "ATIVO até " + prazoDevolucao : "devolvido em " + dataEfetivaDevolucao;
        return "Empréstimo de " + exemplar.getCodigoPatrimonio()
                + " para " + membro.getMatricula()
                + " em " + dataRetirada + " (" + situacao + ")";
    }
}
