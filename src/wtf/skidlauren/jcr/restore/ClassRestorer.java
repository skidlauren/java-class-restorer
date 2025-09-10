package wtf.skidlauren.jcr.restore;

import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.tree.ClassNode;
import wtf.skidlauren.jcr.filter.PackageFilter;
import wtf.skidlauren.jcr.io.JarWriter;
import wtf.skidlauren.jcr.log.Logger;
import wtf.skidlauren.jcr.log.Metrics;
import wtf.skidlauren.jcr.scan.ClassProbe;
import wtf.skidlauren.jcr.scan.MagicScanner;

import java.util.concurrent.ForkJoinPool;

public class ClassRestorer {
    private final MagicScanner scanner;
    private final PackageFilter filter;
    private final JarWriter writer;
    private final Metrics metrics;
    private final Logger log;
    private final long maxClassSize;
    private final int parallelism;
    private final ClassProbe probe = new ClassProbe();

    public ClassRestorer(MagicScanner scanner,
                         PackageFilter filter,
                         JarWriter writer,
                         Metrics metrics,
                         Logger log,
                         long maxClassSize,
                         int parallelism) {
        this.scanner = scanner;
        this.filter = filter;
        this.writer = writer;
        this.metrics = metrics;
        this.log = log;
        this.maxClassSize = maxClassSize;
        this.parallelism = parallelism;
    }

    public void processBytes(byte[] data) {
        ForkJoinPool pool = new ForkJoinPool(parallelism);
        pool.submit(() -> {
            scanner.positions(data).forEachRemaining((int i) -> {
                metrics.foundMagic().incrementAndGet();
                ClassNode node = probe.tryRestore(data, i, maxClassSize);
                if (node != null && filter.test(node.name)) {
                    writer.writeClass(node, () -> {
                        SafeClassWriter cw = new SafeClassWriter(
                                ClassWriter.COMPUTE_MAXS | ClassWriter.COMPUTE_FRAMES
                        );
                        node.accept(cw);
                        return cw.toByteArray();
                    }, metrics, log);
                    metrics.restoredClasses().incrementAndGet();
                    log.info("Restored: " + node.name);
                }
            });
        }).join();
    }

}
