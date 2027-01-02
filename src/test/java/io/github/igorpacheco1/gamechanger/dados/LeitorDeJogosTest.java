package io.github.igorpacheco1.gamechanger.dados;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.igorpacheco1.gamechanger.crafting.CalculadoraDeCraft;
import io.github.igorpacheco1.gamechanger.crafting.Item;
import io.github.igorpacheco1.gamechanger.crafting.Jogo;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class LeitorDeJogosTest {

    @Test
    void calculaReceitasDosDoisJogos() {
        assertEquals(
                Map.of("Madeira", 4L, "Minério de ferro", 4L, "Minério de ouro", 1L),
                calcular("core-keeper", "iron-pickaxe"));
        assertEquals(
                Map.of("Orgânico", 3L, "Composto", 2L, "Resina", 1L),
                calcular("astroneer", "medium-rover"));
    }

    @Test
    void leOsCamposOpcionais() {
        Jogo astroneer = LeitorDeJogos.ler("astroneer");

        var laboratorio = astroneer.item("chemistry-lab").receitas().getFirst();
        assertEquals("medium-printer", laboratorio.bancada());
        assertEquals("1600 bytes", laboratorio.desbloqueio());
        assertEquals(1, laboratorio.rende());
        assertEquals(15, astroneer.item("carbon").receitas().getFirst().tempoSeg());
        assertEquals("Todos os planetas", astroneer.item("resin").ondeAchar());
        assertEquals(2, LeitorDeJogos.ler("core-keeper").item("wood-floor").receitas().getFirst().rende());
    }

    @Test
    void todoItemDeTodoJogoPodeSerCalculado() throws IOException {
        List<String> slugs;
        try (var arquivos = Files.list(Path.of("src/main/resources/jogos"))) {
            slugs = arquivos.map(a -> a.getFileName().toString().replace(".json", "")).toList();
        }
        for (String slug : slugs) {
            Jogo jogo = LeitorDeJogos.ler(slug);
            for (Item item : jogo.itens()) {
                assertFalse(CalculadoraDeCraft.materiaPrima(jogo, item.slug(), 1).isEmpty());
            }
        }
    }

    @Test
    void recusaJogoDesconhecido() {
        assertThrows(IllegalArgumentException.class, () -> LeitorDeJogos.ler("nao-existe"));
    }

    private static Map<String, Long> calcular(String jogo, String item) {
        return CalculadoraDeCraft.materiaPrima(LeitorDeJogos.ler(jogo), item, 1).entrySet().stream()
                .collect(Collectors.toMap(e -> e.getKey().nomePt(), Map.Entry::getValue));
    }
}
