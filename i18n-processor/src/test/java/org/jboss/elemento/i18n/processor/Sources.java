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

import javax.tools.JavaFileObject;

import com.google.testing.compile.Compilation;
import com.google.testing.compile.JavaFileObjects;

import static com.google.testing.compile.Compiler.javac;

/** Builds test sources for message bundles and compiles them with the processor. */
final class Sources {

    static final String IMPORTS = """
            package test;

            import org.gwtproject.safehtml.shared.SafeHtml;
            import org.jboss.elemento.i18n.Message;
            import org.jboss.elemento.i18n.MessageBundle;
            import org.jspecify.annotations.Nullable;

            """;

    /** A bundle interface {@code test.TestMessages} in namespace {@code app} with the given body. */
    static JavaFileObject bundle(String body) {
        return source("TestMessages", "@MessageBundle(namespace = \"app\")\npublic interface TestMessages {\n" + body + "\n}");
    }

    static JavaFileObject source(String simpleName, String code) {
        return JavaFileObjects.forSourceString("test." + simpleName, IMPORTS + code);
    }

    static Compilation compile(JavaFileObject... sources) {
        return javac().withProcessors(new MessageBundleProcessor()).compile(sources);
    }

    private Sources() {
    }
}
