package excecoes;

/**
 * Exceção lançada quando o jogador tenta acessar ou usar itens em um inventário vazio.
 */
public class InventarioVazioException extends Exception {
    public InventarioVazioException() {
        super("Seu inventário está vazio!");
    }
}
