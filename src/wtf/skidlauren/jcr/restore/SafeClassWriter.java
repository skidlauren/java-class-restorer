package wtf.skidlauren.jcr.restore;

import org.objectweb.asm.ClassWriter;

public class SafeClassWriter extends ClassWriter {
    public SafeClassWriter(int flags) {
        super(flags);
    }

    @Override
    protected String getCommonSuperClass(String type1, String type2) {
        try {
            return super.getCommonSuperClass(type1, type2);
        } catch (Throwable e) {
            return "java/lang/Object";
        }
    }
}
