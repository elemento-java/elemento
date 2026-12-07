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
 * Mapping for <a href="https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Global_Objects/Intl/PluralRules/PluralRules#options">plural rules options</a> passed to {@link PluralRules}
 * constructors.
 * <p>
 * In addition to the actual mappings, this class implements the builder pattern using enums to create the options easily and in
 * a type-safe manner. Some enums are shared with other format option builders of the <code>Intl</code> module and may contain
 * more values than intended for the given method. In that case the allowed values are listed on the method. In all other cases
 * all enum values are applicable.
 * <p>
 * {@snippet class = PluralRulesDemo region = generalUsage}
 *
 * @see <a href="https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Global_Objects/Intl/PluralRules/PluralRules#options">https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Global_Objects/Intl/PluralRules/PluralRules#options</a>
 */
@SuppressWarnings("unused")
@JsType(isNative = true, namespace = GLOBAL)
public interface PluralRulesOptions {

    // @formatter:off
    @JsOverlay static PluralRulesOptions pluralRulesOptions() { return Js.uncheckedCast(JsPropertyMap.of()); }
    @JsProperty void setLocaleMatcher(String localeMatcher);
    @JsProperty void setMaximumFractionDigits(double digits);
    @JsProperty void setMaximumSignificantDigits(double digits);
    @JsProperty void setMinimumFractionDigits(double digits);
    @JsProperty void setMinimumIntegerDigits(double digits);
    @JsProperty void setMinimumSignificantDigits(double digits);
    @JsProperty void setRoundingIncrement(double increment);
    @JsProperty void setRoundingMode(String mode);
    @JsProperty void setRoundingPriority(String priority);
    @JsProperty void setTrailingZeroDisplay(String display);
    @JsProperty void setType(String type);
    // @formatter:on

    // ------------------------------------------------------ builder

    /** Allowed values: {@link Matcher#lookup}, {@link Matcher#bestFit}. */
    @JsOverlay
    default PluralRulesOptions localeMatcher(Matcher localeMatcher) {
        setLocaleMatcher(localeMatcher.value);
        return this;
    }

    @JsOverlay
    default PluralRulesOptions maximumFractionDigits(int digits) {
        setMaximumFractionDigits(digits);
        return this;
    }

    @JsOverlay
    default PluralRulesOptions maximumSignificantDigits(int digits) {
        setMaximumSignificantDigits(digits);
        return this;
    }

    @JsOverlay
    default PluralRulesOptions minimumFractionDigits(int digits) {
        setMinimumFractionDigits(digits);
        return this;
    }

    @JsOverlay
    default PluralRulesOptions minimumIntegerDigits(int digits) {
        setMinimumIntegerDigits(digits);
        return this;
    }

    @JsOverlay
    default PluralRulesOptions minimumSignificantDigits(int digits) {
        setMinimumSignificantDigits(digits);
        return this;
    }

    @JsOverlay
    default PluralRulesOptions roundingIncrement(int increment) {
        setRoundingIncrement(increment);
        return this;
    }

    /**
     * Allowed values: {@link Rounding#ceil}, {@link Rounding#floor}, {@link Rounding#expand}, {@link Rounding#trunc},
     * {@link Rounding#halfCeil}, {@link Rounding#halfFloor}, {@link Rounding#halfExpand}, {@link Rounding#halfTrunc},
     * {@link Rounding#halfEven}.
     */
    @JsOverlay
    default PluralRulesOptions roundingMode(Rounding mode) {
        setRoundingMode(mode.value);
        return this;
    }

    /** Allowed values: {@link Rounding#auto}, {@link Rounding#morePrecision}, {@link Rounding#lessPrecision}. */
    @JsOverlay
    default PluralRulesOptions roundingPriority(Rounding priority) {
        setRoundingPriority(priority.value);
        return this;
    }

    /** Allowed values: {@link When#auto}, {@link When#stripIfInteger}. */
    @JsOverlay
    default PluralRulesOptions trailingZeroDisplay(When display) {
        setTrailingZeroDisplay(display.value);
        return this;
    }

    @JsOverlay
    default PluralRulesOptions type(PluralType type) {
        setType(type.value);
        return this;
    }
}
