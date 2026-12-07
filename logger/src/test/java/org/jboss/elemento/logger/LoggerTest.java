/*
 *  Copyright 2023 Red Hat
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */
package org.jboss.elemento.logger;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.jboss.elemento.logger.Level.DEBUG;
import static org.jboss.elemento.logger.Level.ERROR;
import static org.jboss.elemento.logger.Level.INFO;
import static org.jboss.elemento.logger.Level.OFF;
import static org.jboss.elemento.logger.Level.WARN;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoggerTest {

    private static final String TIMESTAMP = "\\d{2}:\\d{2}:\\d{2}\\.\\d{3}";

    private PrintStream originalOut;
    private PrintStream originalErr;
    private ByteArrayOutputStream out;
    private ByteArrayOutputStream err;

    @BeforeEach
    void beforeEach() {
        Logger.level = INFO;
        Logger.loggers.clear();
        Logger.levelOverrides.levels.clear();

        originalOut = System.out;
        originalErr = System.err;
        out = new ByteArrayOutputStream();
        err = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(err, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void afterEach() {
        System.setOut(originalOut);
        System.setErr(originalErr);
    }

    @Test
    void getNullLogger() {
        Logger logger = Logger.getLogger(null);
        assertNotNull(logger);
        assertSame(logger, Logger.getLogger(null));
    }

    @Test
    void getEmptyLogger() {
        Logger logger = Logger.getLogger("");
        assertNotNull(logger);
        assertSame(logger, Logger.getLogger(""));
    }

    @Test
    void getLogger() {
        Logger foo = Logger.getLogger("foo");
        Logger bar = Logger.getLogger("bar");
        assertNotNull(foo);
        assertNotNull(bar);
        assertSame(foo, Logger.getLogger("foo"));
        assertSame(bar, Logger.getLogger("bar"));
        assertNotSame(foo, bar);
    }

    @Test
    void isEnabled() {
        Logger logger = Logger.getLogger("foo");

        Logger.level = OFF;
        assertFalse(logger.isEnabled(ERROR));
        assertFalse(logger.isEnabled(WARN));
        assertFalse(logger.isEnabled(INFO));
        assertFalse(logger.isEnabled(DEBUG));

        Logger.level = ERROR;
        assertTrue(logger.isEnabled(ERROR));
        assertFalse(logger.isEnabled(WARN));
        assertFalse(logger.isEnabled(INFO));
        assertFalse(logger.isEnabled(DEBUG));

        Logger.level = WARN;
        assertTrue(logger.isEnabled(ERROR));
        assertTrue(logger.isEnabled(WARN));
        assertFalse(logger.isEnabled(INFO));
        assertFalse(logger.isEnabled(DEBUG));

        Logger.level = INFO;
        assertTrue(logger.isEnabled(ERROR));
        assertTrue(logger.isEnabled(WARN));
        assertTrue(logger.isEnabled(INFO));
        assertFalse(logger.isEnabled(DEBUG));

        Logger.level = DEBUG;
        assertTrue(logger.isEnabled(ERROR));
        assertTrue(logger.isEnabled(WARN));
        assertTrue(logger.isEnabled(INFO));
        assertTrue(logger.isEnabled(DEBUG));
    }

    @Test
    void isEnabledRootInfoOverriddenDebug() {
        Logger.level = INFO;
        Logger.levelOverrides.addLevel("x.y", DEBUG);

        Logger foo = Logger.getLogger("a.b.c.Foo");
        assertTrue(foo.isEnabled(ERROR));
        assertTrue(foo.isEnabled(WARN));
        assertTrue(foo.isEnabled(INFO));
        assertFalse(foo.isEnabled(DEBUG));

        Logger bar = Logger.getLogger("x.y.z.Bar");
        assertTrue(bar.isEnabled(ERROR));
        assertTrue(bar.isEnabled(WARN));
        assertTrue(bar.isEnabled(INFO));
        assertTrue(bar.isEnabled(DEBUG));
    }

    @Test
    void isEnabledRootDebugOverriddenInfo() {
        Logger.level = DEBUG;
        Logger.levelOverrides.addLevel("x.y", INFO);

        Logger foo = Logger.getLogger("a.b.c.Foo");
        assertTrue(foo.isEnabled(ERROR));
        assertTrue(foo.isEnabled(WARN));
        assertTrue(foo.isEnabled(INFO));
        assertTrue(foo.isEnabled(DEBUG));

        Logger bar = Logger.getLogger("x.y.z.Bar");
        assertTrue(bar.isEnabled(ERROR));
        assertTrue(bar.isEnabled(WARN));
        assertTrue(bar.isEnabled(INFO));
        assertFalse(bar.isEnabled(DEBUG));
    }

    @Test
    void isEnabledMultipleOverrides() {
        Logger.level = WARN;
        Logger.levelOverrides.addLevel("a.b", INFO);
        Logger.levelOverrides.addLevel("a.b.c", DEBUG);
        Logger normal = Logger.getLogger("a.Normal");
        Logger foo = Logger.getLogger("a.b.Foo");
        Logger bar = Logger.getLogger("a.b.d.Bar");
        Logger extra = Logger.getLogger("a.b.c.Extra");

        assertFalse(normal.isEnabled(INFO));
        assertFalse(normal.isEnabled(DEBUG));

        assertTrue(foo.isEnabled(INFO));
        assertFalse(foo.isEnabled(DEBUG));

        assertTrue(bar.isEnabled(INFO));
        assertFalse(bar.isEnabled(DEBUG));

        assertTrue(extra.isEnabled(DEBUG));
    }

    // ------------------------------------------------------ JVM output

    @Test
    void warnOnJvm() {
        Logger.getLogger("test").warn("boom");

        assertEquals("", out());
        assertTrue(err().matches(TIMESTAMP + " WARN  \\[ {19}test\\] boom\\R"), err());
    }

    @Test
    void errorWithParamsOnJvm() {
        Logger.getLogger("test").error("Failed to load %s: %d", "foo", 404);

        assertTrue(err().matches(TIMESTAMP + " ERROR \\[ {19}test\\] Failed to load foo: 404\\R"), err());
    }

    @Test
    void infoOnJvm() {
        Logger.getLogger("test").info("hello %s", "world");

        assertTrue(out().matches(TIMESTAMP + " INFO  \\[ {19}test\\] hello world\\R"), out());
        assertEquals("", err());
    }

    @Test
    void disabledLevelWritesNothing() {
        Logger.getLogger("test").debug("hidden");

        assertEquals("", out());
        assertEquals("", err());
    }

    @Test
    void setLevelOnJvm() {
        Logger.setLevel(DEBUG);
        Logger.setLevel("foo", WARN);
        Logger.resetLevel("foo");

        assertEquals(lines("Set global log level to DEBUG", "Set log level for foo to WARN",
                "Log level for foo has been reset to global log level (DEBUG)"), out());
    }

    @Test
    void groupOnJvm() {
        Logger logger = Logger.getLogger("test");
        logger.groupInfo("group");
        logger.info("nested");
        logger.groupEnd();
        logger.info("top");

        String[] lines = out().split("\\R");
        assertEquals(3, lines.length);
        assertTrue(lines[0].matches(TIMESTAMP + " INFO  \\[ {19}test\\] group"), lines[0]);
        assertTrue(lines[1].matches("  " + TIMESTAMP + " INFO  \\[ {19}test\\] nested"), lines[1]);
        assertTrue(lines[2].matches(TIMESTAMP + " INFO  \\[ {19}test\\] top"), lines[2]);
    }

    @Test
    void timerOnJvm() {
        Logger logger = Logger.getLogger("test");
        String timer = logger.timeInfo("timer");
        logger.timeInfoLog(timer, "step");
        logger.timeEnd(timer);

        String[] lines = out().split("\\R");
        assertEquals(2, lines.length);
        assertTrue(lines[0].matches(TIMESTAMP + " INFO  \\[ {19}test\\] timer: \\d+\\.\\d{3} ms step"), lines[0]);
        assertTrue(lines[1].matches(TIMESTAMP + " INFO  \\[ {19}test\\] timer: \\d+\\.\\d{3} ms - timer ended"),
                lines[1]);
    }

    // ------------------------------------------------------ helper

    private String out() {
        return out.toString(StandardCharsets.UTF_8);
    }

    private String err() {
        return err.toString(StandardCharsets.UTF_8);
    }

    private static String lines(String... lines) {
        StringBuilder builder = new StringBuilder();
        for (String line : lines) {
            builder.append(line).append(System.lineSeparator());
        }
        return builder.toString();
    }
}
