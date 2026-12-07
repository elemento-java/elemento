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

import java.io.PrintStream;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

import static org.jboss.elemento.logger.Level.ERROR;
import static org.jboss.elemento.logger.Level.WARN;

/**
 * {@link LogSink} for the JVM, e.g., when code using {@link Logger} runs in unit tests. Writes {@link Level#ERROR} and
 * {@link Level#WARN} messages to {@link System#err} and everything else to {@link System#out}. Groups are rendered by
 * indentation; timers measure the elapsed time using {@link System#nanoTime()}.
 * <p>
 * Not compiled by J2CL or GWT.
 */
@GwtIncompatible("JVM only")
final class JvmSink implements LogSink {

    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("HH:mm:ss.SSS").withZone(ZoneOffset.UTC);
    private static final String INDENT = "  ";
    private static final double NANOS_PER_MILLI = 1_000_000.0;
    private static final String NAN = "NaN";

    private final Supplier<PrintStream> out;
    private final Supplier<PrintStream> err;
    private final Map<String, Long> timers;
    private int groupDepth;

    /** Uses {@link System#out} and {@link System#err}, resolved on each call to honor {@link System#setOut(PrintStream)}. */
    JvmSink() {
        this(() -> System.out, () -> System.err);
    }

    JvmSink(Supplier<PrintStream> out, Supplier<PrintStream> err) {
        this.out = out;
        this.err = err;
        this.timers = new HashMap<>();
        this.groupDepth = 0;
    }

    // ------------------------------------------------------ log sink

    @Override
    public String timestamp() {
        return TIMESTAMP.format(Instant.now());
    }

    @Override
    public void log(Level level, String message, Object... params) {
        PrintStream stream = level == ERROR || level == WARN ? err.get() : out.get();
        print(stream, substitute(message, params));
    }

    @Override
    public void group(String message, Object... params) {
        print(out.get(), substitute(message, params));
        groupDepth++;
    }

    @Override
    public void groupEnd() {
        if (groupDepth > 0) {
            groupDepth--;
        }
    }

    @Override
    public void time(String timer) {
        timers.put(timer, System.nanoTime());
    }

    @Override
    public void timeLog(String timer, Object... params) {
        Long start = timers.get(timer);
        if (start == null) {
            unknownTimer(timer);
        } else {
            StringBuilder builder = new StringBuilder(elapsed(timer, start));
            appendRemaining(builder, params, 0);
            print(out.get(), builder.toString());
        }
    }

    @Override
    public void timeEnd(String timer) {
        Long start = timers.remove(timer);
        if (start == null) {
            unknownTimer(timer);
        } else {
            print(out.get(), elapsed(timer, start) + " - timer ended");
        }
    }

    // ------------------------------------------------------ substitutions

    /**
     * Applies <a href="https://developer.mozilla.org/en-US/docs/Web/API/console#using_string_substitutions">string
     * substitutions</a> like the browser console: <code>%s</code>, <code>%o</code>, <code>%O</code>, <code>%d</code>,
     * <code>%i</code>, <code>%f</code>, <code>%c</code> (consumed, but not rendered) and <code>%%</code>. Parameters without a
     * placeholder are appended, separated by a space.
     */
    static String substitute(String message, Object... params) {
        if (params == null || params.length == 0) {
            return message;
        }
        StringBuilder builder = new StringBuilder();
        int param = 0;
        int index = 0;
        while (index < message.length()) {
            char current = message.charAt(index);
            char next = index + 1 < message.length() ? message.charAt(index + 1) : 0;
            if (current == '%' && next == '%') {
                builder.append('%');
                index += 2;
            } else if (current == '%' && isSpecifier(next) && param < params.length) {
                appendParam(builder, next, params[param++]);
                index += 2;
            } else {
                builder.append(current);
                index++;
            }
        }
        appendRemaining(builder, params, param);
        return builder.toString();
    }

    private static boolean isSpecifier(char c) {
        return c == 's' || c == 'o' || c == 'O' || c == 'd' || c == 'i' || c == 'f' || c == 'c';
    }

    private static void appendParam(StringBuilder builder, char specifier, Object param) {
        switch (specifier) {
            case 'd':
            case 'i':
                builder.append(param instanceof Number number ? String.valueOf(number.longValue()) : NAN);
                break;
            case 'f':
                builder.append(param instanceof Number number ? String.valueOf(number.doubleValue()) : NAN);
                break;
            case 'c':
                // CSS styles have no meaning outside the browser
                break;
            default:
                builder.append(safeToString(param));
                break;
        }
    }

    private static void appendRemaining(StringBuilder builder, Object[] params, int from) {
        if (params != null) {
            for (int i = from; i < params.length; i++) {
                builder.append(' ').append(safeToString(params[i]));
            }
        }
    }

    private static String safeToString(Object object) {
        try {
            return String.valueOf(object);
        } catch (RuntimeException e) {
            return "error calling String.valueOf(): " + e.getMessage();
        }
    }

    // ------------------------------------------------------ internal

    private String elapsed(String timer, long start) {
        double millis = (System.nanoTime() - start) / NANOS_PER_MILLI;
        return timer + ": " + String.format(Locale.ROOT, "%.3f", millis) + " ms";
    }

    private void unknownTimer(String timer) {
        print(err.get(), "Timer '" + timer + "' does not exist");
    }

    private void print(PrintStream stream, String message) {
        stream.println(INDENT.repeat(groupDepth) + message);
    }
}
