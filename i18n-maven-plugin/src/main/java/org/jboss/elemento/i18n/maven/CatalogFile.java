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
package org.jboss.elemento.i18n.maven;

import java.util.List;
import java.util.Map;

/**
 * A translation catalog {@code <locale>.json}: a flat JSON object {@code key → text}.
 *
 * @param source        where the catalog comes from, for messages
 * @param locale        the canonical language tag, taken from the file name
 * @param messages      the string entries, sorted by key
 * @param nonStringKeys the keys whose value is not a string, sorted
 */
public record CatalogFile(String source, String locale, Map<String, String> messages, List<String> nonStringKeys) {

    public CatalogFile {
        messages = Map.copyOf(messages);
        nonStringKeys = List.copyOf(nonStringKeys);
    }

    /**
     * @return whether this catalog is for an English locale. English catalogs are never incomplete: the runtime falls back
     *         to the English texts compiled into the message bundles.
     */
    public boolean isEnglish() {
        return locale.equals("en") || locale.startsWith("en-");
    }

    /**
     * @return whether this catalog is for plain {@code en}, whose texts are compiled into the message bundles. The runtime
     *         never loads it, but loads English variants such as {@code en-GB} or the pseudo-locale {@code en-XA}.
     */
    public boolean isCompiledIn() {
        return locale.equals("en");
    }
}
