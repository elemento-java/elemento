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

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.StandardLocation;
import javax.tools.ToolProvider;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.google.testing.compile.Compilation;
import com.google.testing.compile.JavaFileObjects;

import static com.google.testing.compile.CompilationSubject.assertThat;
import static org.jboss.elemento.i18n.processor.Sources.bundle;
import static org.jboss.elemento.i18n.processor.Sources.compile;
import static org.jboss.elemento.i18n.processor.Sources.source;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MessageBundleProcessorTest {

    private static final String SAVE = """
                /** Label of the save button. */
                @Message("Save")
                String save();
            """;

    // ------------------------------------------------------ generated files

    @Test
    void generatesImplementationAndFragment() throws IOException {
        Compilation compilation = compile(bundle(SAVE));

        assertThat(compilation).succeededWithoutWarnings();
        assertThat(compilation).generatedSourceFile("test.TestMessagesImpl");
        String fragment = fragment(compilation).orElseThrow().getCharContent(true).toString();
        assertTrue(fragment.contains("\"namespace\": \"app\""));
        assertTrue(fragment.contains("\"bundle\": \"TestMessages\""));
        assertTrue(fragment.contains("\"app.TestMessages.save\""));
        assertTrue(fragment.contains("\"description\": \"Label of the save button.\""));
    }

    @Test
    void stripsBlockTagsFromTheDescription() throws IOException {
        Compilation compilation = compile(bundle("""
                    /**
                     * Greets a user.
                     * Shown on the start page.
                     *
                     * @param name the user's name
                     * @return the greeting
                     */
                    @Message("Hello {name}")
                    String hello(String name);
                """));

        assertThat(compilation).succeeded();
        String fragment = fragment(compilation).orElseThrow().getCharContent(true).toString();
        assertTrue(fragment.contains("\"description\": \"Greets a user.\\nShown on the start page.\""), fragment);
    }

    @Test
    void ignoresDefaultAndStaticMethods() {
        Compilation compilation = compile(bundle(SAVE + """
                    static TestMessages testMessages() {
                        return TestMessagesImpl.INSTANCE;
                    }

                    default String saveAll() {
                        return save() + "!";
                    }
                """));

        assertThat(compilation).succeededWithoutWarnings();
    }

    @Test
    void generatesNothingForInvalidBundles(@TempDir Path output) throws IOException {
        // compile-testing hides generated files of failed compilations, so use plain javac with real directories
        Path sources = Files.createDirectories(output.resolve("src/test"));
        Files.writeString(sources.resolve("TestMessages.java"), Sources.IMPORTS
                + "@MessageBundle(namespace = \"app\")\npublic interface TestMessages {\n" + SAVE
                + "    @Message(\"Delete\")\n    String delete();\n}\n");
        Path generated = Files.createDirectories(output.resolve("generated"));
        Path classes = Files.createDirectories(output.resolve("classes"));
        JavaCompiler javac = ToolProvider.getSystemJavaCompiler();

        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();

        try (StandardJavaFileManager files = javac.getStandardFileManager(null, null, null)) {
            JavaCompiler.CompilationTask task = javac.getTask(null, files, diagnostics,
                    List.of("-proc:only", "-s", generated.toString(), "-d", classes.toString(),
                            "-classpath", System.getProperty("java.class.path")),
                    null, files.getJavaFileObjects(sources.resolve("TestMessages.java")));
            task.setProcessors(List.of(new MessageBundleProcessor()));

            assertFalse(task.call());
        }
        assertEquals(List.of("Javadoc"), diagnostics.getDiagnostics().stream()
                .filter(diagnostic -> diagnostic.getKind() == Diagnostic.Kind.ERROR)
                .map(diagnostic -> diagnostic.getMessage(null).contains("Javadoc") ? "Javadoc" : diagnostic.getMessage(null))
                .toList());
        try (Stream<Path> paths = Stream.concat(Files.walk(generated), Files.walk(classes))) {
            assertTrue(paths.noneMatch(Files::isRegularFile));
        }
    }

    // ------------------------------------------------------ bundle rules

    @Test
    void rejectsClasses() {
        assertError(compile(source("TestMessages", "@MessageBundle(namespace = \"app\")\npublic abstract class TestMessages {}")),
                "@MessageBundle can only be applied to interfaces");
    }

    @Test
    void rejectsNestedInterfaces() {
        assertError(compile(source("Outer", "public class Outer {\n@MessageBundle(namespace = \"app\")\npublic interface TestMessages {}\n}")),
                "top-level");
    }

    @Test
    void rejectsSuperInterfaces() {
        assertError(compile(source("TestMessages", "@MessageBundle(namespace = \"app\")\npublic interface TestMessages extends Runnable {}")),
                "must not extend other interfaces");
    }

    @Test
    void rejectsInvalidNamespaces() {
        assertError(compile(source("TestMessages", "@MessageBundle(namespace = \"My-App\")\npublic interface TestMessages {}")),
                "Invalid namespace 'My-App'");
    }

    // ------------------------------------------------------ method rules

    @Test
    void rejectsAbstractMethodsWithoutMessage() {
        assertError(compile(bundle("/** Doc. */\nString save();")), "must be annotated with @Message");
    }

    @Test
    void rejectsMissingJavadoc() {
        assertError(compile(bundle("@Message(\"Save\")\nString save();")), "Javadoc");
    }

    @Test
    void rejectsMessageOnDefaultMethods() {
        assertError(compile(bundle(SAVE + """
                    /** Greeting. */
                    @Message("Hello")
                    default String hello() {
                        return "Hello";
                    }
                """)), "@Message is not allowed on default or static methods");
    }

    @Test
    void rejectsMessageOnStaticMethods() {
        assertError(compile(bundle(SAVE + """
                    /** Greeting. */
                    @Message("Hello")
                    static String hello() {
                        return "Hello";
                    }
                """)), "@Message is not allowed on default or static methods");
    }

    @Test
    void rejectsParameterNamesUsedByGeneratedCode() {
        assertError(compile(bundle("/** Doc. */\n@Message(\"{Map} items\")\nString items(int Map);")),
                "Parameter name 'Map' is reserved");
    }

    @Test
    void rejectsBundlesWithTheSameNamespaceAndName() {
        JavaFileObject other = JavaFileObjects.forSourceString("other.TestMessages",
                Sources.IMPORTS.replace("package test;", "package other;")
                        + "@MessageBundle(namespace = \"app\")\npublic interface TestMessages {\n" + SAVE + "\n}");

        Compilation compilation = compile(bundle(SAVE), other);

        assertError(compilation, "Duplicate message bundle app.TestMessages");
    }

    @Test
    void writesFragmentAsUtf8() throws IOException {
        Compilation compilation = compile(bundle("""
                    /** Greeting with umlauts. */
                    @Message("Grüße, {name} \u2603")
                    String greet(String name);
                """));

        assertThat(compilation).succeeded();
        try (InputStream in = fragment(compilation).orElseThrow().openInputStream()) {
            assertTrue(new String(in.readAllBytes(), StandardCharsets.UTF_8).contains("Grüße, {name} \u2603"));
        }
    }

    @Test
    void warnsAboutDateArgumentsWithoutStyle() {
        Compilation compilation = compile(bundle("""
                    /** Last login. */
                    @Message("Last login: {when, date}")
                    String lastLogin(long when);
                """));

        assertThat(compilation).succeeded();
        assertThat(compilation).hadWarningContaining("app.TestMessages.lastLogin: Argument 'when' has no date style");
    }

    @Test
    void rejectsOverloadedMessages() {
        assertError(compile(bundle(SAVE + """
                    /** Save with a name. */
                    @Message("Save {name}")
                    String save(String name);
                """)), "overloaded");
    }

    @Test
    void rejectsUnsupportedParameterTypes() {
        assertError(compile(bundle("/** Doc. */\n@Message(\"{n, number}\")\nString m(float n);")), "Unsupported parameter type");
        assertError(compile(bundle("/** Doc. */\n@Message(\"{n, number}\")\nString m(Integer n);")), "Unsupported parameter type");
        assertError(compile(bundle("/** Doc. */\n@Message(\"{n}\")\nString m(String... n);")), "Unsupported parameter type");
    }

    @Test
    void rejectsUnsupportedReturnTypes() {
        assertError(compile(bundle("/** Doc. */\n@Message(\"Save\")\nint save();")), "Unsupported return type");
    }

    @Test
    void rejectsGenericMethods() {
        assertError(compile(bundle("/** Doc. */\n@Message(\"Save\")\n<T> String save();")), "type parameters");
    }

    // ------------------------------------------------------ message rules (delegated to MessageValidator)

    @Test
    void rejectsIcuSyntaxErrors() {
        assertError(compile(bundle("/** Doc. */\n@Message(\"{count, plural, one {\")\nString m(int count);")), "syntax");
    }

    @Test
    void rejectsUnknownAndUnusedArguments() {
        assertError(compile(bundle("/** Doc. */\n@Message(\"Hello {nam}\")\nString m(String name);")), "Unknown argument 'nam'");
        assertError(compile(bundle("/** Doc. */\n@Message(\"Hello {nam}\")\nString m(String name);")), "Unused parameter 'name'");
    }

    @Test
    void rejectsNumberedArguments() {
        assertError(compile(bundle("/** Doc. */\n@Message(\"Hello {0}\")\nString m();")), "numbered");
    }

    @Test
    void rejectsTheApostropheTrap() {
        assertError(compile(bundle("/** Doc. */\n@Message(\"Delete '{name}'?\")\nString m(String name);")), "apostrophe");
    }

    @Test
    void rejectsArgumentTypesIntlMessageFormatDoesNotSupport() {
        assertError(compile(bundle("/** Doc. */\n@Message(\"{n, choice, 0#none|1#one}\")\nString m(int n);")), "choice");
        assertError(compile(bundle("/** Doc. */\n@Message(\"{n, spellout}\")\nString m(int n);")), "spellout");
    }

    @Test
    void rejectsSelectOnStringsInRichTextMessages() {
        assertError(compile(bundle("/** Doc. */\n@Message(\"{kind, select, a {<b>A</b>} other {B}}\")\nSafeHtml m(String kind);")),
                "select on String parameter 'kind'");
    }

    @Test
    void acceptsSelectOnStringsInPlainTextAndOnEnumsInRichText() {
        Compilation compilation = compile(
                source("Kind", "public enum Kind { A, B }"),
                bundle("""
                            /** Plain. */
                            @Message("{kind, select, a {A} other {B}}")
                            String plain(String kind);

                            /** Rich. */
                            @Message("{kind, select, A {<b>A</b>} other {B}}")
                            SafeHtml rich(Kind kind);
                        """));

        assertThat(compilation).succeededWithoutWarnings();
    }

    // ------------------------------------------------------ helpers

    private static void assertError(Compilation compilation, String expected) {
        assertThat(compilation).failed();
        assertThat(compilation).hadErrorContaining(expected);
    }

    private static Optional<JavaFileObject> fragment(Compilation compilation) {
        return compilation.generatedFile(StandardLocation.CLASS_OUTPUT, "META-INF/elemento-i18n/app.TestMessages.json");
    }
}
