package wtf.skidlauren.jcr.scan;

import java.util.PrimitiveIterator;
import java.util.stream.IntStream;

public class ByteMagicScanner implements MagicScanner {
    private static final byte[] classMagic = {
            (byte) 0xCA, (byte) 0xFE, (byte) 0xBA, (byte) 0xBE
    };

    @Override
    public PrimitiveIterator.OfInt positions(byte[] data) {
        return IntStream.range(0, data.length - classMagic.length + 1)
                .filter(i -> matchesMagic(data, i))
                .iterator();
    }

    private boolean matchesMagic(byte[] data, int index) {
        for (int j = 0; j < classMagic.length; j++) {
            if (data[index + j] != classMagic[j]) {
                return false;
            }
        }

        return true;
    }
}
