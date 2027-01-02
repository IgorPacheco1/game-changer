package io.github.igorpacheco1.gamechanger.crafting;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** Abre a receita de um item até sobrar só matéria-prima. */
public final class CalculadoraDeCraft {

    private CalculadoraDeCraft() {}

    /**
     * Soma a matéria-prima necessária para fabricar o item. Se ele tiver mais de uma receita, usa a primeira.
     * Um item sem receita devolve ele mesmo.
     */
    public static Map<Item, Long> materiaPrima(Jogo jogo, String slug, int quantidade) {
        if (quantidade < 1) {
            throw new IllegalArgumentException("A quantidade deve ser pelo menos 1");
        }

        Deque<Item> ordem = new ArrayDeque<>();
        ordenar(jogo, jogo.item(slug), new HashSet<>(), new HashSet<>(), ordem);

        // Cada item só é aberto depois de todos que o usam. Assim o total dele já está
        // completo na hora de arredondar as receitas que rendem mais de um.
        Map<String, Long> necessario = new LinkedHashMap<>();
        necessario.put(slug, (long) quantidade);
        Map<Item, Long> materiaPrima = new LinkedHashMap<>();
        for (Item item : ordem) {
            long total = necessario.get(item.slug());
            if (item.receitas().isEmpty()) {
                materiaPrima.put(item, total);
                continue;
            }
            Receita receita = item.receitas().getFirst();
            long fabricacoes = Math.ceilDiv(total, receita.rende());
            receita.ingredientes().forEach((ingrediente, porFabricacao) ->
                    necessario.merge(ingrediente, Math.multiplyExact(fabricacoes, porFabricacao), Math::addExact));
        }
        return Collections.unmodifiableMap(materiaPrima);
    }

    /** Coloca cada item na frente dos ingredientes dele. */
    private static void ordenar(Jogo jogo, Item item, Set<String> abertos, Set<String> prontos, Deque<Item> ordem) {
        if (prontos.contains(item.slug())) {
            return;
        }
        if (!abertos.add(item.slug())) {
            throw new IllegalStateException("Receita circular em " + jogo.nome() + ": " + item.slug());
        }
        if (!item.receitas().isEmpty()) {
            for (String ingrediente : item.receitas().getFirst().ingredientes().keySet()) {
                ordenar(jogo, jogo.item(ingrediente), abertos, prontos, ordem);
            }
        }
        prontos.add(item.slug());
        ordem.addFirst(item);
    }
}
