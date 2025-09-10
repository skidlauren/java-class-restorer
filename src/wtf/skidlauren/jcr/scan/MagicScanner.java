package wtf.skidlauren.jcr.scan;

import java.util.PrimitiveIterator;

public interface MagicScanner {
    PrimitiveIterator.OfInt positions(byte[] data);
}
