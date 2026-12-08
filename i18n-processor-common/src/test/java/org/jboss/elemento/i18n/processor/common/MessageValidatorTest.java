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
package org.jboss.elemento.i18n.processor.common;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static java.util.Collections.emptyList;
import static java.util.List.of;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MessageValidatorTest {

    // ------------------------------------------------------ accepted

    @Test
    void acceptsPlainText() {
        assertEquals(emptyList(), MessageValidator.validate("Save", of()));
    }

    @Test
    void acceptsPlural() {
        assertEquals(emptyList(), MessageValidator.validate("{count, plural, one {# item} other {# items}}", of("count")));
    }

    @Test
    void acceptsNumberDateAndTimeArguments() {
        assertEquals(emptyList(), MessageValidator.validate("{n, number} {d, date, short} {t, time}", of("n", "d", "t")));
    }

    // ------------------------------------------------------ warnings

    @Test
    void warnsAboutDateAndTimeArgumentsWithoutStyle() {
        assertEquals(List.of(
                "Argument 'd' has no date style, so the browser and the JVM format it differently. "
                        + "Use {d, date, short}, {d, date, medium} or {d, date, long}.",
                "Argument 't' has no time style, so the browser and the JVM format it differently. "
                        + "Use {t, time, short}, {t, time, medium} or {t, time, long}."),
                MessageValidator.warnings("{d, date} at {t, time}"));
    }

    @Test
    void warnsAboutNestedDateArgumentsWithoutStyle() {
        assertEquals(1, MessageValidator.warnings("{n, plural, one {on {d, date}} other {{d, date, short}}}").size());
    }

    @Test
    void acceptsDateAndTimeArgumentsWithStyle() {
        assertEquals(emptyList(), MessageValidator.warnings("{d, date, medium} {t, time, short} {n, number} {s}"));
    }

    @Test
    void hasNoWarningsForBrokenMessages() {
        assertEquals(emptyList(), MessageValidator.warnings("{d, date"));
    }

    @Test
    void acceptsSelectAndSelectOrdinal() {
        assertEquals(emptyList(), MessageValidator.validate(
                "{s, select, a {x} other {y}} {n, selectordinal, one {#st} other {#th}}", of("s", "n")));
    }

    @Test
    void acceptsDoubledApostrophes() {
        assertEquals(emptyList(), MessageValidator.validate("Discard ''{name}''? It''s gone.", of("name")));
    }

    @Test
    void acceptsQuotedLiteralBraces() {
        assertEquals(emptyList(), MessageValidator.validate("Use '{'braces'}' like this", of()));
    }

    @Test
    void acceptsTags() {
        assertEquals(emptyList(), MessageValidator.validate("Click <a href=\"/help\">here</a>, <b>{name}</b>", of("name")));
    }

    // ------------------------------------------------------ rejected

    @Test
    void rejectsSyntaxErrors() {
        List<String> problems = MessageValidator.validate("{count, plural, one {", of("count"));

        assertEquals(1, problems.size());
        assertTrue(problems.get(0).contains("syntax"));
    }

    @Test
    void rejectsNumberedArguments() {
        assertContains(MessageValidator.validate("Hi {0}", of()), "numbered");
    }

    @Test
    void rejectsUnknownArguments() {
        assertContains(MessageValidator.validate("Hi {name}", of()), "Unknown argument 'name'");
    }

    @Test
    void rejectsUnusedParameters() {
        assertContains(MessageValidator.validate("Hi", of("name")), "Unused parameter 'name'");
    }

    @Test
    void rejectsApostropheBeforeBrace() {
        assertContains(MessageValidator.validate("Discard '{name}'?", of("name")), "apostrophe");
    }

    @ParameterizedTest
    @ValueSource(strings = {"{n, choice, 0#none|1#one|1<many}", "{n, spellout}", "{n, ordinal}", "{n, duration}"})
    void rejectsArgumentTypesIntlMessageFormatDoesNotSupport(String pattern) {
        assertContains(MessageValidator.validate(pattern, of("n")), "not supported by intl-messageformat");
    }

    @Test
    void rejectsUnsupportedArgumentsNestedInPlural() {
        assertContains(MessageValidator.validate("{c, plural, other {{n, spellout}}}", of("c", "n")), "spellout");
    }

    // ------------------------------------------------------ select arguments

    @Test
    void findsSelectArguments() {
        Set<String> select = MessageValidator.selectArguments(
                "{type, select, a {x} other {y}} {count, plural, other {{kind, select, other {z}}}} {name}");

        assertEquals(Set.of("type", "kind"), select);
    }

    // ------------------------------------------------------ namespace

    @ParameterizedTest
    @ValueSource(strings = {"app", "pfj", "hal2", "a"})
    void acceptsValidNamespaces(String namespace) {
        assertTrue(MessageValidator.isValidNamespace(namespace));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "App", "2app", "my-app", "my_app", "my.app", " app"})
    void rejectsInvalidNamespaces(String namespace) {
        assertFalse(MessageValidator.isValidNamespace(namespace));
    }

    @Test
    void rejectsNullNamespace() {
        assertFalse(MessageValidator.isValidNamespace(null));
    }

    private static void assertContains(List<String> problems, String expected) {
        assertTrue(problems.stream().anyMatch(p -> p.contains(expected)), () -> "No problem contains '" + expected + "': " + problems);
    }
}
