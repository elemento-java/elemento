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
package org.jboss.elemento.i18n;

import org.jboss.elemento.logger.Logger;

/**
 * Prepares {@code String} arguments for {@link Catalog}. Used by generated message bundles.
 * <p>
 * intl-messageformat fails on missing values, so {@code null} becomes an empty string. For parameters annotated as
 * nullable, that happens silently; for all other parameters, a warning is logged as well.
 */
public final class MessageArguments {

    private static final Logger logger = Logger.getLogger(MessageArguments.class.getName());
    private static final String EMPTY = "";

    /**
     * Returns the value of a non-null {@code String} parameter, or an empty string (and logs a warning) if it is
     * {@code null}.
     *
     * @param value     the argument value
     * @param key       the message key, used in the warning
     * @param parameter the parameter name, used in the warning
     */
    public static String text(String value, String key, String parameter) {
        if (value == null) {
            logger.warn("Argument '%s' of message '%s' is null. Using an empty string.", parameter, key);
            return EMPTY;
        }
        return value;
    }

    /** Returns the value of a nullable {@code String} parameter, or an empty string if it is {@code null}. */
    public static String nullableText(String value) {
        return value == null ? EMPTY : value;
    }

    private MessageArguments() {
    }
}
