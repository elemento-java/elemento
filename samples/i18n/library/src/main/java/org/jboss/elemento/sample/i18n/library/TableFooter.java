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
package org.jboss.elemento.sample.i18n.library;

import org.jboss.elemento.IsElement;

import elemental2.dom.HTMLElement;

import static org.jboss.elemento.Elements.div;
import static org.jboss.elemento.Elements.span;
import static org.jboss.elemento.sample.i18n.library.TableMessages.tableMessages;

/** A widget of the library: the footer of a paginated table. Its texts come from the library's own bundle. */
public class TableFooter implements IsElement<HTMLElement> {

    private final HTMLElement root;

    public TableFooter(int first, int last, int total, int selected) {
        root = div().css("table-footer")
                .add(span().text(total == 0 ? tableMessages().empty() : tableMessages().range(first, last, total)))
                .add(span().text(tableMessages().selected(selected)))
                .element();
    }

    @Override
    public HTMLElement element() {
        return root;
    }
}
