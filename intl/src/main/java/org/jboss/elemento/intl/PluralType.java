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

/** The type of plural rules used by {@link PluralRules}. */
public enum PluralType {

    /** Rules for cardinal numbers (quantities of things), e.g. "1 dog", "2 dogs". */
    cardinal("cardinal"),

    /** Rules for ordinal numbers (ordering and ranking), e.g. "1st", "2nd", "3rd". */
    ordinal("ordinal"),
    ;

    public final String value;

    PluralType(String value) {
        this.value = value;
    }
}
