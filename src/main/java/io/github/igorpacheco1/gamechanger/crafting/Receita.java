package io.github.igorpacheco1.gamechanger.crafting;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Uma forma de fabricar um item.
 *
 * @param bancada slug da bancada, ou null se for feito na mão
 * @param rende quantos itens saem de cada fabricação (1 se não for informado)
 * @param tempoSeg tempo de fabricação, ou null se não for conhecido
 * @param desbloqueio o que é preciso para liberar a receita, ou null
 * @param ingredientes slug e quantidade de cada ingrediente
 */
public record Receita(
        String bancada, int rende, Integer tempoSeg, String desbloqueio, Map<String, Integer> ingredientes) {

    public Receita {
        rende = rende == 0 ? 1 : rende;
        ingredientes = Collections.unmodifiableMap(new LinkedHashMap<>(ingredientes));
    }

    /** Quantas vezes é preciso fabricar para ter pelo menos essa quantidade. */
    public long fabricacoesPara(long quantidade) {
        return Math.ceilDiv(quantidade, rende);
    }
}
