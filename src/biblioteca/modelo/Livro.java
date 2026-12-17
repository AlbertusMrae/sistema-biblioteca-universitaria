package biblioteca.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Título do acervo. Os exemplares físicos pertencem a este livro (composição).
 * A reserva é vinculada ao livro, não a um exemplar específico.
 */
public class Livro {

    private final String titulo;
    private final String autor;
    private final String isbn;
    private final List<Exemplar> exemplares = new ArrayList<>();

    public Livro(String titulo, String autor, String isbn) {
        this.titulo = Membro.exigirTexto(titulo, "título");
        this.autor = Membro.exigirTexto(autor, "autor");
        this.isbn = Membro.exigirTexto(isbn, "ISBN");
    }

    public void adicionarExemplar(Exemplar exemplar) {
        if (exemplar == null) {
            throw new IllegalArgumentException("Exemplar é obrigatório.");
        }
        for (Exemplar existente : exemplares) {
            if (existente.getCodigoPatrimonio().equalsIgnoreCase(exemplar.getCodigoPatrimonio())) {
                return;
            }
        }
        exemplares.add(exemplar);
    }

    public void removerExemplar(String codigoPatrimonio) {
        if (codigoPatrimonio == null || codigoPatrimonio.isBlank()) {
            throw new IllegalArgumentException("Código de patrimônio é obrigatório.");
        }
        String chave = codigoPatrimonio.trim();
        Iterator<Exemplar> it = exemplares.iterator();
        while (it.hasNext()) {
            Exemplar exemplar = it.next();
            if (exemplar.getCodigoPatrimonio().equalsIgnoreCase(chave)) {
                if (!exemplar.isDisponivel()) {
                    throw new IllegalStateException("Não é possível remover um exemplar atualmente emprestado.");
                }
                it.remove();
                return;
            }
        }
    }

    public int contarExemplaresEmprestaveis() {
        int total = 0;
        for (Exemplar exemplar : exemplares) {
            if (exemplar.podeSerEmprestado()) {
                total++;
            }
        }
        return total;
    }

    /**
     * True se existir ao menos um exemplar atualmente emprestado.
     * Condição necessária para permitir reserva.
     */
    public boolean possuiExemplarEmprestado() {
        for (Exemplar exemplar : exemplares) {
            if (!exemplar.isDisponivel()) {
                return true;
            }
        }
        return false;
    }

    public boolean todosExemplaresDisponiveis() {
        if (exemplares.isEmpty()) {
            return false;
        }
        for (Exemplar exemplar : exemplares) {
            if (!exemplar.isDisponivel()) {
                return false;
            }
        }
        return true;
    }

    public boolean correspondeConsulta(String termo) {
        if (termo == null || termo.isBlank()) {
            return true;
        }
        String filtro = termo.toLowerCase();
        return titulo.toLowerCase().contains(filtro)
                || autor.toLowerCase().contains(filtro)
                || isbn.toLowerCase().contains(filtro);
    }

    public String getTitulo() {
        return titulo;
    }

    public String getAutor() {
        return autor;
    }

    public String getIsbn() {
        return isbn;
    }

    public List<Exemplar> getExemplares() {
        return Collections.unmodifiableList(exemplares);
    }

    @Override
    public String toString() {
        return titulo + " — " + autor + " (ISBN " + isbn + ") | "
                + contarExemplaresEmprestaveis() + "/" + exemplares.size() + " emprestáveis";
    }
}
