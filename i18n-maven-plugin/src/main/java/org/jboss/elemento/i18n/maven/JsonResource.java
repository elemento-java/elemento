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

/**
 * A JSON file found in a directory or a jar.
 *
 * @param source  where the file comes from, for messages (a file path, or {@code <jar>!/<entry>})
 * @param name    the file name, e.g. {@code de.json} or {@code de.arb}
 * @param content the content, decoded as UTF-8
 */
public record JsonResource(String source, String name, String content) {

    /** @return the file name without its extension, e.g. {@code de} for {@code de.json} */
    public String baseName() {
        int dot = name.lastIndexOf('.');
        return dot == -1 ? name : name.substring(0, dot);
    }

    /** @return whether this is an ARB file ({@code *.arb}) */
    public boolean isArb() {
        return ClasspathResources.hasExtension(name, ClasspathResources.ARB);
    }
}
