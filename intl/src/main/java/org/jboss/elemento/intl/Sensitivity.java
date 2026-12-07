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

/** Specifies which differences in strings lead to non-zero results when comparing them using a {@link Collator}. */
public enum Sensitivity {

    /** Only strings that differ in base letters compare as unequal. Examples: a ≠ b, a = á, a = A. */
    base("base"),

    /** Only strings that differ in base letters or accents compare as unequal. Examples: a ≠ b, a ≠ á, a = A. */
    accent("accent"),

    /** Only strings that differ in base letters or case compare as unequal. Examples: a ≠ b, a = á, a ≠ A. */
    case_("case"),

    /** Strings that differ in base letters, accents, or case compare as unequal. Examples: a ≠ b, a ≠ á, a ≠ A. */
    variant("variant"),
    ;

    public final String value;

    Sensitivity(String value) {
        this.value = value;
    }
}
