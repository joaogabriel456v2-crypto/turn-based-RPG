package personagens;

import java.util.Random;

/**
 * Classe Algoz: altíssima velocidade e rajadas de golpes múltiplos.
 */
public class Algoz extends Heroi {
    private static final Random RANDOM = new Random();
    private int recargaEspecial;

    public Algoz(String nome) {
        super(nome, 85, 18, 20);
        this.recargaEspecial = 0;
    }

    @Override
    public boolean podeUsarEspecial() {
        return recargaEspecial == 0;
    }

    @Override
    public String motivoEspecialIndisponivel() {
        return "Golpes Múltiplos em recarga! Aguarde " + recargaEspecial + " turno(s).";
    }

    public void golpesMultiplos(Personagem alvo) {
        int golpes = RANDOM.nextInt(2, 4); // 2 ou 3 golpes
        int danoPorGolpe = Math.max(1, (int) (dano * 0.70));
        int danoTotal = danoPorGolpe * golpes;
        alvo.receberDano(danoTotal);
        recargaEspecial = 2;
        System.out.println(nome + " golpeou " + alvo.pegarNome() + " " + golpes
                + "x rapidamente, causando " + danoTotal + " de dano total!");
    }

    @Override
    public void ataqueEspecial(Personagem alvo) {
        golpesMultiplos(alvo);
    }

    @Override
    public void avancarTurno() {
        if (recargaEspecial > 0) {
            recargaEspecial--;
        }
    }

    @Override
    public void encerrarCombate() {
        recargaEspecial = 0;
    }

    @Override
    public String pegarNomeClasse() {
        return "Algoz";
    }

    @Override
    public String pegarNomeEspecial() {
        return recargaEspecial == 0
                ? "Golpes Múltiplos (Pronto)"
                : "Golpes Múltiplos (Recarga: " + recargaEspecial + ")";
    }
}
