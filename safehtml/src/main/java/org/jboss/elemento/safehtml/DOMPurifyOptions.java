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
package org.jboss.elemento.safehtml;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import elemental2.core.JsArray;
import elemental2.core.JsRegExp;
import jsinterop.base.JsPropertyMap;

/**
 * Converts a {@link SanitizerConfig} to the plain JavaScript object DOMPurify expects.
 * <p>
 * The conversion has two steps: {@link #entries(SanitizerConfig)} maps the options to DOMPurify keys using plain Java values
 * (testable on the JVM), and {@link #of(SanitizerConfig)} turns them into JavaScript values. Keys are set by name, so Closure
 * ADVANCED mode cannot rename them. Options that are not set are left out, so DOMPurify applies its defaults.
 */
final class DOMPurifyOptions {

    static JsPropertyMap<Object> of(SanitizerConfig config) {
        JsPropertyMap<Object> options = JsPropertyMap.of();
        entries(config).forEach((key, value) -> options.set(key, toJs(value)));
        return options;
    }

    /**
     * Maps the options that are set to DOMPurify keys. Values are {@code List<String>}, {@code Boolean} or
     * {@link SanitizerConfig.UriRegexp}.
     */
    static Map<String, Object> entries(SanitizerConfig config) {
        Map<String, Object> entries = new LinkedHashMap<>();
        put(entries, "ALLOWED_TAGS", config.allowedTags());
        put(entries, "ALLOWED_ATTR", config.allowedAttributes());
        put(entries, "FORBID_TAGS", config.forbiddenTags());
        put(entries, "FORBID_ATTR", config.forbiddenAttributes());
        put(entries, "ALLOW_DATA_ATTR", config.allowDataAttributes());
        put(entries, "ALLOW_ARIA_ATTR", config.allowAriaAttributes());
        put(entries, "ALLOWED_URI_REGEXP", config.allowedUriRegexp());
        put(entries, "ALLOW_UNKNOWN_PROTOCOLS", config.allowUnknownProtocols());
        put(entries, "KEEP_CONTENT", config.keepContent());
        return entries;
    }

    private static void put(Map<String, Object> entries, String key, Optional<?> value) {
        value.ifPresent(v -> entries.put(key, v));
    }

    private static Object toJs(Object value) {
        if (value instanceof List) {
            JsArray<String> array = new JsArray<>();
            for (Object element : (List<?>) value) {
                array.push((String) element);
            }
            return array;
        }
        if (value instanceof SanitizerConfig.UriRegexp) {
            SanitizerConfig.UriRegexp regexp = (SanitizerConfig.UriRegexp) value;
            return new JsRegExp(regexp.source(), regexp.flags());
        }
        return value;
    }

    private DOMPurifyOptions() {
    }
}
