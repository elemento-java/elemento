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
package org.jboss.elemento.i18n.processor;

import java.util.ArrayList;
import java.util.List;

/** Turns the Javadoc of a message method into the description for translators. */
final class Descriptions {

    /** Returns the main description of the Javadoc: block tags such as {@code @param} are dropped, lines are trimmed. */
    static String of(String javadoc) {
        List<String> lines = new ArrayList<>();
        for (String line : javadoc.split("\\R")) {
            String trimmed = line.trim();
            if (trimmed.startsWith("@")) {
                break;
            }
            lines.add(trimmed);
        }
        return String.join("\n", lines).trim();
    }

    private Descriptions() {
    }
}
