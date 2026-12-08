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

import java.io.StringReader;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FragmentJsonTest {

    private static final Fragment FRAGMENT = new Fragment("app", "ServerMessages", List.of(
            new FragmentMessage("app.ServerMessages.restart", "Restart {name}", "Restarts a server.", List.of("name")),
            new FragmentMessage("app.ServerMessages.title", "Servers & <b>hosts</b>", "Page title.", List.of())));

    @Test
    void roundTrips() {
        Fragment read = FragmentJson.read(new StringReader(FragmentJson.write(FRAGMENT)), "test");

        assertEquals(FRAGMENT, read);
    }

    @Test
    void writesTheDocumentedShape() {
        String json = FragmentJson.write(FRAGMENT);

        assertTrue(json.contains("\"namespace\": \"app\""));
        assertTrue(json.contains("\"bundle\": \"ServerMessages\""));
        assertTrue(json.contains("\"app.ServerMessages.restart\": {"));
        assertTrue(json.contains("\"text\": \"Servers & <b>hosts</b>\""), "no HTML escaping");
        assertTrue(json.contains("\"arguments\": [\n"));
    }

    @Test
    void keepsTheMessageOrder() {
        Fragment read = FragmentJson.read(new StringReader(FragmentJson.write(FRAGMENT)), "test");

        assertEquals("app.ServerMessages.restart", read.messages().get(0).key());
        assertEquals("app.ServerMessages.title", read.messages().get(1).key());
    }

    @Test
    void rejectsMalformedFragmentsWithTheSourceInTheMessage() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> FragmentJson.read(new StringReader("{\"bundle\": \"X\"}"), "foo.jar!/META-INF/elemento-i18n/x.json"));

        assertTrue(e.getMessage().contains("foo.jar!/META-INF/elemento-i18n/x.json"));
        assertThrows(IllegalArgumentException.class, () -> FragmentJson.read(new StringReader("not json"), "test"));
        assertThrows(IllegalArgumentException.class, () -> FragmentJson.read(new StringReader("[]"), "test"));
    }

    @Test
    void buildsTheFragmentPath() {
        assertEquals("META-INF/elemento-i18n/app.ServerMessages.json", Fragment.path("app", "ServerMessages"));
        assertEquals("META-INF/elemento-i18n/app.ServerMessages.json", FRAGMENT.path());
    }

    @Test
    void buildsMessageKeys() {
        assertEquals("app.ServerMessages.restart", Fragment.key("app", "ServerMessages", "restart"));
    }

    @Test
    void rejectsInvalidModels() {
        assertThrows(NullPointerException.class, () -> new Fragment(null, "B", List.of()));
        assertThrows(NullPointerException.class, () -> new FragmentMessage("k", null, "d", List.of()));
    }
}
