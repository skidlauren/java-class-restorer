package wtf.skidlauren.jcr.log;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDateTime;

public class Logger implements AutoCloseable {
    private final PrintWriter out;

    public Logger(String file) {
        try {
            this.out = new PrintWriter(new FileWriter(file, false));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public synchronized void info(String msg) {
        log("INFO", msg, null);
    }

    public synchronized void warn(String msg) {
        log("WARN", msg, null);
    }

    public synchronized void error(String msg, Throwable t) {
        log("ERROR", msg, t);
    }

    private void log(String level, String msg, Throwable t) {
        String line = "%s [%s] %s".formatted(LocalDateTime.now(), level, msg);
        System.out.println(line);
        out.println(line);
        if (t != null) {
            t.printStackTrace(out);
        }
        out.flush();
    }

    @Override
    public void close() {
        out.close();
    }
}
