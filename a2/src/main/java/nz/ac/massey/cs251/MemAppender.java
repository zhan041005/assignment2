package nz.ac.massey.cs251;

import org.apache.log4j.AppenderSkeleton;
import org.apache.log4j.Layout;
import org.apache.log4j.spi.LoggingEvent;

import javax.management.*;                 // ✅ ① JMX 包
import java.lang.management.ManagementFactory;
import java.util.Collections;
import java.util.List;

public class MemAppender extends AppenderSkeleton {

    private static MemAppender instance;
    private final List<LoggingEvent> events;
    private long discardedCount = 0;
    private int maxSize = 100;

    private MemAppender(List<LoggingEvent> events) {
        this.events = events;
        registerMBean();                     // ✅ ② 注册 MBean
    }

    /* ===== JMX MBean 注册 ===== */
    private void registerMBean() {
        try {
            MemAppenderMXBean mbean = new MemAppenderMXBeanImpl(this);
            ObjectName name = new ObjectName("nz.ac.massey.cs251:type=MemAppender");
            ManagementFactory.getPlatformMBeanServer().registerMBean(mbean, name);
        } catch (Exception e) {
            System.err.println("JMX registration skipped: " + e.getMessage());
        }
    }

    public static synchronized MemAppender getInstance(List<LoggingEvent> events) {
        if (instance == null) instance = new MemAppender(events);
        return instance;
    }

    @Override
    protected void append(LoggingEvent event) {
        if (events.size() >= maxSize) {
            events.remove(0);
            discardedCount++;
        }
        events.add(event);
    }

    /* ===== 测试专用：一次性清空 ===== */
    public void reset() {
        events.clear();
        discardedCount = 0;
    }

    public List<LoggingEvent> getCurrentLogs() {
        return Collections.unmodifiableList(events);
    }

    public List<String> getEventStrings() {
        java.util.List<String> out = new java.util.ArrayList<>();
        for (LoggingEvent e : events) out.add(layout.format(e));
        return Collections.unmodifiableList(out);
    }

    public void printLogs() {
        for (LoggingEvent e : events) System.out.print(layout.format(e));
        events.clear();
    }

    public long getDiscardedLogCount() { return discardedCount; }

    public void setMaxSize(int maxSize) { this.maxSize = maxSize; }

    @Override public void close() {}
    @Override public boolean requiresLayout() { return true; }
}