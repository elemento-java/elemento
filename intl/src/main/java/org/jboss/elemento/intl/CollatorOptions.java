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

import jsinterop.annotations.JsOverlay;
import jsinterop.annotations.JsProperty;
import jsinterop.annotations.JsType;
import jsinterop.base.Js;
import jsinterop.base.JsPropertyMap;

import static jsinterop.annotations.JsPackage.GLOBAL;

/**
 * Mapping for <a href="https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Global_Objects/Intl/Collator/Collator#options">collator options</a> passed to {@link Collator} constructors.
 * <p>
 * In addition to the actual mappings, this class implements the builder pattern using enums to create the options easily and in
 * a type-safe manner. Some enums are shared with other format option builders of the <code>Intl</code> module and may contain
 * more values than intended for the given method. In that case the allowed values are listed on the method. In all other cases
 * all enum values are applicable.
 * <p>
 * {@snippet class = CollatorDemo region = generalUsage}
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Global_Objects/Intl/Collator/Collator#options">https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Global_Objects/Intl/Collator/Collator#options</a>
 */
@SuppressWarnings("unused")
@JsType(isNative = true, namespace = GLOBAL)
public interface CollatorOptions {

    // @formatter:off
    @JsOverlay static CollatorOptions collatorOptions() { return Js.uncheckedCast(JsPropertyMap.of()); }
    @JsProperty void setCaseFirst(String caseFirst);
    @JsProperty void setCollation(String collation);
    @JsProperty void setIgnorePunctuation(boolean ignorePunctuation);
    @JsProperty void setLocaleMatcher(String localeMatcher);
    @JsProperty void setNumeric(boolean numeric);
    @JsProperty void setSensitivity(String sensitivity);
    @JsProperty void setUsage(String usage);
    // @formatter:on

    // ------------------------------------------------------ builder

    /** Whether upper case or lower case should sort first. */
    @JsOverlay
    default CollatorOptions caseFirst(CaseFirst caseFirst) {
        setCaseFirst(caseFirst.value);
        return this;
    }

    /**
     * Variant collations for certain locales, such as {@link Collation#phonebk} for German or {@link Collation#pinyin} for
     * Chinese. For a list of supported collation types, see {@link Intl#supportedValuesOf(Category)}.
     */
    @JsOverlay
    default CollatorOptions collation(Collation collation) {
        setCollation(collation.value);
        return this;
    }

    /** Whether punctuation should be ignored. */
    @JsOverlay
    default CollatorOptions ignorePunctuation(boolean ignorePunctuation) {
        setIgnorePunctuation(ignorePunctuation);
        return this;
    }

    /** Allowed values: {@link Matcher#lookup}, {@link Matcher#bestFit}. */
    @JsOverlay
    default CollatorOptions localeMatcher(Matcher localeMatcher) {
        setLocaleMatcher(localeMatcher.value);
        return this;
    }

    /** Whether numeric collation should be used, such that "1" &lt; "2" &lt; "10". */
    @JsOverlay
    default CollatorOptions numeric(boolean numeric) {
        setNumeric(numeric);
        return this;
    }

    @JsOverlay
    default CollatorOptions sensitivity(Sensitivity sensitivity) {
        setSensitivity(sensitivity.value);
        return this;
    }

    @JsOverlay
    default CollatorOptions usage(Usage usage) {
        setUsage(usage.value);
        return this;
    }
}
