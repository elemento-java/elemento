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

import org.jboss.elemento.i18n.Message;
import org.jboss.elemento.i18n.MessageBundle;

/** The texts of the widget library. They're translated by catalog artifacts or by the application. */
@MessageBundle(namespace = "widgets")
public interface TableMessages {

    static TableMessages tableMessages() {
        return TableMessagesImpl.INSTANCE;
    }

    /** Shown in an empty table. */
    @Message("No results found")
    String empty();

    /** The visible rows of a paginated table, e.g. "1–10 of 42". */
    @Message("{first}–{last} of {total}")
    String range(int first, int last, int total);

    /** The number of selected rows. */
    @Message("{count, plural, =0 {Nothing selected} one {# row selected} other {# rows selected}}")
    String selected(int count);
}
