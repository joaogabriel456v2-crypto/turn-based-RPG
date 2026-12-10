package personagens;

/**
 * Classe Arqueiro: alta velocidade e disparo carregado após mirar.
 */
public class Arqueiro extends Heroi {
    private boolean mirando;

    public Arqueiro(String nome) {
        super(nome, 72, 13, 14);
        this.mirando = false;
    }

    public void mirar() {
        mirando = true;
        System.out.println(nome + " está mirando com precisão... O próximo ataque causará 2,2x de dano!");
    }

    @Override
    public void atacar(Personagem alvo) {
        if (mirando) {
            int danoCarregado = (int) (dano * 2.2);
            alvo.receberDano(danoCarregado);
            mirando = false;
            System.out.println(nome + " disparou uma FLECHA CERTEIRA em " + alvo.pegarNome()
                    + " causando " + danoCarregado + " de dano!");
        } else {
            alvo.receberDano(dano);
            System.out.println(nome + " deu " + dano + " de dano em " + alvo.pegarNome() + "!");
        }
    }

    @Override
    public boolean podeUsarEspecial() {
        return !mirando;
    }

    @Override
    public String motivoEspecialIndisponivel() {
        return "Você já está mirando! Use (1) Atacar para disparar o tiro carregado.";
    }

    @Override
    public void ataqueEspecial(Personagem alvo) {
        mirar();
    }

    @Override
    public void encerrarCombate() {
        mirando = false;
    }

    @Override
    public String pegarNomeClasse() {
        return "Arqueiro";
    }

    @Override
    public String pegarNomeEspecial() {
        return mirando ? "Mirar (Já carregado!)" : "Mirar (Próximo ataque 2.2x)";
    }
}
