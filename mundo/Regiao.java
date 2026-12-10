package mundo;

import personagens.Inimigo;

import java.util.ArrayList;
import java.util.List;

/**
 * Representa uma região do mapa com seu conjunto próprio de monstros e uma cidade ocupada.
 */
public class Regiao {
    private String nome;
    private String descricao;
    private int nivelRecomendado;
    private List<Inimigo> inimigosComuns;
    private Cidade cidade;

    public Regiao(String nome, String descricao, int nivelRecomendado, Cidade cidade) {
        this.nome = nome;
        this.descricao = descricao;
        this.nivelRecomendado = nivelRecomendado;
        this.inimigosComuns = new ArrayList<>();
        this.cidade = cidade;
    }

    public void adicionarInimigo(Inimigo inimigo) {
        inimigosComuns.add(inimigo);
    }

    public String pegarNome() {
        return nome;
    }

    public String pegarDescricao() {
        return descricao;
    }

    public int pegarNivelRecomendado() {
        return nivelRecomendado;
    }

    public List<Inimigo> pegarInimigosComuns() {
        return inimigosComuns;
    }

    public Cidade pegarCidade() {
        return cidade;
    }
}
