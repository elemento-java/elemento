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

import java.util.List;

import org.jboss.elemento.HTMLContainerBuilder;
import org.jboss.elemento.IsElement;
import org.jboss.elemento.i18n.I18n;
import org.jboss.elemento.i18n.LoadResult;
import org.jboss.elemento.intl.DefaultLocale;

import elemental2.dom.HTMLElement;
import elemental2.dom.HTMLUListElement;

import static elemental2.core.Global.encodeURIComponent;
import static elemental2.dom.DomGlobal.document;
import static org.jboss.elemento.Elements.a;
import static org.jboss.elemento.Elements.code;
import static org.jboss.elemento.Elements.div;
import static org.jboss.elemento.Elements.h;
import static org.jboss.elemento.Elements.header;
import static org.jboss.elemento.Elements.li;
import static org.jboss.elemento.Elements.nav;
import static org.jboss.elemento.Elements.p;
import static org.jboss.elemento.Elements.section;
import static org.jboss.elemento.Elements.table;
import static org.jboss.elemento.Elements.tbody;
import static org.jboss.elemento.Elements.td;
import static org.jboss.elemento.Elements.th;
import static org.jboss.elemento.Elements.tr;
import static org.jboss.elemento.Elements.ul;
import static org.jboss.elemento.sample.i18n.common.AppMessages.appMessages;

/** The sample page: locale switcher, status, messages, library messages and numbers and dates. */
class Application implements IsElement<HTMLElement> {

    /** The locales of the switcher, including malformed and unsupported ones. Each link reloads the page. */
    private static final List<String> LOCALES = List.of("en", "de", "de-AT", "de-CH", "fr", "de_AT", "!!", "");

    private final HTMLElement root;

    Application(String runtime, String requested, LoadResult result) {
        AppMessages messages = appMessages();
        root = div().css("application")
                .add(header()
                        .add(h(1, messages.title()))
                        .add(p().text(messages.intro(runtime))))
                .add(navigation(messages))
                .add(status(messages, requested, result))
                .add(new ShowcaseSection())
                .add(new IntlSection())
                .element();
    }

    private static HTMLElement navigation(AppMessages messages) {
        String locale = I18n.languageTag();
        HTMLContainerBuilder<HTMLUListElement> locales = ul().css("links");
        for (String tag : LOCALES) {
            locales.add(li().add(a("?locale=" + encodeURIComponent(tag)).add(code(tag.isEmpty() ? "\"\"" : tag))));
        }
        return nav()
                .add(h(2, messages.locales()))
                .add(locales)
                .add(h(2, messages.testModes()))
                .add(ul().css("links")
                        .add(li().add(a("?locale=" + locale + "&fail").text(messages.failMode())))
                        .add(li().add(a("?locale=" + locale + "&test=hostile").text(messages.hostileMode())))
                        .add(li().add(a("?locale=" + locale + "&noglobals").text(messages.noGlobalsMode()))))
                .element();
    }

    private static HTMLElement status(AppMessages messages, String requested, LoadResult result) {
        HTMLElement section = section()
                .add(h(2, messages.status()))
                .add(table().css("status").add(tbody()
                        .add(row(messages.requestedLocale(), requested == null ? messages.none() : "\"" + requested + "\""))
                        .add(row(messages.effectiveLocale(), I18n.languageTag()))
                        .add(row(messages.loadedCatalogs(), result.catalogLocales().isEmpty()
                                ? messages.none()
                                : String.join(", ", result.catalogLocales())))
                        .add(row("<html lang>", document.documentElement.getAttribute("lang")))
                        .add(row("DefaultLocale.get()", DefaultLocale.get().orElse(messages.none())))))
                .element();
        result.failure().ifPresent(failure -> section.insertBefore(div().css("banner", "failure")
                .text(messages.loadFailed(failure)).element(), section.firstChild));
        return section;
    }

    static HTMLElement row(String label, String value) {
        return tr().add(th().text(label)).add(td().text(value)).element();
    }

    @Override
    public HTMLElement element() {
        return root;
    }
}
