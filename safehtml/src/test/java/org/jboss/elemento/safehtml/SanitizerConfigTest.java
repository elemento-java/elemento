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
import java.util.Optional;

import org.junit.jupiter.api.Test;

import static org.jboss.elemento.safehtml.SanitizerConfig.sanitizerConfig;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SanitizerConfigTest {

    @Test
    void leavesEverythingUnsetByDefault() {
        SanitizerConfig config = sanitizerConfig().build();

        assertTrue(config.allowedTags().isEmpty());
        assertTrue(config.allowedAttributes().isEmpty());
        assertTrue(config.forbiddenTags().isEmpty());
        assertTrue(config.forbiddenAttributes().isEmpty());
        assertTrue(config.allowDataAttributes().isEmpty());
        assertTrue(config.allowAriaAttributes().isEmpty());
        assertTrue(config.allowedUriRegexp().isEmpty());
        assertTrue(config.allowUnknownProtocols().isEmpty());
        assertTrue(config.keepContent().isEmpty());
    }

    @Test
    void keepsConfiguredValues() {
        SanitizerConfig config = sanitizerConfig()
                .allowedTags("b", "a")
                .allowedAttributes("href")
                .forbiddenTags("style")
                .forbiddenAttributes("style")
                .allowDataAttributes(false)
                .allowAriaAttributes(true)
                .allowedUriRegexp("^https?:", "i")
                .allowUnknownProtocols(false)
                .keepContent(true)
                .build();

        assertEquals(Optional.of(List.of("b", "a")), config.allowedTags());
        assertEquals(Optional.of(List.of("href")), config.allowedAttributes());
        assertEquals(Optional.of(List.of("style")), config.forbiddenTags());
        assertEquals(Optional.of(List.of("style")), config.forbiddenAttributes());
        assertEquals(Optional.of(false), config.allowDataAttributes());
        assertEquals(Optional.of(true), config.allowAriaAttributes());
        assertEquals("^https?:", config.allowedUriRegexp().orElseThrow().source());
        assertEquals("i", config.allowedUriRegexp().orElseThrow().flags());
        assertEquals(Optional.of(false), config.allowUnknownProtocols());
        assertEquals(Optional.of(true), config.keepContent());
    }

    @Test
    void distinguishesEmptyListFromUnset() {
        SanitizerConfig config = sanitizerConfig().allowedTags().build();

        assertEquals(Optional.of(List.of()), config.allowedTags());
    }

    @Test
    void usesNoRegexpFlagsByDefault() {
        SanitizerConfig config = sanitizerConfig().allowedUriRegexp("^https?:").build();

        assertEquals("", config.allowedUriRegexp().orElseThrow().flags());
    }

    @Test
    void isNotAffectedByLaterBuilderChanges() {
        SanitizerConfig.Builder builder = sanitizerConfig().allowedTags("b");
        SanitizerConfig first = builder.build();

        builder.allowedTags("a").allowDataAttributes(true);

        assertEquals(Optional.of(List.of("b")), first.allowedTags());
        assertTrue(first.allowDataAttributes().isEmpty());
    }

    @Test
    void isNotAffectedByChangesToTheArgumentArray() {
        String[] tags = {"b", "a"};
        SanitizerConfig config = sanitizerConfig().allowedTags(tags).build();

        tags[0] = "script";

        assertEquals(Optional.of(List.of("b", "a")), config.allowedTags());
    }

    @Test
    void returnsUnmodifiableLists() {
        SanitizerConfig config = sanitizerConfig().allowedTags("b").build();

        assertThrows(UnsupportedOperationException.class, () -> config.allowedTags().orElseThrow().add("script"));
    }

    @Test
    void rejectsNullValues() {
        SanitizerConfig.Builder builder = sanitizerConfig();

        assertThrows(NullPointerException.class, () -> builder.allowedTags((String[]) null));
        assertThrows(NullPointerException.class, () -> builder.allowedTags("b", null));
        assertThrows(NullPointerException.class, () -> builder.allowedAttributes((String) null));
        assertThrows(NullPointerException.class, () -> builder.allowedUriRegexp(null));
        assertThrows(NullPointerException.class, () -> builder.allowedUriRegexp("^https?:", null));
    }
}
