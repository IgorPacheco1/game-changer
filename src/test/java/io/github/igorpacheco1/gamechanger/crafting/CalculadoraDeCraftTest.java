package io.github.igorpacheco1.gamechanger.crafting;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class CalculadoraDeCraftTest {

    @Test
    void multiplicaPelaQuantidade() {
        Jogo jogo = jogo(materia("madeira"), item("bancada", 1, Map.of("madeira", 8)));

        assertEquals(Map.of("madeira", 24L), calcular(jogo, "bancada", 3));
    }

    @Test
    void abreOsIngredientesAteAMateriaPrima() {
        Jogo jogo = jogo(
                materia("minerio"),
                materia("madeira"),
                item("barra", 1, Map.of("minerio", 2)),
                item("picareta", 1, Map.of("barra", 3, "madeira", 4)));

        assertEquals(Map.of("minerio", 6L, "madeira", 4L), calcular(jogo, "picareta", 1));
    }

    @Test
    void arredondaParaCimaQuandoAReceitaRendeMaisDeUm() {
        Jogo jogo = jogo(materia("madeira"), item("piso", 2, Map.of("madeira", 1)));

        assertEquals(Map.of("madeira", 2L), calcular(jogo, "piso", 3));
    }

    @Test
    void somaOIngredienteRepetidoAntesDeArredondar() {
        Jogo jogo = jogo(
                materia("madeira"),
                item("tabua", 2, Map.of("madeira", 1)),
                item("porta", 1, Map.of("tabua", 1)),
                item("casa", 1, Map.of("porta", 1, "tabua", 1)));

        assertEquals(Map.of("madeira", 1L), calcular(jogo, "casa", 1));
    }

    @Test
    void materiaPrimaDevolveElaMesma() {
        assertEquals(Map.of("madeira", 5L), calcular(jogo(materia("madeira")), "madeira", 5));
    }

    @Test
    void asEtapasSaemNaOrdemDeFazer() {
        Jogo jogo = jogo(
                materia("minerio"),
                materia("madeira"),
                item("barra", 1, Map.of("minerio", 1)),
                item("placa", 2, Map.of("barra", 1)),
                item("porta", 1, Map.of("placa", 3, "madeira", 1)));

        var etapas = CalculadoraDeCraft.calcular(jogo, "porta", 1).etapas();

        assertEquals(List.of("barra", "placa", "porta"), etapas.stream().map(e -> e.item().slug()).toList());
        assertEquals(List.of(1, 2, 3), etapas.stream().map(Craft.Etapa::nivel).toList());
        assertEquals(List.of(2L, 4L, 1L), etapas.stream().map(Craft.Etapa::produz).toList());
    }

    @Test
    void materiaPrimaNaoTemEtapas() {
        assertEquals(List.of(), CalculadoraDeCraft.calcular(jogo(materia("madeira")), "madeira", 1).etapas());
    }

    @Test
    void descontaOQueAPessoaJaTem() {
        Jogo jogo = jogo(
                materia("minerio"),
                materia("madeira"),
                item("barra", 1, Map.of("minerio", 1)),
                item("picareta", 1, Map.of("barra", 4, "madeira", 4)));

        Craft falta = CalculadoraDeCraft.calcular(jogo, "picareta", 1, Map.of("madeira", 10L, "barra", 3L));

        assertEquals(Map.of(jogo.item("minerio"), 1L), falta.materiaPrima());
        assertEquals(List.of("barra", "picareta"), falta.etapas().stream().map(e -> e.item().slug()).toList());
    }

    @Test
    void quemTemTudoSoPrecisaMontar() {
        Jogo jogo = jogo(materia("madeira"), item("tabua", 1, Map.of("madeira", 1)), item("porta", 1, Map.of("tabua", 2)));

        Craft falta = CalculadoraDeCraft.calcular(jogo, "porta", 1, Map.of("tabua", 2L));

        assertEquals(Map.of(), falta.materiaPrima());
        assertEquals(List.of("porta"), falta.etapas().stream().map(e -> e.item().slug()).toList());
    }

    @Test
    void recusaReceitaCircular() {
        Jogo jogo = jogo(item("a", 1, Map.of("b", 1)), item("b", 1, Map.of("a", 1)));

        assertThrows(IllegalStateException.class, () -> calcular(jogo, "a", 1));
    }

    @Test
    void recusaItemDesconhecidoEQuantidadeInvalida() {
        Jogo jogo = jogo(materia("madeira"));

        assertThrows(IllegalArgumentException.class, () -> calcular(jogo, "pedra", 1));
        assertThrows(IllegalArgumentException.class, () -> calcular(jogo, "madeira", 0));
    }

    private static Map<String, Long> calcular(Jogo jogo, String slug, int quantidade) {
        return CalculadoraDeCraft.calcular(jogo, slug, quantidade).materiaPrima().entrySet().stream()
                .collect(Collectors.toMap(e -> e.getKey().slug(), Map.Entry::getValue));
    }

    private static Jogo jogo(Item... itens) {
        return new Jogo("teste", "Teste", "🎮", "#FFFFFF", null, List.of(), List.of(itens));
    }

    private static Item materia(String slug) {
        return new Item(slug, slug, slug, null, List.of());
    }

    private static Item item(String slug, int rende, Map<String, Integer> ingredientes) {
        return new Item(slug, slug, slug, null, List.of(new Receita(null, rende, null, null, ingredientes)));
    }
}
