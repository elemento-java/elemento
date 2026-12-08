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

import org.jboss.elemento.IsElement;
import org.jboss.elemento.sample.i18n.library.TableFooter;

import elemental2.dom.HTMLElement;

import static org.jboss.elemento.Elements.code;
import static org.jboss.elemento.Elements.p;
import static org.jboss.elemento.Elements.section;
import static org.jboss.elemento.Elements.table;
import static org.jboss.elemento.Elements.tbody;
import static org.jboss.elemento.Elements.td;
import static org.jboss.elemento.Elements.th;
import static org.jboss.elemento.Elements.thead;
import static org.jboss.elemento.Elements.tr;
import static org.jboss.elemento.Elements.h;
import static org.jboss.elemento.sample.i18n.common.AppMessages.appMessages;
import static org.jboss.elemento.sample.i18n.common.ShowcaseMessages.showcaseMessages;

/** Calls every message of {@link ShowcaseMessages} and shows the result, plus the widgets of the library. */
class ShowcaseSection implements IsElement<HTMLElement> {

    /** 2025-12-08 09:45 UTC */
    private static final long LAST_LOGIN = 1765187100000L;

    private final HTMLElement root;

    ShowcaseSection() {
        AppMessages app = appMessages();
        ShowcaseMessages messages = showcaseMessages();
        root = section()
                .add(h(2, app.messages()))
                .add(table().css("showcase")
                        .add(thead().add(tr().add(th().text(app.method())).add(th().text(app.output()))))
                        .add(tbody()
                                .add(row("welcome()", messages.welcome()))
                                .add(row("greeting(\"Anna\")", messages.greeting("Anna")))
                                .add(row("signedInAs(\"anna\")", messages.signedInAs("anna")))
                                .add(row("signedInAs(null)", messages.signedInAs(null)))
                                .add(row("serverState(RUNNING)", messages.serverState(ServerState.RUNNING)))
                                .add(row("serverState(RELOAD_REQUIRED)", messages.serverState(ServerState.RELOAD_REQUIRED)))
                                .add(row("servers(0)", messages.servers(0)))
                                .add(row("servers(1)", messages.servers(1)))
                                .add(row("servers(1234)", messages.servers(1234)))
                                .add(row("finished(1)", messages.finished(1)))
                                .add(row("finished(2)", messages.finished(2)))
                                .add(row("finished(23)", messages.finished(23)))
                                .add(row("memory(0.42)", messages.memory(0.42)))
                                .add(row("downloads(1234567)", messages.downloads(1234567L)))
                                .add(row("lastLogin(" + LAST_LOGIN + "L)", messages.lastLogin(LAST_LOGIN)))
                                .add(row("unsaved()", messages.unsaved()))
                                .add(tr()
                                        .add(td().add(code("docs(\"<i>Anna</i>\")")))
                                        .add(td().html(messages.docs("<i>Anna</i>"))))
                                .add(row("summary(\"host-1\", 1, …, 3600L)", messages.summary("host-1", 1, 2, 3, 4,
                                        5, 6, 7, 8, 9, 3600L)))))
                .add(h(2, app.libraryMessages()))
                .add(new TableFooter(1, 10, 42, 3))
                .add(new TableFooter(0, 0, 0, 0))
                .add(p().css("note").text(app.libraryOverride()))
                .element();
    }

    private static HTMLElement row(String call, String output) {
        return tr().add(td().add(code(call))).add(td().text(output)).element();
    }

    @Override
    public HTMLElement element() {
        return root;
    }
}
