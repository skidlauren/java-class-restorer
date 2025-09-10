package wtf.skidlauren.jcr.restore;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class DedupIndex {
    private final Set<String> written = ConcurrentHashMap.newKeySet();

    public boolean markIfNew(String name) {
        return written.add(name);
    }
}
