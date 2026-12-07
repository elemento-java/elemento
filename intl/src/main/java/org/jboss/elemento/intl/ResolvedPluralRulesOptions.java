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
package org.jboss.elemento.intl;

import elemental2.core.JsArray;
import jsinterop.annotations.JsOverlay;
import jsinterop.annotations.JsProperty;
import jsinterop.annotations.JsType;

import static jsinterop.annotations.JsPackage.GLOBAL;

/**
 * Mapping for the <a href="https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Global_Objects/Intl/PluralRules/resolvedOptions">resolved options</a> returned by
 * {@link PluralRules#resolvedOptions()}.
 * <p>
 * The fraction and significant digits are only present if they are relevant for the resolved rounding configuration. In that
 * case the related getters return <code>null</code>.
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Global_Objects/Intl/PluralRules/resolvedOptions">https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Global_Objects/Intl/PluralRules/resolvedOptions</a>
 */
@SuppressWarnings("unused")
@JsType(isNative = true, namespace = GLOBAL)
public interface ResolvedPluralRulesOptions {

    // @formatter:off
    @JsProperty String getLocale();
    @JsProperty JsArray<String> getPluralCategories();
    @JsProperty String getType();
    @JsProperty int getMinimumIntegerDigits();
    @JsProperty Double getMinimumFractionDigits();
    @JsProperty Double getMaximumFractionDigits();
    @JsProperty Double getMinimumSignificantDigits();
    @JsProperty Double getMaximumSignificantDigits();
    @JsProperty int getRoundingIncrement();
    @JsProperty String getRoundingMode();
    @JsProperty String getRoundingPriority();
    @JsProperty String getTrailingZeroDisplay();
    // @formatter:on

    /** Returns the plural categories used by the locale as typed enum constants. */
    @JsOverlay
    default PluralCategory[] pluralCategories() {
        JsArray<String> categories = getPluralCategories();
        PluralCategory[] result = new PluralCategory[categories.length];
        for (int i = 0; i < categories.length; i++) {
            result[i] = PluralCategory.of(categories.getAt(i));
        }
        return result;
    }
}
