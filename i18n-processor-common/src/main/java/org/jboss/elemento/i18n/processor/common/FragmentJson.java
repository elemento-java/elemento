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

import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

/** Reads and writes {@link Fragment}s as JSON. */
public final class FragmentJson {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private FragmentJson() {
    }

    /** Writes the fragment as pretty-printed JSON, without HTML escaping. */
    public static String write(Fragment fragment) {
        JsonObject root = new JsonObject();
        root.addProperty("namespace", fragment.namespace());
        root.addProperty("bundle", fragment.bundle());
        JsonObject messages = new JsonObject();
        for (FragmentMessage message : fragment.messages()) {
            JsonObject entry = new JsonObject();
            entry.addProperty("text", message.text());
            entry.addProperty("description", message.description());
            JsonArray arguments = new JsonArray();
            message.arguments().forEach(arguments::add);
            entry.add("arguments", arguments);
            messages.add(message.key(), entry);
        }
        root.add("messages", messages);
        return GSON.toJson(root);
    }

    /**
     * Reads a fragment.
     *
     * @param reader the JSON
     * @param source where the JSON comes from, used in error messages
     * @throws IllegalArgumentException if the JSON is malformed or doesn't have the shape of a fragment
     */
    public static Fragment read(Reader reader, String source) {
        try {
            JsonObject root = object(JsonParser.parseReader(reader), "fragment", source);
            List<FragmentMessage> messages = new ArrayList<>();
            for (Map.Entry<String, JsonElement> entry : object(root.get("messages"), "messages", source).entrySet()) {
                JsonObject message = object(entry.getValue(), entry.getKey(), source);
                JsonElement argumentsElement = message.get("arguments");
                if (argumentsElement == null || !argumentsElement.isJsonArray()) {
                    throw new IllegalArgumentException("Missing 'arguments' of '" + entry.getKey() + "' in " + source);
                }
                List<String> arguments = new ArrayList<>();
                argumentsElement.getAsJsonArray().forEach(argument -> arguments.add(argument.getAsString()));
                messages.add(new FragmentMessage(entry.getKey(), string(message, "text", source),
                        string(message, "description", source), arguments));
            }
            return new Fragment(string(root, "namespace", source), string(root, "bundle", source), messages);
        } catch (JsonParseException | IllegalStateException | UnsupportedOperationException e) {
            throw new IllegalArgumentException("Malformed fragment " + source + ": " + e.getMessage(), e);
        }
    }

    private static JsonObject object(JsonElement element, String name, String source) {
        if (element == null || !element.isJsonObject()) {
            throw new IllegalArgumentException("Expected '" + name + "' to be a JSON object in " + source);
        }
        return element.getAsJsonObject();
    }

    private static String string(JsonObject object, String name, String source) {
        JsonElement element = object.get(name);
        if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException("Missing string '" + name + "' in " + source);
        }
        return element.getAsString();
    }
}
