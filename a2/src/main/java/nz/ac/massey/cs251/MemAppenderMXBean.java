package nz.ac.massey.cs251;

public interface MemAppenderMXBean {
    /** 当前缓存的日志消息数组 */
    String[] getCachedMessages();

    /** 估算缓存总字符数 */
    long getEstimatedCacheSize();

    /** 已丢弃日志总数 */
    long getDiscardedCount();
}