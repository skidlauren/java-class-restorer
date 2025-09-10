package wtf.skidlauren.jcr.scan;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;

import java.io.ByteArrayOutputStream;

public class ClassProbe {
    public ClassNode tryRestore(byte[] data, int startIndex, long maxClassSize) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        for (int i = startIndex; i < data.length && buffer.size() < maxClassSize; i++) {
            buffer.write(data[i]);
            try {
                byte[] candidate = buffer.toByteArray();
                ClassReader reader = new ClassReader(candidate);
                ClassNode node = new ClassNode();
                reader.accept(node, 0);
                return node;
            } catch (Throwable ignored) {
            }
        }
        return null;
    }
}
