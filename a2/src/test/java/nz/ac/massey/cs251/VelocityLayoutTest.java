package nz.ac.massey.cs251;

import org.apache.log4j.*;
import org.apache.log4j.spi.LoggingEvent;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

class VelocityLayoutTest {

    private Logger logger;
    private VelocityLayout layout;
    private MemAppender appender;

    @BeforeEach
    void setUp() {
        layout = new VelocityLayout("[$p] $c $d $t: $m$n");
        logger = Logger.getLogger("VLTest");
        logger.removeAllAppenders();
        logger.setLevel(Level.DEBUG);
    }

    @AfterEach
    void tearDown() throws Exception {
        // 强拆 Singleton，保证下条测试从零开始
        java.lang.reflect.Field instField = MemAppender.class.getDeclaredField("instance");
        instField.setAccessible(true);
        instField.set(null, null);

        Logger.getRootLogger().removeAllAppenders();
    }

    @Test
    void allVariablesReplaced() {
        LoggingEvent event = new LoggingEvent(
                "VLTest", logger, System.currentTimeMillis(),
                Level.INFO, "Hello Velocity",
                Thread.currentThread().getName(),
                null, null, null, null);
        String out = layout.format(event);
        assertTrue(out.contains("[INFO]"));
        assertTrue(out.contains("VLTest"));
        assertTrue(out.contains("main"));
        assertTrue(out.contains("Hello Velocity"));
        assertTrue(out.endsWith(System.lineSeparator()));
    }

    @Test
    void setPattern() {
        layout.setPattern("$p|$m$n");
        LoggingEvent event = new LoggingEvent(
                "VLTest", logger, System.currentTimeMillis(),
                Level.WARN, "Warn msg",
                Thread.currentThread().getName(),
                null, null, null, null);
        assertEquals("WARN|Warn msg" + System.lineSeparator(), layout.format(event));
    }

    @Test
    void worksWithMemAppender() {
        appender = MemAppender.getInstance(new java.util.ArrayList<>());
        appender.setLayout(layout);
        logger.addAppender(appender);

        logger.info("Integration check");

        assertEquals(1, appender.getCurrentLogs().size());
        String formatted = appender.getEventStrings().get(0);
        assertTrue(formatted.contains("[INFO]"));
        assertTrue(formatted.contains("Integration check"));
    }
}