package wtf.skidlauren.jcr.io;

import org.objectweb.asm.tree.ClassNode;
import wtf.skidlauren.jcr.log.Logger;
import wtf.skidlauren.jcr.log.Metrics;
import wtf.skidlauren.jcr.restore.DedupIndex;

import java.io.BufferedOutputStream;
import java.io.Closeable;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.function.Supplier;
import java.util.jar.JarOutputStream;
import java.util.zip.ZipEntry;

public class JarWriter implements Closeable {
    private final JarOutputStream out;
    private final DedupIndex dedup;
    private final Logger log;

    public JarWriter(Path output, DedupIndex dedup, Logger log) throws IOException {
        this.out = new JarOutputStream(new BufferedOutputStream(new FileOutputStream(output.toFile())));
        this.dedup = dedup;
        this.log = log;
    }

    public synchronized void writeClass(ClassNode node, Supplier<byte[]> bytesSupplier, Metrics metrics, Logger log) {
        String entryName = node.name + ".class";
        if (!dedup.markIfNew(entryName)) {
            metrics.skippedDuplicates().incrementAndGet();
            return;
        }
        try {
            out.putNextEntry(new ZipEntry(entryName));
            out.write(bytesSupplier.get());
            out.closeEntry();
        } catch (IOException e) {
            log.warn("Error writing " + entryName + ": " + e.getMessage());
        }
    }

    @Override
    public void close() throws IOException {
        out.close();
    }
}
