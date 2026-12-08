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
package org.jboss.elemento.sample.i18n.common;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.jboss.elemento.IsElement;
import org.jboss.elemento.i18n.Catalog;
import org.jboss.elemento.i18n.I18n;
import org.jboss.elemento.i18n.Translations;

import elemental2.dom.HTMLElement;
import jsinterop.base.Js;

import static elemental2.dom.DomGlobal.setTimeout;
import static elemental2.dom.DomGlobal.window;
import static org.jboss.elemento.Elements.div;
import static org.jboss.elemento.Elements.h;
import static org.jboss.elemento.Elements.li;
import static org.jboss.elemento.Elements.p;
import static org.jboss.elemento.Elements.pre;
import static org.jboss.elemento.Elements.section;
import static org.jboss.elemento.Elements.ul;
import static org.jboss.elemento.sample.i18n.common.ShowcaseMessages.showcaseMessages;

/**
 * Installs a hostile translation of a rich-text message, formats it with a hostile argument, and checks the DOM: scripts,
 * event handlers, {@code javascript:} and {@code mailto:} links, and {@code data-*}, {@code aria-*} and {@code style}
 * attributes must be gone, while http(s) and relative links survive. The result is shown in {@code #hostile-result}.
 */
class HostileSection implements IsElement<HTMLElement> {

    private static final String KEY = "sample.ShowcaseMessages.docs";
    private static final String XSS = "elementoXss";
    private static final String NAME = "<img src=x onerror=\"window." + XSS + "=true\">";
    private static final String TRANSLATION = "Hi <b>{name}</b> "
            + "<img src=\"x\" onerror=\"window." + XSS + "=true\"> "
            + "<script>window." + XSS + "=true</script> "
            + "<a href=\"javascript:window." + XSS + "=true\">javascript link</a> "
            + "<a href=\"mailto:someone@example.com\">mailto link</a> "
            + "<span data-test=\"x\" aria-label=\"y\" style=\"color:red\" onclick=\"window." + XSS + "=true\">attributes</span> "
            + "<a href=\"https://example.com/\">https link</a> "
            + "<a href=\"/relative/path\">relative link</a>";
    private static final int ASYNC_CHECK_DELAY = 500;

    private final HTMLElement root;

    HostileSection() {
        String locale = I18n.languageTag();
        Catalog.install(locale, List.of(new Translations(locale, Map.of(KEY, TRANSLATION))));
        HTMLElement output = div().css("hostile-output").html(showcaseMessages().docs(NAME)).element();

        List<String> failures = check(output);
        HTMLElement checks = ul().element();
        HTMLElement result = div().id("hostile-result").element();
        show(checks, result, failures);
        root = section()
                .add(h(1, "Hostile translations"))
                .add(p().text("Translation of " + KEY + ":"))
                .add(pre().text(TRANSLATION))
                .add(p().text("Argument name: " + NAME))
                .add(p().text("Rendered:"))
                .add(output)
                .add(p().text("Sanitized HTML:"))
                .add(pre().text(output.innerHTML))
                .add(checks)
                .add(result)
                .element();

        // an image's onerror would fire asynchronously
        setTimeout(ignore -> {
            if (Js.asPropertyMap(window).has(XSS)) {
                List<String> late = new ArrayList<>(failures);
                late.add("a script ran: window." + XSS + " is set");
                show(checks, result, late);
            }
        }, ASYNC_CHECK_DELAY);
    }

    private static List<String> check(HTMLElement output) {
        List<String> failures = new ArrayList<>();
        absent(output, "img", failures);
        absent(output, "script", failures);
        absent(output, "[onerror], [onclick]", failures);
        absent(output, "[data-test], [aria-label], [style]", failures);
        absent(output, "a[href^='javascript:'], a[href^='mailto:']", failures);
        present(output, "a[href='https://example.com/']", failures);
        present(output, "a[href='/relative/path']", failures);
        HTMLElement name = (HTMLElement) output.querySelector("b");
        if (name == null || !NAME.equals(name.textContent)) {
            failures.add("the argument must be shown as escaped text in <b>");
        }
        return failures;
    }

    private static void absent(HTMLElement output, String selector, List<String> failures) {
        if (output.querySelector(selector) != null) {
            failures.add("found " + selector);
        }
    }

    private static void present(HTMLElement output, String selector, List<String> failures) {
        if (output.querySelector(selector) == null) {
            failures.add("missing " + selector);
        }
    }

    private static void show(HTMLElement checks, HTMLElement result, List<String> failures) {
        checks.textContent = "";
        for (String failure : failures) {
            checks.appendChild(li().text("✗ " + failure).element());
        }
        result.className = failures.isEmpty() ? "banner pass" : "banner failure";
        result.textContent = failures.isEmpty() ? "PASS: everything hostile was removed" : "FAIL";
    }

    @Override
    public HTMLElement element() {
        return root;
    }
}
