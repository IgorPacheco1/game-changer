package io.github.igorpacheco1.gamechanger.crafting;

import java.text.Normalizer;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Procura itens pelo nome em português ou em inglês, sem ligar para acentos e maiúsculas. */
public final class BuscaDeItens {

    private BuscaDeItens() {}

    /** Itens que contêm o texto. O nome igual vem primeiro, depois os que começam com ele. */
    public static List<Item> buscar(Jogo jogo, String texto) {
        String procurado = normalizar(texto);
        return jogo.itens().stream()
                .filter(item -> normalizar(item.nomePt()).contains(procurado)
                        || normalizar(item.nome()).contains(procurado))
                .sorted(Comparator.comparing((Item item) -> !igual(item, procurado))
                        .thenComparing(item -> !comecaCom(item, procurado))
                        .thenComparing(item -> normalizar(item.nomePt())))
                .toList();
    }

    private static boolean igual(Item item, String procurado) {
        return normalizar(item.nomePt()).equals(procurado) || normalizar(item.nome()).equals(procurado);
    }

    private static boolean comecaCom(Item item, String procurado) {
        return normalizar(item.nomePt()).startsWith(procurado) || normalizar(item.nome()).startsWith(procurado);
    }

    /** Tira acentos, maiúsculas e espaços das pontas. */
    public static String normalizar(String texto) {
        return Normalizer.normalize(texto.strip(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }
}
