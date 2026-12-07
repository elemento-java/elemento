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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.jboss.elemento.logger.Level.DEBUG;
import static org.jboss.elemento.logger.Level.ERROR;
import static org.jboss.elemento.logger.Level.INFO;
import static org.jboss.elemento.logger.Level.WARN;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JvmSinkTest {

    private ByteArrayOutputStream out;
    private ByteArrayOutputStream err;
    private JvmSink sink;

    @BeforeEach
    void beforeEach() {
        out = new ByteArrayOutputStream();
        err = new ByteArrayOutputStream();
        PrintStream outStream = new PrintStream(out, true, StandardCharsets.UTF_8);
        PrintStream errStream = new PrintStream(err, true, StandardCharsets.UTF_8);
        sink = new JvmSink(() -> outStream, () -> errStream);
    }

    // ------------------------------------------------------ timestamp

    @Test
    void timestampFormat() {
        assertTrue(sink.timestamp().matches("\\d{2}:\\d{2}:\\d{2}\\.\\d{3}"), sink.timestamp());
    }

    // ------------------------------------------------------ substitutions

    @Test
    void substituteNoParams() {
        assertEquals("hello", JvmSink.substitute("hello"));
        assertEquals("hello", JvmSink.substitute("hello", (Object[]) null));
    }

    @Test
    void substituteStrings() {
        assertEquals("a=1, b=null", JvmSink.substitute("a=%s, b=%s", 1, null));
        assertEquals("objects foo bar", JvmSink.substitute("objects %o %O", "foo", "bar"));
    }

    @Test
    void substituteNumbers() {
        assertEquals("3 3 3.7", JvmSink.substitute("%d %i %f", 3.7, 3.7, 3.7));
        assertEquals("NaN NaN", JvmSink.substitute("%d %f", "x", "y"));
    }

    @Test
    void substituteCss() {
        assertEquals("styled text", JvmSink.substitute("%cstyled text", "color: red"));
    }

    @Test
    void substituteEscapedPercent() {
        assertEquals("100% done", JvmSink.substitute("%d%% done", 100));
    }

    @Test
    void substituteMissingParams() {
        assertEquals("a=1, b=%s", JvmSink.substitute("a=%s, b=%s", 1));
    }

    @Test
    void substituteUnknownSpecifier() {
        assertEquals("%x 1", JvmSink.substitute("%x %s", 1));
        assertEquals("trailing %", JvmSink.substitute("trailing %"));
    }

    @Test
    void substituteAppendsRemainingParams() {
        assertEquals("a=1 2 3", JvmSink.substitute("a=%s", 1, 2, 3));
        assertEquals("no placeholders 1 2", JvmSink.substitute("no placeholders", 1, 2));
    }

    // ------------------------------------------------------ log

    @Test
    void debugAndInfoGoToOut() {
        sink.log(DEBUG, "debug %s", "message");
        sink.log(INFO, "info");

        assertEquals(lines("debug message", "info"), out());
        assertEquals("", err());
    }

    @Test
    void warnAndErrorGoToErr() {
        sink.log(WARN, "warn");
        sink.log(ERROR, "error %d", 42);

        assertEquals("", out());
        assertEquals(lines("warn", "error 42"), err());
    }

    // ------------------------------------------------------ groups

    @Test
    void groupsIndentMessages() {
        sink.group("outer %s", "group");
        sink.log(INFO, "level 1");
        sink.group("inner");
        sink.log(WARN, "level 2");
        sink.groupEnd();
        sink.log(INFO, "level 1 again");
        sink.groupEnd();
        sink.log(INFO, "level 0");

        assertEquals(lines("outer group", "  level 1", "  inner", "  level 1 again", "level 0"), out());
        assertEquals(lines("    level 2"), err());
    }

    @Test
    void unbalancedGroupEndIsIgnored() {
        sink.groupEnd();
        sink.log(INFO, "not indented");

        assertEquals(lines("not indented"), out());
    }

    // ------------------------------------------------------ timers

    @Test
    void timerLogAndEnd() {
        sink.time("timer");
        sink.timeLog("timer", "step", 1);
        sink.timeEnd("timer");

        String[] lines = out().split(System.lineSeparator());
        assertEquals(2, lines.length);
        assertTrue(lines[0].matches("timer: \\d+\\.\\d{3} ms step 1"), lines[0]);
        assertTrue(lines[1].matches("timer: \\d+\\.\\d{3} ms - timer ended"), lines[1]);
        assertEquals("", err());
    }

    @Test
    void unknownTimer() {
        sink.timeLog("unknown");
        sink.timeEnd("unknown");

        assertEquals("", out());
        assertEquals(lines("Timer 'unknown' does not exist", "Timer 'unknown' does not exist"), err());
    }

    @Test
    void endedTimerIsRemoved() {
        sink.time("timer");
        sink.timeEnd("timer");
        sink.timeEnd("timer");

        assertEquals(lines("Timer 'timer' does not exist"), err());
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
