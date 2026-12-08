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
package org.jboss.elemento.i18n.processor.common;

import java.util.List;

import static java.util.Objects.requireNonNull;

/**
 * One message of a {@link Fragment}.
 *
 * @param key         the message key, {@code <namespace>.<Bundle>.<method>}
 * @param text        the English ICU message pattern
 * @param description the description for translators (the method's Javadoc without block tags)
 * @param arguments   the argument names, in parameter order
 */
public record FragmentMessage(String key, String text, String description, List<String> arguments) {

    public FragmentMessage {
        requireNonNull(key, "key must not be null");
        requireNonNull(text, "text must not be null");
        requireNonNull(description, "description must not be null");
        arguments = List.copyOf(arguments);
    }
}
