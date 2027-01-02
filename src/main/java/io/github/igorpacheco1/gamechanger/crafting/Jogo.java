package io.github.igorpacheco1.gamechanger.crafting;

import java.util.List;

/**
 * Um jogo e seus itens. O emoji e a cor identificam o jogo nas respostas do bot.
 *
 * @param cor no formato #RRGGBB
 */
public record Jogo(String slug, String nome, String emoji, String cor, List<String> fontes, List<Item> itens) {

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
