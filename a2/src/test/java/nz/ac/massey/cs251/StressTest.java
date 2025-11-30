package nz.ac.massey.cs251;

import org.apache.log4j.*;
import org.apache.log4j.spi.LoggingEvent;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 * 性能对比：
 * 1. MemAppender-LinkedList vs ArrayList
 * 2. ConsoleAppender vs FileAppender
 * 3. PatternLayout vs VelocityLayout
 * 参数化 maxSize：1 / 10 / 100 / 1 000 / 10 000 / 1 000 000
 * 总日志量：10 000 条
 */
class StressTest {

    private static final int LOG_COUNT = 10_000;
    private Logger logger;

    @AfterEach
    void tearDown() {
        Logger.getRootLogger().removeAllAppenders();
    }

    /* ---------- 1. MemAppender 列表实现对比 ---------- */
    @ParameterizedTest
    @ValueSource(ints = {1, 10, 100, 1_000, 10_000, 1_000_000})
    void memAppenderLinkedList(int maxSize) {
        runMemAppender(new LinkedList<>(), maxSize, "LinkedList");
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 10, 100, 1_000, 10_000, 1_000_000})
    void memAppenderArrayList(int maxSize) {
        runMemAppender(new ArrayList<>(LOG_COUNT), maxSize, "ArrayList");
    }

    private void runMemAppender(List<LoggingEvent> list, int maxSize, String label) {
        MemAppender appender = MemAppender.getInstance(list);
        appender.setMaxSize(maxSize);
        appender.setLayout(new PatternLayout("%p - %m%n"));
        logger = Logger.getLogger("Stress");
        logger.removeAllAppenders();
        logger.addAppender(appender);
        logger.setLevel(Level.INFO);

        long start = System.nanoTime();
        for (int i = 0; i < LOG_COUNT; i++) {
            logger.info("msg " + i);
        }
        long ns = System.nanoTime() - start;
        double ms = ns / 1_000_000.0;
        long discard = appender.getDiscardedLogCount();

        // 控制台输出，方便手动复制到 performance-analysis.pdf
        System.out.printf("MemAppender-%s maxSize=%,d  logs=%,d  discarded=%,d  time=%.2f ms%n",
                label, maxSize, LOG_COUNT, discard, ms);
    }

    /* ---------- 2. Appender 对比 ---------- */
    @Test
    void consoleAppender() throws InterruptedException {
        ConsoleAppender app = new ConsoleAppender(new PatternLayout("%p - %m%n"));
        logger = Logger.getLogger("Console");
        logger.removeAllAppenders();
        logger.addAppender(app);
        logger.setLevel(Level.INFO);

        long start = System.nanoTime();
        for (int i = 0; i < LOG_COUNT; i++) logger.info("msg " + i);
        long ms = (System.nanoTime() - start) / 1_000_000;
        System.out.printf("ConsoleAppender  time=%d ms%n", ms);

        /* ===== JMX 等待 ===== */
        System.out.println(">>> JVM ready for VisualVM, sleeping 120 s...");
        Thread.sleep(120_000);
    }
    @Test
    void fileAppender() throws Exception {
        String file = "target/stress.log";
        FileAppender app = new FileAppender(new PatternLayout("%p - %m%n"), file, false);
        logger = Logger.getLogger("File");
        logger.removeAllAppenders();
        logger.addAppender(app);
        logger.setLevel(Level.INFO);

        long start = System.nanoTime();
        for (int i = 0; i < LOG_COUNT; i++) logger.info("msg " + i);
        long ms = (System.nanoTime() - start) / 1_000_000;
        System.out.printf("FileAppender  time=%d ms  file=%s%n", ms, new File(file).getAbsolutePath());
    }

    /* ---------- 3. Layout 对比 ---------- */
    @Test
    void patternLayoutSpeed() {
        MemAppender app = MemAppender.getInstance(new ArrayList<>());
        app.setLayout(new PatternLayout("%p - %m%n"));
        logger = Logger.getLogger("Patt");
        logger.removeAllAppenders();
        logger.addAppender(app);
        logger.setLevel(Level.INFO);

        long start = System.nanoTime();
        for (int i = 0; i < LOG_COUNT; i++) logger.info("msg " + i);
        long ms = (System.nanoTime() - start) / 1_000_000;
        System.out.printf("PatternLayout  time=%d ms%n", ms);
    }

    @Test
    void velocityLayoutSpeed() {
        MemAppender app = MemAppender.getInstance(new ArrayList<>());
        app.setLayout(new VelocityLayout("[$p] $m$n"));
        logger = Logger.getLogger("Vel");
        logger.removeAllAppenders();
        logger.addAppender(app);
        logger.setLevel(Level.INFO);

        long start = System.nanoTime();
        for (int i = 0; i < LOG_COUNT; i++) logger.info("msg " + i);
        long ms = (System.nanoTime() - start) / 1_000_000;
        System.out.printf("VelocityLayout  time=%d ms%n", ms);
    }
}