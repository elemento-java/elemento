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
package org.jboss.elemento.i18n.processor;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

import org.gwtproject.safehtml.shared.SafeHtml;
import org.jboss.elemento.i18n.Catalog;
import org.jboss.elemento.i18n.Translations;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.google.testing.compile.Compilation;

import static com.google.testing.compile.CompilationSubject.assertThat;
import static org.jboss.elemento.i18n.processor.Sources.bundle;
import static org.jboss.elemento.i18n.processor.Sources.compile;
import static org.jboss.elemento.i18n.processor.Sources.source;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** Compiles a bundle with the processor, then calls the generated implementation on the JVM (formatted with ICU4J). */
class GeneratedImplTest {

    private static Object messages;
    private static Class<?> kind;

    @BeforeAll
    static void compileBundle() throws Exception {
        Compilation compilation = compile(source("Kind", "public enum Kind { SERVER, HOST }"), bundle("""
                    static TestMessages testMessages() {
                        return TestMessagesImpl.INSTANCE;
                    }

                    /** Plain. */
                    @Message("Save")
                    String save();

                    /** Arguments of every type. */
                    @Message("{name}: {count, plural, one {# item} other {# items}}, {big, number}, {ratio, number}, {kind, select, SERVER {server} other {host}}")
                    String all(String name, int count, long big, double ratio, Kind kind);

                    /** Nullable. */
                    @Message("Hello {name}!")
                    String nullable(@Nullable String name);

                    /** Non-null. */
                    @Message("Hello {name}!")
                    String nonNull(String name);

                    /** Rich text. */
                    @Message("Hello <b>{name}</b>, {count, number} new")
                    SafeHtml rich(String name, int count);

                    /** Eleven arguments. */
                    @Message("{a}{b}{c}{d}{e}{f}{g}{h}{i}{j}{k}")
                    String eleven(String a, String b, String c, String d, String e, String f, String g, String h, String i, String j, String k);
                """));
        assertThat(compilation).succeededWithoutWarnings();
        ClassLoader loader = GeneratedClassLoader.forCompilation(compilation);
        messages = loader.loadClass("test.TestMessagesImpl").getField("INSTANCE").get(null);
        kind = loader.loadClass("test.Kind");
    }

    @AfterEach
    void reset() {
        Catalog.reset();
    }

    @Test
    void formatsPlainText() throws Exception {
        assertEquals("Save", call("save"));
    }

    @Test
    void formatsArgumentsOfEveryType() throws Exception {
        Object host = kind.getEnumConstants()[1];

        assertEquals("Joe: 2 items, 1,234,567,890,123, 0.5, host",
                call("all", "Joe", 2, 1234567890123L, 0.5, host));
        assertEquals("Joe: 1 item, 1, 1, server",
                call("all", "Joe", 1, 1L, 1.0, kind.getEnumConstants()[0]));
    }

    @Test
    void mapsNullTextToEmpty() throws Exception {
        assertEquals("Hello !", call("nullable", (Object) null));
        assertEquals("Hello !", call("nonNull", (Object) null));
    }

    @Test
    void escapesStringArgumentsOfRichTextMessages() throws Exception {
        SafeHtml html = (SafeHtml) call("rich", "<i>Joe</i>", 3);

        assertEquals("Hello <b>&lt;i&gt;Joe&lt;/i&gt;</b>, 3 new", html.asString());
    }

    @Test
    void passesMoreThanTenArguments() throws Exception {
        assertEquals("abcdefghijk", call("eleven", "a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k"));
    }

    @Test
    void usesTheNamespacedKeyForTranslations() throws Exception {
        Catalog.install("de", List.of(new Translations("de", Map.of("app.TestMessages.save", "Speichern"))));

        assertEquals("Speichern", call("save"));
    }

    @Test
    void worksThroughTheStaticAccessor() throws Exception {
        Object instance = messages.getClass().getInterfaces()[0].getMethod("testMessages").invoke(null);

        assertEquals(messages, instance);
    }

    private static Object call(String name, Object... args) throws Exception {
        for (Method method : messages.getClass().getMethods()) {
            if (method.getName().equals(name)) {
                return method.invoke(messages, args);
            }
        }
        throw new NoSuchMethodException(name);
    }
}
