package wtf.skidlauren.jcr.log;

import java.util.concurrent.atomic.AtomicInteger;

public class Metrics {
    private final AtomicInteger foundMagic = new AtomicInteger();
    private final AtomicInteger restoredClasses = new AtomicInteger();
    private final AtomicInteger skippedDuplicates = new AtomicInteger();

    public AtomicInteger foundMagic() {
        return foundMagic;
    }

    public AtomicInteger restoredClasses() {
        return restoredClasses;
    }

    public AtomicInteger skippedDuplicates() {
        return skippedDuplicates;
    }
}
