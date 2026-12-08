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
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.jboss.elemento.i18n.processor.common.Fragment;
import org.jboss.elemento.i18n.processor.common.FragmentJson;
import org.jboss.elemento.i18n.processor.common.FragmentMessage;

import com.google.gson.Gson;

/** Builds fragments, catalogs, directories and jars for tests. */
final class Fixtures {

    private static final Gson GSON = new Gson();

    static FragmentMessage message(String key, String text, String... arguments) {
        return new FragmentMessage(key, text, "Description of " + key, List.of(arguments));
    }

    static String fragment(String namespace, String bundle, FragmentMessage... messages) {
        return FragmentJson.write(new Fragment(namespace, bundle, List.of(messages)));
    }

    static String json(Map<String, ?> object) {
        return GSON.toJson(object);
    }

    /** Writes the files (path → content) below the directory and returns the directory. */
    static Path directory(Path directory, Map<String, String> files) throws IOException {
        for (Map.Entry<String, String> file : files.entrySet()) {
            Path path = directory.resolve(file.getKey());
            Files.createDirectories(path.getParent());
            Files.writeString(path, file.getValue(), StandardCharsets.UTF_8);
        }
        return directory;
    }

    /** Writes a jar with the entries (path → content) and returns it. */
    static Path jar(Path jar, Map<String, String> entries) throws IOException {
        Files.createDirectories(jar.getParent());
        try (OutputStream out = Files.newOutputStream(jar); ZipOutputStream zip = new ZipOutputStream(out)) {
            for (Map.Entry<String, String> entry : entries.entrySet()) {
                zip.putNextEntry(new ZipEntry(entry.getKey()));
                zip.write(entry.getValue().getBytes(StandardCharsets.UTF_8));
                zip.closeEntry();
            }
        }
        return jar;
    }

    static CatalogFile catalog(String source, String locale, Map<String, String> messages) {
        return new CatalogFile(source, locale, messages, List.of());
    }

    private Fixtures() {
    }
}
