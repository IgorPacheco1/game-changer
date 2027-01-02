package io.github.igorpacheco1.gamechanger.crafting;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Tudo que é preciso para fabricar um item.
 *
 * @param materiaPrima o que coletar
 * @param etapas o que fabricar, na ordem de fazer; vazio se o item for matéria-prima
 */
public record Craft(Map<Item, Long> materiaPrima, List<Etapa> etapas) {

    /** Todos os itens que entram na conta, da matéria-prima ao item pronto. */
    public List<Item> itens() {
        return Stream.concat(materiaPrima.keySet().stream(), etapas.stream().map(Etapa::item)).toList();
    }

    /**
     * @param fabricacoes quantas vezes usar a receita
     * @param nivel 1 para o que só usa matéria-prima, 2 para o que usa itens do nível 1, e assim por diante
     */
    public record Etapa(Item item, Receita receita, long fabricacoes, int nivel) {

        public long produz() {
            return fabricacoes * receita.rende();
        }
    }
}
