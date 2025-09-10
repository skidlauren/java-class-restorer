package wtf.skidlauren.jcr.app;

import wtf.skidlauren.jcr.config.RestoreConfig;
import wtf.skidlauren.jcr.filter.PackageFilter;
import wtf.skidlauren.jcr.io.InputWalker;
import wtf.skidlauren.jcr.io.JarWriter;
import wtf.skidlauren.jcr.log.Logger;
import wtf.skidlauren.jcr.log.Metrics;
import wtf.skidlauren.jcr.restore.ClassRestorer;
import wtf.skidlauren.jcr.restore.DedupIndex;
import wtf.skidlauren.jcr.scan.ByteMagicScanner;
import wtf.skidlauren.jcr.util.TimeUtils;

import java.time.Instant;

public class App {
    public static void main(String[] args) {
        CliArgs cli = CliArgs.parse(args);
        RestoreConfig cfg = cli.toConfig();

        Logger log = new Logger("restore.log");
        Metrics metrics = new Metrics();
        DedupIndex dedup = new DedupIndex();
        PackageFilter filter = new PackageFilter(cfg.packageFilter());

        try (JarWriter out = new JarWriter(cfg.outputJar(), dedup, log)) {
            InputWalker walker = new InputWalker(log);
            ByteMagicScanner scanner = new ByteMagicScanner();

            ClassRestorer restorer = new ClassRestorer(
                    scanner, filter, out, metrics, log, cfg.maxClassSize(), cfg.parallelism()
            );

            Instant start = Instant.now();
            log.info("Starting restoration from: " + cfg.input());

            walker.walk(cfg.input(), restorer::processBytes);

            log.info("=== Sum ===");
            log.info("Magic signatures: " + metrics.foundMagic().get());
            log.info("Classes: " + metrics.restoredClasses().get());
            log.info("Duplicates (skipped): " + metrics.skippedDuplicates().get());
            log.info("Time taken: " + TimeUtils.msSince(start) + " ms");
        } catch (Exception e) {
            log.error("Fatal: " + e.getMessage(), e);
        }
    }
}
