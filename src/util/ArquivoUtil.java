package util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ArquivoUtil {

    public static void escrever(String caminho, String conteudo) throws IOException {
        Path path = Path.of(caminho);

        Files.createDirectories(path.getParent());

        Files.writeString(path, conteudo);
    }

    public static String lerArquivo(String caminho) throws IOException {
        return Files.readString(Path.of(caminho));
    }
}
