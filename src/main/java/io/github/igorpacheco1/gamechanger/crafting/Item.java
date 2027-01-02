package io.github.igorpacheco1.gamechanger.crafting;

import java.util.List;

/**
 * Um item do jogo. Sem receitas, ele é matéria-prima.
 *
 * @param ondeAchar onde encontrar o item, ou null se não for conhecido
 */
public record Item(String slug, String nome, String nomePt, String ondeAchar, List<Receita> receitas) {

    public Item {
        receitas = receitas == null ? List.of() : List.copyOf(receitas);
    }
}
