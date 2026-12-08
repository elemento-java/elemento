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
package org.jboss.elemento.intl;

import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultLocaleTest {

    @AfterEach
    void reset() {
        DefaultLocale.reset();
    }

    @Test
    void isUnsetInitially() {
        assertTrue(DefaultLocale.get().isEmpty());
    }

    @Test
    void returnsTheLocaleThatWasSet() {
        DefaultLocale.set("de-CH");

        assertEquals(Optional.of("de-CH"), DefaultLocale.get());
    }

    @Test
    void replacesThePreviousLocale() {
        DefaultLocale.set("de-CH");
        DefaultLocale.set("fr");

        assertEquals(Optional.of("fr"), DefaultLocale.get());
    }

    @Test
    void isUnsetAfterReset() {
        DefaultLocale.set("de-CH");

        DefaultLocale.reset();

        assertTrue(DefaultLocale.get().isEmpty());
    }

    @Test
    void rejectsNullAndEmptyTags() {
        assertThrows(NullPointerException.class, () -> DefaultLocale.set((String) null));
        assertThrows(NullPointerException.class, () -> DefaultLocale.set((Locale) null));
        assertThrows(IllegalArgumentException.class, () -> DefaultLocale.set(""));
        assertThrows(IllegalArgumentException.class, () -> DefaultLocale.set("  "));
    }

    @Test
    void keepsThePreviousLocaleWhenRejectingATag() {
        DefaultLocale.set("de-CH");

        assertThrows(IllegalArgumentException.class, () -> DefaultLocale.set(""));

        assertEquals(Optional.of("de-CH"), DefaultLocale.get());
    }
}
