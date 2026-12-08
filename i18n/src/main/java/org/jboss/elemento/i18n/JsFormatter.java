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

import java.util.HashMap;
import java.util.Map;

import jsinterop.base.Js;
import jsinterop.base.JsPropertyMap;

/**
 * Browser {@link Formatter} backed by intl-messageformat. Instances are cached by locale and pattern, because constructing
 * them parses the pattern. The cache is bounded by the number of distinct messages and locales.
 * <p>
 * Tags in patterns are not interpreted ({@code ignoreTag}), so rich-text messages keep their HTML for the sanitizer.
 */
final class JsFormatter implements Formatter {

    /** The name of the global. Not in {@link IntlMessageFormat}: native types can't have initialized fields. */
    static final String INTL_MESSAGE_FORMAT = "IntlMessageFormat";
    static final String MISSING_INTL_MESSAGE_FORMAT = "IntlMessageFormat is not available. "
            + "Import '@elemento-java/i18n' (or set window.IntlMessageFormat) before formatting messages.";
    private static final char CACHE_KEY_SEPARATOR = '\u0000';

    private final Map<String, IntlMessageFormat> cache = new HashMap<>();

    @Override
    public String format(String pattern, String locale, Map<String, Object> args) {
        if (!Js.global().has(INTL_MESSAGE_FORMAT)) {
            throw new IllegalStateException(MISSING_INTL_MESSAGE_FORMAT);
        }
        String cacheKey = locale + CACHE_KEY_SEPARATOR + pattern;
        try {
            IntlMessageFormat messageFormat = cache.computeIfAbsent(cacheKey,
                    key -> new IntlMessageFormat(pattern, locale, null, JsPropertyMap.of("ignoreTag", true)));
            return Js.asString(messageFormat.format(values(args)));
        } catch (RuntimeException e) {
            cache.remove(cacheKey); // never keep a broken formatter
            throw new IllegalArgumentException(e.getMessage(), e);
        }
    }

    private static JsPropertyMap<Object> values(Map<String, Object> args) {
        JsPropertyMap<Object> values = JsPropertyMap.of();
        args.forEach(values::set);
        return values;
    }
}
