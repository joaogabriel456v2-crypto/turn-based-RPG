package personagens;

/**
 * Subclasse de Inimigo que representa chefões de cidades e o chefe final da Torre de Cristal.
 */
public class Chefe extends Inimigo {
    private String titulo;
    private String falaIntro;
    private String nomeGolpeEspecial;
    private int contadorTurnos;

    public Chefe(String nome, String titulo, String falaIntro, String nomeGolpeEspecial,
                 int vida, int dano, int velocidade, int xpConcebido, int ouroRecompensa) {
        super(nome, vida, dano, velocidade, xpConcebido, ouroRecompensa);
        this.titulo = titulo;
        this.falaIntro = falaIntro;
        this.nomeGolpeEspecial = nomeGolpeEspecial;
        this.contadorTurnos = 0;
    }

    public String pegarTitulo() {
        return titulo;
    }

    public String pegarFalaIntro() {
        return falaIntro;
    }

    public void anunciarChegada() {
        System.out.println("\n=========================================");
        System.out.println("  CHEFE: " + nome + ", " + titulo);
        System.out.println("  \"" + falaIntro + "\"");
        System.out.println("=========================================");
    }

    @Override
    public void atacar(Personagem alvo) {
        contadorTurnos++;
        if (contadorTurnos % 3 == 0) {
            int danoEspecial = (int) (dano * 1.5);
            alvo.receberDano(danoEspecial);
            System.out.println(nome + " desencadeou " + nomeGolpeEspecial + " em "
                    + alvo.pegarNome() + " causando " + danoEspecial + " de dano!");
        } else {
            super.atacar(alvo);
        }
    }

    @Override
    public void status() {
        System.out.println("[CHEFE] " + nome + " (" + titulo + ") | HP: " + vida + " | DMG: " + dano + " | SPD: " + velocidade);
    }
}
