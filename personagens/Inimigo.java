package personagens;

/**
 * Representa os monstros comuns encontrados durante a jornada.
 */
public class Inimigo extends Personagem {
    private int vidaMaxima;
    private int xpConcebido;
    private int ouroRecompensa;

    /** Sobrecarga de construtor: calcula ouro automaticamente com base no XP. */
    public Inimigo(String nome, int vida, int dano, int velocidade, int xpConcebido) {
        this(nome, vida, dano, velocidade, xpConcebido, Math.max(4, xpConcebido));
    }

    public Inimigo(String nome, int vida, int dano, int velocidade, int xpConcebido, int ouroRecompensa) {
        super(nome, vida, dano, velocidade);
        this.vidaMaxima = vida;
        this.xpConcebido = xpConcebido;
        this.ouroRecompensa = ouroRecompensa;
    }

    public int pegarVidaMaxima() {
        return vidaMaxima;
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
