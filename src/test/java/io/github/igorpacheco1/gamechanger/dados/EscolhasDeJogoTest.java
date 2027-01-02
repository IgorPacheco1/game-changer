package io.github.igorpacheco1.gamechanger.dados;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class EscolhasDeJogoTest {

    @Test
    void cadaPessoaTemOProprioJogo() throws SQLException {
        try (var escolhas = new EscolhasDeJogo(":memory:")) {
            escolhas.escolher("ana", "astroneer");
            escolhas.escolher("bia", "core-keeper");

            assertEquals(Optional.of("astroneer"), escolhas.de("ana"));
            assertEquals(Optional.of("core-keeper"), escolhas.de("bia"));
            assertEquals(Optional.empty(), escolhas.de("caio"));
        }
    }

    @Test
    void apagaSoOsDadosDeQuemPediu() throws SQLException {
        try (var escolhas = new EscolhasDeJogo(":memory:")) {
            escolhas.escolher("ana", "astroneer");
            escolhas.escolher("bia", "core-keeper");
            escolhas.apagar("ana");

            assertEquals(Optional.empty(), escolhas.de("ana"));
            assertEquals(Optional.of("core-keeper"), escolhas.de("bia"));
        }
    }

    @Test
    void aTrocaContinuaDepoisDeReiniciar(@TempDir Path pasta) throws SQLException {
        String arquivo = pasta.resolve("teste.db").toString();
        try (var escolhas = new EscolhasDeJogo(arquivo)) {
            escolhas.escolher("ana", "astroneer");
            escolhas.escolher("ana", "core-keeper");
        }
        try (var escolhas = new EscolhasDeJogo(arquivo)) {
            assertEquals(Optional.of("core-keeper"), escolhas.de("ana"));
        }
    }
}
