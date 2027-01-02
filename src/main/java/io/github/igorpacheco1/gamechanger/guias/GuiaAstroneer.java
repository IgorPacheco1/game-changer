package io.github.igorpacheco1.gamechanger.guias;

import io.github.igorpacheco1.gamechanger.crafting.CalculadoraDeCraft;
import io.github.igorpacheco1.gamechanger.crafting.Item;
import io.github.igorpacheco1.gamechanger.crafting.Jogo;
import io.github.igorpacheco1.gamechanger.dados.Recursos;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Planetas, energia e trocas do Astroneer. Os itens são slugs do arquivo do jogo. */
public record GuiaAstroneer(List<String> fontes, List<Planeta> planetas, List<Painel> paineis, List<Troca> trocas) {

    /**
     * @param multiplicadorSolar quanto um painel rende em relação a Sylva, ou null se não for conhecido
     * @param camara energia que cada câmara do planeta pede, em U/s
     * @param materialDoMotor null se não for conhecido
     * @param gases PPU de cada gás do ar
     * @param recursos o que há em cada camada ou região; vazio se o planeta não tiver minérios
     * @param dlc null se o planeta for do jogo base
     */
    public record Planeta(
            String slug,
            String nome,
            String tipo,
            String dificuldade,
            String sol,
            Double multiplicadorSolar,
            String vento,
            int camara,
            String camaraDica,
            String materialDoMotor,
            Map<String, Integer> gases,
            Map<String, List<String>> recursos,
            String cuidado,
            String dlc) {}

    /** @param rende U/s em Sylva, enquanto há sol */
    public record Painel(String item, int rende) {}

    /** Tantas sucatas por tantas unidades de um destes itens. */
    public record Troca(int sucata, int recebe, List<String> itens) {}

    /** O que a pessoa paga e recebe. A plataforma só faz trocas inteiras, então pode sobrar. */
    public record Conta(int sucatas, int recebe) {}

    public static GuiaAstroneer ler() {
        return Recursos.lerJson("/guias/astroneer.json", GuiaAstroneer.class);
    }

    public Planeta planeta(String slug) {
        return planetas.stream().filter(planeta -> planeta.slug().equals(slug)).findFirst().orElseThrow();
    }

    public Conta sucatasPara(String item, int quantidade) {
        Troca troca = trocas.stream().filter(t -> t.itens().contains(item)).findFirst().orElseThrow();
        int vezes = Math.ceilDiv(quantidade, troca.recebe());
        return new Conta(vezes * troca.sucata(), vezes * troca.recebe());
    }

    public List<Planeta> ondeTem(String item) {
        return planetas.stream()
                .filter(planeta -> planeta.recursos().values().stream().anyMatch(itens -> itens.contains(item)))
                .toList();
    }

    /** Painéis necessários para ligar uma câmara do planeta enquanto há sol. */
    public static int paineisPara(Planeta planeta, Painel painel) {
        return (int) Math.ceil(planeta.camara() / (painel.rende() * planeta.multiplicadorSolar()));
    }

    /** Gases do material do motor que não existem no ar do planeta: sem eles, o material tem que vir pronto. */
    public List<Item> gasesQueFaltam(Jogo jogo, Planeta planeta) {
        Set<String> gases = planetas.stream()
                .map(Planeta::gases)
                .map(Map::keySet)
                .flatMap(Collection::stream)
                .collect(Collectors.toSet());
        return CalculadoraDeCraft.calcular(jogo, planeta.materialDoMotor(), 1).materiaPrima().keySet().stream()
                .filter(item -> gases.contains(item.slug()) && !planeta.gases().containsKey(item.slug()))
                .toList();
    }
}
