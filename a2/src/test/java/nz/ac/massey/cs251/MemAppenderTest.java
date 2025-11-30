package nz.ac.massey.cs251;

import org.apache.log4j.*;
import org.apache.log4j.spi.LoggingEvent;
import org.junit.jupiter.api.*;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MemAppenderTest {

    private Logger logger;
    private MemAppender appender;

    @BeforeEach
    void setUp() {
        List<LoggingEvent> list = new ArrayList<>();
        appender = MemAppender.getInstance(list);
        appender.setLayout(new PatternLayout("%p - %m%n"));
        logger = Logger.getLogger("TestLogger");
        logger.addAppender(appender);
        logger.setLevel(Level.DEBUG);

        appender.reset();   // 清空旧日志
    }

    @Test
    void appenderStoresLogs() {
        logger.info("Test message");
        assertEquals(1, appender.getCurrentLogs().size());
    }

    @Test
    void maxSizeDiscardsOldLogs() {
        appender.setMaxSize(2);
        logger.info("1");
        logger.info("2");
        logger.info("3");
        assertEquals(2, appender.getCurrentLogs().size());
        assertEquals(1, appender.getDiscardedLogCount());
    }
}