package io.github.igorpacheco1.gamechanger.guias;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.igorpacheco1.gamechanger.crafting.Item;
import io.github.igorpacheco1.gamechanger.crafting.Jogo;
import io.github.igorpacheco1.gamechanger.dados.LeitorDeJogos;
import io.github.igorpacheco1.gamechanger.guias.GuiaAstroneer.Conta;
import io.github.igorpacheco1.gamechanger.guias.GuiaAstroneer.Painel;
import io.github.igorpacheco1.gamechanger.guias.GuiaAstroneer.Planeta;
import java.util.List;
import org.junit.jupiter.api.Test;

class GuiaAstroneerTest {

    private static final Jogo JOGO = LeitorDeJogos.ler("astroneer");
    private static final GuiaAstroneer GUIA = GuiaAstroneer.ler();

    @Test
    void aTrocaArredondaParaCima() {
        assertEquals(new Conta(20, 5), GUIA.sucatasPara("lithium", 5));
        assertEquals(new Conta(3, 6), GUIA.sucatasPara("quartz", 5));
        assertEquals(new Conta(9, 6), GUIA.sucatasPara("hematite", 5));
    }

    @Test
    void contaOsPaineisDeUmaCamara() {
        var medio = new Painel("medium-solar-panel", 4);

        assertEquals(26, GuiaAstroneer.paineisPara(GUIA.planeta("glacio"), medio));
        assertEquals(2, GuiaAstroneer.paineisPara(GUIA.planeta("sylva"), medio));
    }

    @Test
    void avisaOGasQueNaoExisteNoPlaneta() {
        assertEquals(List.of("hydrogen"), gasesQueFaltam("glacio"));
        assertEquals(List.of("hydrogen"), gasesQueFaltam("atrox"));
        assertEquals(List.of(), gasesQueFaltam("vesania"));
        assertEquals(List.of(), gasesQueFaltam("sylva"));
    }

    private static List<String> gasesQueFaltam(String planeta) {
        return GUIA.gasesQueFaltam(JOGO, GUIA.planeta(planeta)).stream().map(Item::slug).toList();
    }

    @Test
    void achaOsPlanetasDeUmRecurso() {
        assertEquals(List.of("Vesania", "Novus", "Aeoluz"), GUIA.ondeTem("lithium").stream().map(Planeta::nome).toList());
        assertTrue(GUIA.ondeTem("organic").isEmpty());
    }
}
