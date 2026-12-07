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

import java.util.HashMap;
import java.util.Map;

import elemental2.dom.Location;
import elemental2.dom.URLSearchParams;
import jsinterop.annotations.JsMethod;
import jsinterop.base.Js;

import static org.jboss.elemento.logger.Level.DEBUG;
import static org.jboss.elemento.logger.Level.ERROR;
import static org.jboss.elemento.logger.Level.INFO;
import static org.jboss.elemento.logger.Level.WARN;

/**
 * Small wrapper around <code>console.log</code> that uses categories, {@linkplain Level log levels}, and a predefined log
 * format.
 * <p>
 * The different log methods delegate to the corresponding methods in <code>console</code>:
 * <ol>
 *     <li>{@link #error(String, Object...)} → <a href="https://developer.mozilla.org/en-US/docs/Web/API/console/error_static"><code>console.error()</code></a></li>
 *     <li>{@link #warn(String, Object...)} → <a href="https://developer.mozilla.org/en-US/docs/Web/API/console/warn_static"><code>console.warn()</code></a></li>
 *     <li>{@link #info(String, Object...)} → <a href="https://developer.mozilla.org/en-US/docs/Web/API/console/info_static"><code>console.info()</code></a></li>
 *     <li>{@link #debug(String, Object...)} → <a href="https://developer.mozilla.org/en-US/docs/Web/API/console/debug_static"><code>console.debug()</code></a></li>
 * </ol>
 * <p>
 * You can use an arbitrary string as a category. By using a hierarchical category, you can override subcategories.
 * <a href="https://developer.mozilla.org/en-US/docs/Web/API/console#using_string_substitutions">String substitutions</a>
 * are supported, and you can pass a variable list of parameters to the log methods.
 * <p>
 * The log level is set globally for all categories using {@link Logger#setLevel(Level)}.
 * You can override the level for one category using {@link Logger#setLevel(String, Level)}.
 * To reset a category, use {@link Logger#resetLevel(String)}. If the category contains <code>.</code>,
 * it is interpreted hierarchically. This means that if the category <code>org.jboss</code> is overridden,
 * this is also applied to all subcategories (unless overridden otherwise).
 * <p>
 * The log format is predefined as
 * <pre>
 * HH:mm:ss.SSS &lt;level&gt; [&lt;category&gt;] &lt;message&gt;
 * </pre>
 * and cannot be customized. If the category is a fully qualified class name, the package names are shortened.
 * In any case the category is trimmed and right-aligned.
 * <p>
 * The logger exports some methods with slightly adjusted signatures to JavaScript. You can use them, for instance,
 * in the browser dev tools to control the global and category-based log levels:
 * <ul>
 *     <li><code>org.jboss.elemento.logger.Logger.setLevel(String level)</code> - sets the global log level</li>
 *     <li><code>org.jboss.elemento.logger.Logger.setLevel(String category, String level)</code> - overrides the log level for one category</li>
 *     <li><code>org.jboss.elemento.logger.Logger.resetLevel(String category)</code> - resets the log level for the category to the global log level</li>
 * </ul>
 * Please use the fully qualified name!
 * <p>
 * The logger can also be used on the JVM, e.g., in unit tests of code that is shared between the browser and the JVM. On
 * the JVM, the output is written to {@link System#out} (debug and info) and {@link System#err} (warn and error) using the
 * same log format.
 *
 * @see <a
 * href="https://developer.mozilla.org/en-US/docs/Web/API/console/log_static">https://developer.mozilla.org/en-US/docs/Web/API/console/log_static</a>
 */
public class Logger {

    public static final Level DEFAULT_LEVEL = INFO;
    public static final String LOG_LEVEL_PARAMETER = "log-level";
    private static final int CATEGORY_LENGTH = 23;
    private static final String ROOT_CATEGORY = "root";
    private static final Logger ROOT_LOGGER = new Logger(ROOT_CATEGORY);

    // package local because of unit tests
    static final Map<String, Logger> loggers = new HashMap<>();
    static final LevelOverrides levelOverrides = new LevelOverrides();
    static Level level = DEFAULT_LEVEL;
    private static LogSink sink = new ConsoleSink();

    // J2CL and GWT strip members annotated with @GwtIncompatible. So the JVM sink
    // replaces the console sink on the JVM only, while the browser keeps using the console.
    @GwtIncompatible("JVM only")
    private static final boolean JVM_SINK_INSTALLED = installJvmSink();

    static {
        loggers.put(ROOT_CATEGORY, ROOT_LOGGER);
    }

    @GwtIncompatible("JVM only")
    private static boolean installJvmSink() {
        sink = new JvmSink();
        return true;
    }

    // ------------------------------------------------------ static API

    /**
     * Sets the global log level from the {@value #LOG_LEVEL_PARAMETER} query parameter. If no query parameter was given, this
     * method does nothing.
     */
    public static void initFrom(Location location) {
        initFrom(location, LOG_LEVEL_PARAMETER);
    }

    /**
     * Sets the global log level from the specified query parameter. If no query parameter was given, this method does nothing.
     */
    public static void initFrom(Location location, String queryParameter) {
        if (!location.search.isEmpty()) {
            URLSearchParams query = new URLSearchParams(location.search);
            if (query.has(queryParameter)) {
                String logLevel = query.get(queryParameter);
                try {
                    Level level = Level.valueOf(logLevel.toUpperCase());
                    Logger.setLevel(level);
                } catch (IllegalArgumentException e) {
                    sink.log(ERROR, "Cannot init log level from query parameter '%s'. Invalid level: '%s'",
                            queryParameter, logLevel);
                }
            }
        }
    }

    /**
     * Retrieves or creates a logger with the specified category.
     *
     * @param category the category of the logger
     * @return the logger instance
     */
    public static Logger getLogger(String category) {
        Logger logger;
        if (category == null || category.isEmpty()) {
            logger = ROOT_LOGGER;
        } else {
            logger = loggers.get(category);
            if (logger == null) {
                logger = new Logger(category);
                loggers.put(category, logger);
                applyOverrides();
            }
        }
        return logger;
    }

    /**
     * Sets the global log level.
     *
     * @param level the desired log level to be set
     */
    public static void setLevel(Level level) {
        Logger.level = level;
        sink.log(INFO, "Set global log level to %s", level.name());
    }

    /**
     * Sets the log level for a given category.
     *
     * @param category the category for which to set the log level
     * @param level    the log level to be set
     */
    public static void setLevel(String category, Level level) {
        levelOverrides.addLevel(category, level);
        applyOverrides();
        sink.log(INFO, "Set log level for %s to %s", category, level.name());
    }

    /**
     * Resets the log level for the specified category to the global log level.
     *
     * @param category the category for which the log level needs to be reset
     */
    @JsMethod
    public static void resetLevel(String category) {
        levelOverrides.removeLevel(category);
        applyOverrides();
        sink.log(INFO, "Log level for %s has been reset to global log level (%s)", category, Logger.level.name());
    }

    @JsMethod(name = "setLevel")
    // String-based variant for JavaScript only
    private static void jsSetLevel(String category, String level) {
        if (Js.typeof(level).equals("undefined")) {
            try {
                // just one parameter: category == level
                setLevel(Level.valueOf(category.toUpperCase()));
            } catch (IllegalArgumentException e) {
                sink.log(ERROR, "Cannot set global log level. Invalid level: '%s'", category);
            }
        } else {
            try {
                setLevel(category, Level.valueOf(level.toUpperCase()));
            } catch (IllegalArgumentException e) {
                sink.log(ERROR, "Cannot set log level for '%s'. Invalid level: '%s'", category, level);
            }
        }
    }

    private static void applyOverrides() {
        for (Map.Entry<String, Logger> entry : loggers.entrySet()) {
            String category = entry.getKey();
            Logger logger = entry.getValue();
            logger.customLevel = levelOverrides.overriddenLevel(category);
        }
    }

    // ------------------------------------------------------ instance

    private final String formattedCategory;
    private Level customLevel;

    private Logger(String category) {
        this.formattedCategory = Category.format(category, CATEGORY_LENGTH);
        this.customLevel = null;
    }

    // ------------------------------------------------------ log methods

    public void debug(String message, Object... params) {
        if (isEnabled(DEBUG)) {
            sink.log(DEBUG, format(DEBUG, message), params);
        }
    }

    public void info(String message, Object... params) {
        if (isEnabled(INFO)) {
            sink.log(INFO, format(INFO, message), params);
        }
    }

    public void warn(String message, Object... params) {
        if (isEnabled(WARN)) {
            sink.log(WARN, format(WARN, message), params);
        }
    }

    public void error(String message, Object... params) {
        if (isEnabled(ERROR)) {
            sink.log(ERROR, format(ERROR, message), params);
        }
    }

    public boolean isEnabled(Level level) {
        Level effectiveLevel = customLevel != null ? customLevel : Logger.level;
        return effectiveLevel.ordinal() >= level.ordinal();
    }

    // ------------------------------------------------------ grouping

    public void groupDebug(String message, Object... params) {
        if (isEnabled(DEBUG)) {
            String formatted = format(DEBUG, message);
            group(formatted, params);
        }
    }

    public void groupInfo(String message, Object... params) {
        if (isEnabled(INFO)) {
            String formatted = format(INFO, message);
            group(formatted, params);
        }
    }

    public void groupWarn(String message, Object... params) {
        if (isEnabled(WARN)) {
            String formatted = format(WARN, message);
            group(formatted, params);
        }
    }

    public void groupError(String message, Object... params) {
        if (isEnabled(ERROR)) {
            String formatted = format(ERROR, message);
            group(formatted, params);
        }
    }

    public void groupEnd() {
        sink.groupEnd();
    }

    private void group(String formatted, Object... params) {
        sink.group(formatted, params);
    }

    // ------------------------------------------------------ timers

    public String timeDebug(String message) {
        if (isEnabled(DEBUG)) {
            String timer = format(DEBUG, message);
            sink.time(timer);
            return timer;
        }
        return null;
    }

    public void timeDebugLog(String timer, Object... params) {
        if (isEnabled(DEBUG)) {
            timeLog(timer, params);
        }
    }

    public String timeInfo(String message) {
        if (isEnabled(INFO)) {
            String timer = format(INFO, message);
            sink.time(timer);
            return timer;
        }
        return null;
    }

    public void timeInfoLog(String timer, Object... params) {
        if (isEnabled(INFO)) {
            timeLog(timer, params);
        }
    }

    public String timeWarn(String message) {
        if (isEnabled(WARN)) {
            String timer = format(WARN, message);
            sink.time(timer);
            return timer;
        }
        return null;
    }

    public void timeWarnLog(String timer, Object... params) {
        if (isEnabled(WARN)) {
            timeLog(timer, params);
        }
    }

    public String timeError(String message) {
        if (isEnabled(ERROR)) {
            String timer = format(ERROR, message);
            sink.time(timer);
            return timer;
        }
        return null;
    }

    public void timeErrorLog(String timer, Object... params) {
        if (isEnabled(ERROR)) {
            timeLog(timer, params);
        }
    }

    public void timeEnd(String timer) {
        sink.timeEnd(timer);
    }

    private void timeLog(String timer, Object... params) {
        sink.timeLog(timer, params);
    }

    // ------------------------------------------------------ internal

    private String format(Level level, String message) {
        return sink.timestamp() + " " + level.label + " [" + formattedCategory + "] " + message;
    }
}
