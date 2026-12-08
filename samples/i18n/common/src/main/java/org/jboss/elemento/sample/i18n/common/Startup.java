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
package org.jboss.elemento.sample.i18n.common;

import org.jboss.elemento.i18n.I18n;
import org.jboss.elemento.i18n.LoadResult;
import org.jboss.elemento.logger.Logger;

import elemental2.dom.URLSearchParams;
import elemental2.promise.Promise;
import jsinterop.base.Js;
import jsinterop.base.JsPropertyMap;

import static elemental2.dom.DomGlobal.fetch;
import static elemental2.dom.DomGlobal.location;
import static org.jboss.elemento.Elements.body;
import static org.jboss.elemento.Elements.div;
import static org.jboss.elemento.Elements.h;
import static org.jboss.elemento.Elements.pre;

/**
 * Loads the translations, then renders the page. Shared by the GWT and the J2CL entry points.
 *
 * <p>URL parameters:</p>
 * <ul>
 *     <li>{@code locale}: the requested locale, may be missing or malformed</li>
 *     <li>{@code fail}: the catalog fetch fails</li>
 *     <li>{@code test=hostile}: installs hostile translations</li>
 *     <li>{@code noglobals}: removes the global {@code IntlMessageFormat} (done in {@code main.js})</li>
 * </ul>
 */
public final class Startup {

    /** The locales with catalogs: {@code de} (application and catalog artifact) and {@code de-AT} (application). */
    static final String[] AVAILABLE = {"de", "de-AT"};
    private static final Logger logger = Logger.getLogger(Startup.class.getName());

    public static void start(String runtime) {
        URLSearchParams params = new URLSearchParams(location.search);
        String requested = params.get("locale");
        boolean fail = params.has("fail");
        I18n.load(requested, AVAILABLE, locale -> fail ? failingFetch(locale) : fetchCatalog(locale))
                .then(result -> {
                    render(runtime, requested, result, params);
                    return null;
                });
    }

    private static Promise<JsPropertyMap<Object>> fetchCatalog(String locale) {
        return fetch("catalogs/" + locale + ".json")
                .then(response -> response.ok
                        ? response.json()
                        : Promise.reject("HTTP " + response.status + " for catalog " + locale))
                .then(json -> Promise.resolve(Js.<JsPropertyMap<Object>>cast(json)));
    }

    private static Promise<JsPropertyMap<Object>> failingFetch(String locale) {
        return Promise.reject("Simulated network error for catalog " + locale);
    }

    private static void render(String runtime, String requested, LoadResult result, URLSearchParams params) {
        logger.info("Loaded translations: %s", result);
        try {
            if ("hostile".equals(params.get("test"))) {
                body().add(new HostileSection());
            } else {
                body().add(new Application(runtime, requested, result));
            }
        } catch (Throwable throwable) {
            // e.g. a missing global IntlMessageFormat: show the error instead of an empty page
            logger.error("Unable to render the sample: %s", throwable.getMessage());
            body().add(div().css("error")
                    .add(h(2, "The sample could not be rendered"))
                    .add(pre().text(String.valueOf(throwable.getMessage()))));
        }
    }

    private Startup() {
    }
}
