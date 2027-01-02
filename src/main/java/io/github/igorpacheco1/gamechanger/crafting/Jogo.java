package io.github.igorpacheco1.gamechanger.crafting;

import java.util.List;

/**
 * Um jogo e seus itens. O emoji e a cor identificam o jogo nas respostas do bot.
 *
 * @param exemplo slug do item que a ajuda usa de exemplo; precisa ter receita
 * @param cor no formato #RRGGBB
 */
public record Jogo(String slug, String nome, String emoji, String cor, String exemplo, List<String> fontes, List<Item> itens) {

    public Jogo {
        fontes = fontes == null ? List.of() : List.copyOf(fontes);
        itens = List.copyOf(itens);
    }

    /** Itens que usam este como ingrediente direto. */
    public List<Item> usosDe(Item ingrediente) {
        return itens.stream()
                .filter(item -> !item.receitas().isEmpty()
                        && item.receitas().getFirst().ingredientes().containsKey(ingrediente.slug()))
                .toList();
    }

    public Item item(String slugDoItem) {
        return itens.stream()
                .filter(item -> item.slug().equals(slugDoItem))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Item não encontrado em " + nome + ": " + slugDoItem));
    }
}
