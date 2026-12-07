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

import elemental2.core.JsDate;
import jsinterop.annotations.JsMethod;
import jsinterop.annotations.JsPackage;
import jsinterop.base.Js;

import static elemental2.core.JsArray.asJsArray;
import static elemental2.dom.DomGlobal.console;

/** {@link LogSink} writing to the browser's <code>console</code>. */
final class ConsoleSink implements LogSink {

    @Override
    public String timestamp() {
        String iso = new JsDate().toISOString(); // 2011-10-05T14:48:00.000Z
        return iso.substring(11, 23);
    }

    @Override
    public void log(Level level, String message, Object... params) {
        switch (level) {
            case ERROR:
                error(message, params);
                break;
            case WARN:
                warn(message, params);
                break;
            case INFO:
                info(message, params);
                break;
            case DEBUG:
                debug(message, params);
                break;
            default:
                break;
        }
    }

    @Override
    public void group(String message, Object... params) {
        groupInternal(message, params);
    }

    @Override
    public void groupEnd() {
        console.groupEnd();
    }

    @Override
    public void time(String timer) {
        console.time(timer);
    }

    @Override
    public void timeLog(String timer, Object... params) {
        timeLogInternal(timer, params);
    }

    @Override
    public void timeEnd(String timer) {
        console.timeEnd(timer);
    }

    // ------------------------------------------------------ console methods

    private void debug(String message, Object... params) {
        if (params == null || params.length == 0) {
            console.debug(message);
        } else {
            // I wish there was another way to pass the variable arguments to console.debug()
            // But 'console.debug(formatted, params)' does not work as expected :-(
            Object[] p = adjustParams(params);
            switch (params.length) {
                // @formatter:off
                case  1: console.debug(message, p[0]); break;
                case  2: console.debug(message, p[0], p[1]); break;
                case  3: console.debug(message, p[0], p[1], p[2]); break;
                case  4: console.debug(message, p[0], p[1], p[2], p[3]); break;
                case  5: console.debug(message, p[0], p[1], p[2], p[3], p[4]); break;
                case  6: console.debug(message, p[0], p[1], p[2], p[3], p[4], p[5]); break;
                case  7: console.debug(message, p[0], p[1], p[2], p[3], p[4], p[5], p[6]); break;
                case  8: console.debug(message, p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7]); break;
                case  9: console.debug(message, p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8]); break;
                case 10: console.debug(message, p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8], p[9]); break;
                default: console.debug(message, asJsArray(p));
                // @formatter:on
            }
        }
    }

    private void info(String message, Object... params) {
        if (params == null || params.length == 0) {
            console.info(message);
        } else {
            Object[] p = adjustParams(params);
            switch (params.length) {
                // @formatter:off
                case  1: console.info(message, p[0]); break;
                case  2: console.info(message, p[0], p[1]); break;
                case  3: console.info(message, p[0], p[1], p[2]); break;
                case  4: console.info(message, p[0], p[1], p[2], p[3]); break;
                case  5: console.info(message, p[0], p[1], p[2], p[3], p[4]); break;
                case  6: console.info(message, p[0], p[1], p[2], p[3], p[4], p[5]); break;
                case  7: console.info(message, p[0], p[1], p[2], p[3], p[4], p[5], p[6]); break;
                case  8: console.info(message, p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7]); break;
                case  9: console.info(message, p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8]); break;
                case 10: console.info(message, p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8], p[9]); break;
                default: console.info(message, asJsArray(p));
                // @formatter:on
            }
        }
    }

    private void warn(String message, Object... params) {
        if (params == null || params.length == 0) {
            console.warn(message);
        } else {
            Object[] p = adjustParams(params);
            switch (params.length) {
                // @formatter:off
                case  1: console.warn(message, p[0]); break;
                case  2: console.warn(message, p[0], p[1]); break;
                case  3: console.warn(message, p[0], p[1], p[2]); break;
                case  4: console.warn(message, p[0], p[1], p[2], p[3]); break;
                case  5: console.warn(message, p[0], p[1], p[2], p[3], p[4]); break;
                case  6: console.warn(message, p[0], p[1], p[2], p[3], p[4], p[5]); break;
                case  7: console.warn(message, p[0], p[1], p[2], p[3], p[4], p[5], p[6]); break;
                case  8: console.warn(message, p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7]); break;
                case  9: console.warn(message, p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8]); break;
                case 10: console.warn(message, p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8], p[9]); break;
                default: console.warn(message, asJsArray(p));
                // @formatter:on
            }
        }
    }

    private void error(String message, Object... params) {
        if (params == null || params.length == 0) {
            console.error(message);
        } else {
            Object[] p = adjustParams(params);
            switch (params.length) {
                // @formatter:off
                case  1: console.error(message, p[0]); break;
                case  2: console.error(message, p[0], p[1]); break;
                case  3: console.error(message, p[0], p[1], p[2]); break;
                case  4: console.error(message, p[0], p[1], p[2], p[3]); break;
                case  5: console.error(message, p[0], p[1], p[2], p[3], p[4]); break;
                case  6: console.error(message, p[0], p[1], p[2], p[3], p[4], p[5]); break;
                case  7: console.error(message, p[0], p[1], p[2], p[3], p[4], p[5], p[6]); break;
                case  8: console.error(message, p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7]); break;
                case  9: console.error(message, p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8]); break;
                case 10: console.error(message, p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8], p[9]); break;
                default: console.error(message, asJsArray(p));
                // @formatter:on
            }
        }
    }

    private void groupInternal(String message, Object... params) {
        if (params == null || params.length == 0) {
            console.group(message);
        } else {
            // I wish there was another way to pass the variable arguments to console.group()
            // But 'console.group(formatted, params)' does not work as expected :-(
            Object[] p = adjustParams(params);
            switch (params.length) {
                // @formatter:off
                case  1: console.group(message, p[0]); break;
                case  2: console.group(message, p[0], p[1]); break;
                case  3: console.group(message, p[0], p[1], p[2]); break;
                case  4: console.group(message, p[0], p[1], p[2], p[3]); break;
                case  5: console.group(message, p[0], p[1], p[2], p[3], p[4]); break;
                case  6: console.group(message, p[0], p[1], p[2], p[3], p[4], p[5]); break;
                case  7: console.group(message, p[0], p[1], p[2], p[3], p[4], p[5], p[6]); break;
                case  8: console.group(message, p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7]); break;
                case  9: console.group(message, p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8]); break;
                case 10: console.group(message, p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8], p[9]); break;
                default: console.group(message, asJsArray(p));
                // @formatter:on
            }
        }
    }

    private void timeLogInternal(String timer, Object... params) {
        if (params == null || params.length == 0) {
            console.timeLog(timer);
        } else {
            // I wish there was another way to pass the variable arguments to console.timeLog()
            // But 'console.timeLog(timer, params)' does not work as expected :-(
            Object[] p = adjustParams(params);
            switch (params.length) {
                // @formatter:off
                case  1: console.timeLog(timer, p[0]); break;
                case  2: console.timeLog(timer, p[0], p[1]); break;
                case  3: console.timeLog(timer, p[0], p[1], p[2]); break;
                case  4: console.timeLog(timer, p[0], p[1], p[2], p[3]); break;
                case  5: console.timeLog(timer, p[0], p[1], p[2], p[3], p[4]); break;
                case  6: console.timeLog(timer, p[0], p[1], p[2], p[3], p[4], p[5]); break;
                case  7: console.timeLog(timer, p[0], p[1], p[2], p[3], p[4], p[5], p[6]); break;
                case  8: console.timeLog(timer, p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7]); break;
                case  9: console.timeLog(timer, p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8]); break;
                case 10: console.timeLog(timer, p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8], p[9]); break;
                default: console.timeLog(timer, asJsArray(p));
                // @formatter:on
            }
        }
    }

    // ------------------------------------------------------ internal

    private Object[] adjustParams(Object[] params) {
        Object[] p = new Object[params.length];
        for (int i = 0; i < params.length; i++) {
            if (jsNative(params[i])) {
                p[i] = params[i];
            } else {
                try {
                    p[i] = String.valueOf(params[i]);
                } catch (Throwable t) {
                    p[i] = "error calling String.valueOf() for parameter #" + i + ": " + t.getMessage();
                }
            }
        }
        return p;
    }

    private boolean jsNative(Object object) {
        if (object == null || !Js.typeof(object).equals("object")) {
            return true;
        }
        try {
            String objectType = objectType(object);
            return objectType != null && objectType.startsWith("[object ");
        } catch (Throwable t) {
            return false;
        }
    }

    @JsMethod(namespace = JsPackage.GLOBAL, name = "Object.prototype.toString.call")
    private static native String objectType(Object o);
}
