package itens;

import personagens.Heroi;

/**
 * Classe base para todos os itens do jogo (poções e equipamentos).
 */
public abstract class Item {
    private int valor;
    protected String nome;
    private String descricao;

    public Item(int valor, String nome, String descricao) {
        this.valor = Math.max(0, valor);
        this.nome = nome;
        this.descricao = descricao;
    }

    public String pegarNome() {
        return nome;
    }

    public int pegarValor() {
        return valor;
    }

    public String pegarDescricao() {
        return descricao;
    }

    /**
     * Aplica o efeito do item ao herói.
     * @return true se o item foi utilizado/consumido com sucesso.
     */
    public abstract boolean usar(Heroi heroi);

    @Override
    public String toString() {
        return nome + " (" + valor + " ouro) - " + descricao;
    }
}
