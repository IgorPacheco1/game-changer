package io.github.igorpacheco1.gamechanger.crafting;

import io.github.igorpacheco1.gamechanger.crafting.Craft.Etapa;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Abre a receita de um item até a matéria-prima e monta as etapas para fabricar. */
public final class CalculadoraDeCraft {

    private CalculadoraDeCraft() {}

    /** Se um item tiver mais de uma receita, usa a primeira. */
    public static Craft calcular(Jogo jogo, String slug, int quantidade) {
        return calcular(jogo, slug, quantidade, Map.of());
    }

    /**
     * Desconta o que a pessoa já tem, inclusive itens do meio do caminho. Quem já tem a barra
     * não precisa do minério dela.
     *
     * @param tenho slug e quantidade de cada item
     */
    public static Craft calcular(Jogo jogo, String slug, int quantidade, Map<String, Long> tenho) {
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
            long total = Math.max(0, necessario.getOrDefault(item.slug(), 0L) - tenho.getOrDefault(item.slug(), 0L));
            necessario.put(item.slug(), total);
            if (total == 0) {
                continue;
            }
            if (item.receitas().isEmpty()) {
                materiaPrima.put(item, total);
                continue;
            }
            Receita receita = item.receitas().getFirst();
            long fabricacoes = receita.fabricacoesPara(total);
            receita.ingredientes().forEach((ingrediente, porFabricacao) ->
                    necessario.merge(ingrediente, Math.multiplyExact(fabricacoes, porFabricacao), Math::addExact));
        }
        return new Craft(Collections.unmodifiableMap(materiaPrima), etapas(ordem, necessario));
    }

    private static List<Etapa> etapas(Deque<Item> ordem, Map<String, Long> necessario) {
        Map<String, Integer> niveis = new HashMap<>();
        List<Etapa> etapas = new ArrayList<>();
        // Do fim para o começo, os ingredientes vêm antes de quem os usa.
        for (Item item : ordem.reversed()) {
            if (item.receitas().isEmpty()) {
                niveis.put(item.slug(), 0);
                continue;
            }
            Receita receita = item.receitas().getFirst();
            int nivel = 1 + receita.ingredientes().keySet().stream().mapToInt(niveis::get).max().orElse(0);
            niveis.put(item.slug(), nivel);
            if (necessario.get(item.slug()) > 0) {
                etapas.add(new Etapa(item, receita, receita.fabricacoesPara(necessario.get(item.slug())), nivel));
            }
        }
        etapas.sort(Comparator.comparingInt(Etapa::nivel));
        return List.copyOf(etapas);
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
            // De trás para frente, para o resultado sair na ordem em que a receita lista os ingredientes.
            var ingredientes = item.receitas().getFirst().ingredientes().keySet();
            for (String ingrediente : List.copyOf(ingredientes).reversed()) {
                ordenar(jogo, jogo.item(ingrediente), abertos, prontos, ordem);
            }
        }
        prontos.add(item.slug());
        ordem.addFirst(item);
    }
}
