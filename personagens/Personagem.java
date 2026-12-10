package personagens;

/**
 * Classe base abstrata para qualquer entidade combatente do jogo (heróis e inimigos).
 */
public abstract class Personagem {
    protected String nome;
    protected int vida;
    protected int dano;
    protected int velocidade;

    public Personagem(String nome, int vida, int dano, int velocidade) {
        this.nome = nome;
        this.vida = vida;
        this.dano = dano;
        this.velocidade = velocidade;
    }

    public void receberDano(int danoRecebido) {
        vida -= Math.max(0, danoRecebido);
        if (vida < 0) {
            vida = 0;
        }
    }

    public void atacar(Personagem alvo) {
        alvo.receberDano(dano);
        System.out.println(nome + " deu " + dano + " de dano em " + alvo.nome + "!");
    }

    public boolean estaVivo() {
        return vida > 0;
    }

    public String pegarNome() {
        return nome;
    }

    public int pegarDano() {
        return dano;
    }

    public int pegarVida() {
        return vida;
    }

    public int pegarVelocidade() {
        return velocidade;
    }

    public void status() {
        System.out.println(nome + " | HP: " + vida + " | DMG: " + dano + " | SPD: " + velocidade);
    }
}
