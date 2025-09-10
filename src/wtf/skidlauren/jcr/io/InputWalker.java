package wtf.skidlauren.jcr.io;

import wtf.skidlauren.jcr.log.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Consumer;
import java.util.jar.JarFile;

public class InputWalker {
    private final Logger log;

    public InputWalker(Logger log) {
        this.log = log;
    }

    public void walk(Path input, Consumer<byte[]> consumer) throws IOException {
        if (Files.isDirectory(input)) {
            Files.walk(input).filter(Files::isRegularFile).forEach(p -> readFile(p, consumer));
        } else if (input.toString().endsWith(".jar")) {
            try (JarFile jar = new JarFile(input.toFile())) {
                jar.stream().forEach(entry -> {
                    try (InputStream is = jar.getInputStream(entry)) {
                        consumer.accept(is.readAllBytes());
                    } catch (IOException e) {
                        log.warn("Error reading JAR entry: " + entry.getName());
                    }
                });
            }
        } else {
            readFile(input, consumer);
        }
    }

    private void readFile(Path p, Consumer<byte[]> consumer) {
        try {
            consumer.accept(Files.readAllBytes(p));
        } catch (IOException e) {
            log.warn("I/O Error reading file: " + p);
        }
    }
}
