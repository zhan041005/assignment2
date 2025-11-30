package nz.ac.massey.cs251;

import org.apache.log4j.Layout;
import org.apache.log4j.spi.LoggingEvent;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;

import java.io.StringWriter;
import java.util.Date;

public class VelocityLayout extends Layout {

    /* 1. 默认模板，IDEA 不会再提示“类从未使用” */
    private String pattern = "[$p] $c $d: $m$n";

    /* 2. 单例引擎，减少重复创建 */
    private static final VelocityEngine ENGINE = new VelocityEngine();
    static {
        ENGINE.init();
    }

    /* 3. 无参构造：给 log4j.properties 用 */
    public VelocityLayout() { }

    /* 4. 带参构造：给代码 new 时用，消除“从未使用” */
    public VelocityLayout(String pattern) {
        this.pattern = pattern;
    }

    @Override
    public String format(LoggingEvent event) {
        VelocityContext ctx = new VelocityContext();
        ctx.put("c", event.getLoggerName());
        ctx.put("d", new Date(event.getTimeStamp()).toString()); // Date 已导入
        ctx.put("m", event.getRenderedMessage());
        ctx.put("p", event.getLevel().toString());
        ctx.put("t", Thread.currentThread().getName());
        ctx.put("n", System.lineSeparator());

        StringWriter sw = new StringWriter();
        ENGINE.evaluate(ctx, sw, "log", pattern);
        return sw.toString();
    }

    @Override
    public boolean ignoresThrowable() {
        return true;
    }

    @Override
    public void activateOptions() { }

    /* 5. 给测试或外部代码用，消除“从未使用” */
    public void setPattern(String pattern) {
        this.pattern = pattern;
    }
}