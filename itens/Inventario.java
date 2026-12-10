package itens;

import excecoes.InventarioVazioException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Gerencia a coleção de itens carregados pelo herói.
 */
public class Inventario {
    private List<Item> itens;

    public Inventario() {
        this.itens = new ArrayList<>();
    }

    public void adicionarItem(Item item) {
        adicionarItem(item, false);
    }

    /** Sobrecarga para adicionar itens iniciais sem poluir o console. */
    public void adicionarItem(Item item, boolean silencioso) {
        itens.add(item);
        if (!silencioso) {
            System.out.println(item.pegarNome() + " foi adicionado ao inventário!");
        }
    }

    public void removerItem(Item item) {
        itens.remove(item);
    }

    public void listarItens() throws InventarioVazioException {
        if (itens.isEmpty()) {
            throw new InventarioVazioException();
        }
        System.out.println("====== Inventário ======");
        for (int i = 0; i < itens.size(); i++) {
            System.out.println((i + 1) + ". " + itens.get(i));
        }
    }

    public Item pegarItem(int indice) {
        if (indice < 0 || indice >= itens.size()) {
            throw new IndexOutOfBoundsException("Índice de item inválido: " + (indice + 1));
        }
        return itens.get(indice);
    }

    public int pegarQuantidade() {
        return itens.size();
    }

    public List<Item> pegarTodosItens() {
        return Collections.unmodifiableList(itens);
    }
}
