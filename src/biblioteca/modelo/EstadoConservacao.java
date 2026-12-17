package biblioteca.modelo;

/**
 * Condição física do exemplar. Apenas exemplares em estado BOM podem ser emprestados.
 */
public enum EstadoConservacao {
    BOM,
    DANIFICADO,
    INDISPONIVEL
}
