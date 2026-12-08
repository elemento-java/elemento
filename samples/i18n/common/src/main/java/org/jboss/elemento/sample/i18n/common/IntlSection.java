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
import org.jboss.elemento.i18n.I18n;
import org.jboss.elemento.intl.DefaultLocale;

import elemental2.core.JsDate;
import elemental2.dom.HTMLElement;

import static org.jboss.elemento.Elements.h;
import static org.jboss.elemento.Elements.section;
import static org.jboss.elemento.Elements.table;
import static org.jboss.elemento.Elements.tbody;
import static org.jboss.elemento.intl.DateTimeFormat.dateTimeFormat;
import static org.jboss.elemento.intl.DateTimeFormatOptions.dateTimeFormatOptions;
import static org.jboss.elemento.intl.Format.currency;
import static org.jboss.elemento.intl.Format.full;
import static org.jboss.elemento.intl.NumberFormat.numberFormat;
import static org.jboss.elemento.intl.NumberFormatOptions.numberFormatOptions;
import static org.jboss.elemento.sample.i18n.common.AppMessages.appMessages;
import static org.jboss.elemento.sample.i18n.common.Application.row;

/**
 * Formats numbers and dates with elemento-intl, without passing a locale. They use the default locale, which
 * {@code I18n.load()} sets to the effective locale: {@code de-CH} shows German texts with Swiss numbers.
 */
class IntlSection implements IsElement<HTMLElement> {

    private final HTMLElement root;

    IntlSection() {
        JsDate date = new JsDate(2026, 11, 24);
        root = section()
                .add(h(2, appMessages().intl()))
                .add(table().css("status").add(tbody()
                        .add(row("numberFormat().format(1234567.891)", numberFormat().format(1234567.891)))
                        .add(row("numberFormat(currency EUR).format(1234.5)",
                                numberFormat(numberFormatOptions().style(currency).currency("EUR")).format(1234.5)))
                        .add(row("dateTimeFormat(dateStyle full).format(2026-12-24)",
                                dateTimeFormat(dateTimeFormatOptions().dateStyle(full)).format(date)))
                        .add(row("DefaultLocale.set(I18n.locale())", setLocale()))
                        .add(row("DefaultLocale.set(\"de_AT\")", setMalformed()))))
                .element();
    }

    /** Sets the default locale as {@code Intl.Locale}, which must keep the full tag. */
    private static String setLocale() {
        DefaultLocale.set(I18n.locale());
        return DefaultLocale.get().orElse("");
    }

    /** A malformed tag must throw an IllegalArgumentException and keep the previous default locale. */
    private static String setMalformed() {
        String previous = DefaultLocale.get().orElse("");
        try {
            DefaultLocale.set("de_AT");
            return "no exception: " + DefaultLocale.get().orElse("");
        } catch (IllegalArgumentException e) {
            return "IllegalArgumentException, default locale still " + DefaultLocale.get().orElse("")
                    + (previous.equals(DefaultLocale.get().orElse("")) ? "" : " (changed!)");
        }
    }

    @Override
    public HTMLElement element() {
        return root;
    }
}
