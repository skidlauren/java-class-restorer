package wtf.skidlauren.jcr.app;

import wtf.skidlauren.jcr.config.RestoreConfig;

import java.nio.file.Path;

public class CliArgs {
    private final String[] args;

    private CliArgs(String[] args) {
        this.args = args;
    }

    public static CliArgs parse(String[] args) {
        if (args.length < 1) {
            System.err.println("Usage: JavaClassRestorer <input_file|dir|jar> [output_jar] [max_class_size] [package_filter]");
            System.exit(1);
        }
        return new CliArgs(args);
    }

    public RestoreConfig toConfig() {
        Path inputPath = Path.of(args[0]);
        Path outputPath = args.length >= 2 ? Path.of(args[1]) : Path.of(inputPath.getFileName() + "-restored.jar");
        long maxSize = args.length >= 3 ? Long.parseLong(args[2]) : 20_480L;
        String pkgFilter = args.length >= 4 ? args[3] : null;
        return new RestoreConfig(inputPath, outputPath, maxSize, pkgFilter, Runtime.getRuntime().availableProcessors());
    }
}
