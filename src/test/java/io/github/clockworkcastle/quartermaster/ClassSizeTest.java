package io.github.clockworkcastle.quartermaster;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/** No class in the template over 600 lines, like the kit's scripts: split it by job (Store → StoreFiles). */
class ClassSizeTest {

    @Test
    void noClassOver600Lines() throws IOException {
        List<String> big;
        try (Stream<Path> files = Files.walk(Path.of("src/main/java"))) {
            big = files.filter(f -> f.toString().endsWith(".java")).map(f -> {
                try {
                    long n = Files.readAllLines(f).size();
                    return n > 600 ? f.getFileName() + ": " + n + " lines" : null;
                } catch (IOException e) {
                    throw new IllegalStateException(e);
                }
            }).filter(x -> x != null).toList();
        }
        assertThat(big).as("split these").isEmpty();
    }
}
