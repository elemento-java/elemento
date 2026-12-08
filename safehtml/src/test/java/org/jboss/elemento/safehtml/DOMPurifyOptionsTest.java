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

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import static org.jboss.elemento.safehtml.SanitizerConfig.sanitizerConfig;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DOMPurifyOptionsTest {

    @Test
    void omitsOptionsThatAreNotSet() {
        assertTrue(DOMPurifyOptions.entries(sanitizerConfig().build()).isEmpty());
    }

    @Test
    void mapsEveryOptionToItsDOMPurifyKey() {
        SanitizerConfig config = sanitizerConfig()
                .allowedTags("b")
                .allowedAttributes("href")
                .forbiddenTags("style")
                .forbiddenAttributes("onclick")
                .allowDataAttributes(false)
                .allowAriaAttributes(true)
                .allowedUriRegexp("^https?:", "i")
                .allowUnknownProtocols(false)
                .keepContent(true)
                .build();

        Map<String, Object> entries = DOMPurifyOptions.entries(config);

        assertEquals(List.of("b"), entries.get("ALLOWED_TAGS"));
        assertEquals(List.of("href"), entries.get("ALLOWED_ATTR"));
        assertEquals(List.of("style"), entries.get("FORBID_TAGS"));
        assertEquals(List.of("onclick"), entries.get("FORBID_ATTR"));
        assertEquals(false, entries.get("ALLOW_DATA_ATTR"));
        assertEquals(true, entries.get("ALLOW_ARIA_ATTR"));
        assertInstanceOf(SanitizerConfig.UriRegexp.class, entries.get("ALLOWED_URI_REGEXP"));
        assertEquals(false, entries.get("ALLOW_UNKNOWN_PROTOCOLS"));
        assertEquals(true, entries.get("KEEP_CONTENT"));
        assertEquals(9, entries.size());
    }
}
