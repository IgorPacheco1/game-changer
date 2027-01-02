package io.github.igorpacheco1.gamechanger.crafting;

import java.util.List;

public record Jogo(String slug, String nome, List<String> fontes, List<Item> itens) {

    public Jogo {
        fontes = fontes == null ? List.of() : List.copyOf(fontes);
        itens = List.copyOf(itens);
    }

    public Item item(String slugDoItem) {
        return itens.stream()
                .filter(item -> item.slug().equals(slugDoItem))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Item não encontrado em " + nome + ": " + slugDoItem));
    }
}
