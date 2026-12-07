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

/**
 * The plural categories returned by {@link PluralRules#select(double)}. Which categories are used depends on the locale and the
 * {@link PluralType}. {@link #other} is used by all locales.
 *
 * @see <a href="https://cldr.unicode.org/index/cldr-spec/plural-rules">https://cldr.unicode.org/index/cldr-spec/plural-rules</a>
 */
public enum PluralCategory {

    zero("zero"),
    one("one"),
    two("two"),
    few("few"),
    many("many"),
    other("other"),
    ;

    /**
     * Returns the plural category for the given value. Falls back to {@link #other} if the value is <code>null</code> or
     * unknown, since {@link #other} is the catch-all category supported by every locale.
     */
    public static PluralCategory of(String value) {
        if (value != null) {
            for (PluralCategory category : values()) {
                if (category.value.equals(value)) {
                    return category;
                }
            }
        }
        return other;
    }

    public final String value;

    PluralCategory(String value) {
        this.value = value;
    }
}
