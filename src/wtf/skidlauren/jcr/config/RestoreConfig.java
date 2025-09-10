package wtf.skidlauren.jcr.config;

import java.nio.file.Path;

public record RestoreConfig(
        Path input,
        Path outputJar,
        long maxClassSize,
        String packageFilter,
        int parallelism
) {
}
