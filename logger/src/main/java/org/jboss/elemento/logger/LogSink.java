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

/**
 * Destination of log output. In the browser, this is <code>console</code>; on the JVM (e.g., in unit tests), it's
 * {@link System#out} and {@link System#err}.
 */
interface LogSink {

    /** Returns the current time formatted as <code>HH:mm:ss.SSS</code> (UTC). */
    String timestamp();

    /**
     * Writes a message for the given level. Supports
     * <a href="https://developer.mozilla.org/en-US/docs/Web/API/console#using_string_substitutions">string
     * substitutions</a>.
     */
    void log(Level level, String message, Object... params);

    void group(String message, Object... params);

    void groupEnd();

    void time(String timer);

    void timeLog(String timer, Object... params);

    void timeEnd(String timer);
}
