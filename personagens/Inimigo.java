package personagens;

/**
 * Representa os monstros comuns encontrados durante a jornada.
 */
public class Inimigo extends Personagem {
    private int xpConcebido;
    private int ouroRecompensa;

    /** Sobrecarga de construtor: calcula ouro automaticamente com base no XP. */
    public Inimigo(String nome, int vida, int dano, int velocidade, int xpConcebido) {
        this(nome, vida, dano, velocidade, xpConcebido, xpConcebido * 2);
    }

    public Inimigo(String nome, int vida, int dano, int velocidade, int xpConcebido, int ouroRecompensa) {
        super(nome, vida, dano, velocidade);
        this.xpConcebido = xpConcebido;
        this.ouroRecompensa = ouroRecompensa;
    }

    public int pegarXpConcebido() {
        return xpConcebido;
    }

    public int pegarOuroRecompensa() {
        return ouroRecompensa;
    }

    /** Cria uma nova instância com os atributos originais para batalhas geradas dinamicamente. */
    public Inimigo clonar() {
        return new Inimigo(nome, vida, dano, velocidade, xpConcebido, ouroRecompensa);
    }

    @Override
    public String toString() {
        return nome + " (HP: " + vida + " | DMG: " + dano + " | SPD: " + velocidade + ")";
    }
}
