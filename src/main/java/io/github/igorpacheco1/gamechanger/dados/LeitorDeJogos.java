package io.github.igorpacheco1.gamechanger.dados;

import io.github.igorpacheco1.gamechanger.crafting.Jogo;
import java.util.Comparator;
import java.util.List;

/** Lê os jogos da pasta {@code resources/jogos}. */
public final class LeitorDeJogos {

    private LeitorDeJogos() {}

    /** Lê todos os arquivos da pasta, em ordem de nome. Jogo novo só precisa de um arquivo novo. */
    public static List<Jogo> lerTodos() {
        return Recursos.listar("/jogos", ".json").stream()
                .map(LeitorDeJogos::ler)
                .sorted(Comparator.comparing(Jogo::nome))
                .toList();
    }

    public static Jogo ler(String slug) {
        return Recursos.lerJson("/jogos/" + slug + ".json", Jogo.class);
    }
}
