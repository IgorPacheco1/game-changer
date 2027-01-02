package io.github.igorpacheco1.gamechanger.dados;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Confere todos os JSONs de jogos, para um erro de digitação não chegar ao bot. */
class ArquivosDosJogosTest {

    private static final Path PASTA = Path.of("src/main/resources/jogos");

    @Test
    void todosOsJogosSaoValidos() throws IOException {
        List<Path> arquivos;
        try (var lista = Files.list(PASTA)) {
            arquivos = lista.filter(a -> a.toString().endsWith(".json")).sorted().toList();
        }
        assertFalse(arquivos.isEmpty(), "Nenhum jogo encontrado em " + PASTA);

        List<String> erros = new ArrayList<>();
        for (Path arquivo : arquivos) {
            validar(arquivo, erros);
        }
        assertEquals(List.of(), erros);
    }

    private static void validar(Path arquivo, List<String> erros) throws IOException {
        JsonNode jogo = new ObjectMapper().readTree(arquivo.toFile());
        String nomeArquivo = arquivo.getFileName().toString();
        if (!nomeArquivo.equals(jogo.path("slug").asText() + ".json")) {
            erros.add(nomeArquivo + ": o nome do arquivo deve ser igual ao slug do jogo");
        }

        if (jogo.path("emoji").asText().isBlank()) {
            erros.add(nomeArquivo + ": está sem emoji");
        }
        if (!jogo.path("cor").asText().matches("#[0-9A-Fa-f]{6}")) {
            erros.add(nomeArquivo + ": a cor deve estar no formato #RRGGBB");
        }

        Set<String> slugs = new HashSet<>();
        for (JsonNode item : jogo.path("itens")) {
            String slug = item.path("slug").asText();
            if (slug.isBlank() || !slugs.add(slug)) {
                erros.add(nomeArquivo + ": slug vazio ou repetido: '" + slug + "'");
            }
            if (item.path("nome").asText().isBlank() || item.path("nome_pt").asText().isBlank()) {
                erros.add(nomeArquivo + ": " + slug + " está sem nome ou nome_pt");
            }
        }
        if (slugs.isEmpty()) {
            erros.add(nomeArquivo + ": nenhum item cadastrado");
        }

        boolean exemploTemReceita = false;
        for (JsonNode item : jogo.path("itens")) {
            exemploTemReceita |= item.path("slug").equals(jogo.path("exemplo")) && !item.path("receitas").isEmpty();
        }
        if (!exemploTemReceita) {
            erros.add(nomeArquivo + ": o exemplo deve ser um item com receita");
        }

        for (JsonNode item : jogo.path("itens")) {
            for (JsonNode receita : item.path("receitas")) {
                validarReceita(nomeArquivo + ": " + item.path("slug").asText(), receita, slugs, erros);
            }
        }
    }

    private static void validarReceita(String onde, JsonNode receita, Set<String> slugs, List<String> erros) {
        JsonNode bancada = receita.get("bancada");
        if (bancada == null) {
            erros.add(onde + " está sem bancada (use null se for feito na mão)");
        } else if (!bancada.isNull() && !slugs.contains(bancada.asText())) {
            erros.add(onde + " usa uma bancada que não existe: " + bancada.asText());
        }

        JsonNode ingredientes = receita.path("ingredientes");
        if (ingredientes.isEmpty()) {
            erros.add(onde + " tem uma receita sem ingredientes");
        }
        ingredientes.fieldNames().forEachRemaining(ingrediente -> {
            if (!slugs.contains(ingrediente)) {
                erros.add(onde + " usa um ingrediente que não existe: " + ingrediente);
            }
            if (ingredientes.get(ingrediente).asInt() <= 0) {
                erros.add(onde + " tem quantidade inválida de " + ingrediente);
            }
        });
        if (receita.has("rende") && receita.get("rende").asInt() <= 0) {
            erros.add(onde + " tem rendimento inválido");
        }
    }
}
