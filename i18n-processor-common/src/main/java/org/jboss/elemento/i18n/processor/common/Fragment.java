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
 * The English messages of one message bundle, as written by the annotation processor to
 * {@code META-INF/elemento-i18n/<namespace>.<Bundle>.json}.
 *
 * @param namespace the namespace of the bundle
 * @param bundle    the simple name of the bundle interface
 * @param messages  the messages, in declaration order
 */
public record Fragment(String namespace, String bundle, List<FragmentMessage> messages) {

    /** The directory of fragments in jars and class output. Fixed for every library and application. */
    public static final String DIRECTORY = "META-INF/elemento-i18n";

    /** Returns the resource path of the fragment of the given bundle. */
    public static String path(String namespace, String bundle) {
        return DIRECTORY + "/" + namespace + "." + bundle + ".json";
    }

    /** Returns the message key {@code <namespace>.<Bundle>.<method>}. */
    public static String key(String namespace, String bundle, String method) {
        return namespace + "." + bundle + "." + method;
    }

    public Fragment {
        requireNonNull(namespace, "namespace must not be null");
        requireNonNull(bundle, "bundle must not be null");
        messages = List.copyOf(messages);
    }

    /** Returns the resource path of this fragment. */
    public String path() {
        return path(namespace, bundle);
    }
}
