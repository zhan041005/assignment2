package nz.ac.massey.cs251;

import org.apache.log4j.spi.LoggingEvent;

import java.util.List;

public class MemAppenderMXBeanImpl implements MemAppenderMXBean {

    private final MemAppender appender;

    public MemAppenderMXBeanImpl(MemAppender appender) {
        this.appender = appender;
    }

    @Override
    public String[] getCachedMessages() {
        return appender.getCurrentLogs()
                .stream()
                .map(LoggingEvent::getRenderedMessage)
                .toArray(String[]::new);
    }

    @Override
    public long getEstimatedCacheSize() {
        return appender.getCurrentLogs()
                .stream()
                .mapToLong(e -> e.getRenderedMessage().length())
                .sum();
    }

    @Override
    public long getDiscardedCount() {
        return appender.getDiscardedLogCount();
    }
}