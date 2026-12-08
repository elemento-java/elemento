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

import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Path;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;

import org.jboss.elemento.i18n.processor.common.Fragment;
import org.jboss.elemento.i18n.processor.common.FragmentJson;
import org.jboss.elemento.i18n.processor.common.FragmentMessage;

/** The English messages of all fragments ({@code META-INF/elemento-i18n/<namespace>.<Bundle>.json}) on a classpath. */
public final class Fragments {

    /**
     * Loads the fragments of the given roots.
     *
     * @param roots directories and jars, in classpath order
     * @throws I18nBuildException if a fragment is malformed, or if two fragments declare the same namespace and bundle
     */
    public static Fragments load(List<Path> roots) throws IOException {
        Map<String, String> sources = new HashMap<>();
        SortedMap<String, FragmentMessage> messages = new TreeMap<>();
        for (JsonResource resource : ClasspathResources.find(roots, Fragment.DIRECTORY)) {
            Fragment fragment = read(resource);
            String bundle = fragment.namespace() + "." + fragment.bundle();
            String previous = sources.putIfAbsent(bundle, resource.source());
            if (previous != null) {
                throw new I18nBuildException("Duplicate message bundle " + bundle + ": declared in " + previous
                        + " and in " + resource.source() + ". Bundles with the same namespace and name share their "
                        + "message keys; rename one of them or give it another namespace.");
            }
            fragment.messages().forEach(message -> messages.put(message.key(), message));
        }
        return new Fragments(messages);
    }

    private static Fragment read(JsonResource resource) {
        try {
            return FragmentJson.read(new StringReader(resource.content()), resource.source());
        } catch (IllegalArgumentException e) {
            throw new I18nBuildException(e.getMessage(), e);
        }
    }

    /** @return the namespace of a key {@code <namespace>.<Bundle>.<method>} */
    static String namespace(String key) {
        int dot = key.indexOf('.');
        return dot == -1 ? key : key.substring(0, dot);
    }

    private final SortedMap<String, FragmentMessage> messages;

    private Fragments(SortedMap<String, FragmentMessage> messages) {
        this.messages = Collections.unmodifiableSortedMap(messages);
    }

    /** @return all messages, sorted by key */
    public SortedMap<String, FragmentMessage> messages() {
        return messages;
    }

    /**
     * @param namespaces the namespaces to include; empty means all
     * @return the messages of the given namespaces, sorted by key
     */
    public SortedMap<String, FragmentMessage> messages(Set<String> namespaces) {
        if (namespaces.isEmpty()) {
            return messages;
        }
        SortedMap<String, FragmentMessage> filtered = new TreeMap<>();
        messages.forEach((key, message) -> {
            if (namespaces.contains(namespace(key))) {
                filtered.put(key, message);
            }
        });
        return Collections.unmodifiableSortedMap(filtered);
    }

    /**
     * @param namespaces the namespaces to include; empty means all
     * @return the English catalog {@code key → text} of the given namespaces, sorted by key
     */
    public SortedMap<String, String> english(Set<String> namespaces) {
        SortedMap<String, String> english = new TreeMap<>();
        messages(namespaces).forEach((key, message) -> english.put(key, message.text()));
        return english;
    }
}
