package biblioteca.modelo;

import java.time.LocalDate;

/**
 * Reserva vinculada a um título (Livro), não a um exemplar específico.
 */
public class Reserva {

    private final Livro livro;
    private final Membro membro;
    private final LocalDate dataReserva;
    private boolean ativa;

    public Reserva(Livro livro, Membro membro, LocalDate dataReserva) {
        if (livro == null || membro == null || dataReserva == null) {
            throw new IllegalArgumentException("Livro, membro e data da reserva são obrigatórios.");
        }
        this.livro = livro;
        this.membro = membro;
        this.dataReserva = dataReserva;
        this.ativa = true;
    }

    public void cancelar() {
        this.ativa = false;
    }

    public boolean estaAtiva() {
        return ativa;
    }

    public Livro getLivro() {
        return livro;
    }

    public Membro getMembro() {
        return membro;
    }

    public LocalDate getDataReserva() {
        return dataReserva;
    }

    @Override
    public String toString() {
        return "Reserva " + (ativa ? "ATIVA" : "INATIVA") + " de " + livro.getIsbn()
                + " para " + membro.getMatricula() + " em " + dataReserva;
    }
}
