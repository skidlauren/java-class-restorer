package wtf.skidlauren.jcr.util;

import java.time.Duration;
import java.time.Instant;

public class TimeUtils {
    public static long msSince(Instant start) {
        return Duration.between(start, Instant.now()).toMillis();
    }
}
