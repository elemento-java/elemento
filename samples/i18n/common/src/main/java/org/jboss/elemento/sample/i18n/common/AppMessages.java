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

import org.jboss.elemento.i18n.Message;
import org.jboss.elemento.i18n.MessageBundle;

/** The texts of the sample page itself. */
@MessageBundle(namespace = "sample")
public interface AppMessages {

    static AppMessages appMessages() {
        return AppMessagesImpl.INSTANCE;
    }

    /** Title of the page. */
    @Message("Elemento i18n sample")
    String title();

    /** Subtitle of the page. The runtime is "GWT" or "J2CL". */
    @Message("Typed message bundles with ICU MessageFormat, running in {runtime}.")
    String intro(String runtime);

    /** Heading of the list of locales to switch to. */
    @Message("Locales")
    String locales();

    /** Heading of the list of test modes. */
    @Message("Test modes")
    String testModes();

    /** Link to a test mode in which loading the catalogs fails. */
    @Message("Failed catalog fetch")
    String failMode();

    /** Link to a test mode with hostile translations. */
    @Message("Hostile translations")
    String hostileMode();

    /** Link to a test mode in which the JavaScript globals are missing. */
    @Message("Missing JavaScript globals")
    String noGlobalsMode();

    /** Heading of the status section. */
    @Message("Status")
    String status();

    /** Label of the locale requested by the URL parameter. */
    @Message("Requested locale")
    String requestedLocale();

    /** Label of the effective locale computed by I18n.load(). */
    @Message("Effective locale")
    String effectiveLocale();

    /** Label of the list of loaded catalogs. */
    @Message("Loaded catalogs")
    String loadedCatalogs();

    /** Shown instead of a value that is missing. */
    @Message("none")
    String none();

    /** Shown if the catalogs couldn't be loaded. The reason is technical and stays English. */
    @Message("Translations could not be loaded, showing English: {reason}")
    String loadFailed(String reason);

    /** Heading of the table of sample messages. */
    @Message("Messages")
    String messages();

    /** Column header: the method that is called. */
    @Message("Method")
    String method();

    /** Column header: the formatted message. */
    @Message("Output")
    String output();

    /** Heading of the messages of the widget library. */
    @Message("Library messages")
    String libraryMessages();

    /** Explains that the application overrides a translation of the library's catalog artifact. */
    @Message("The text of an empty table comes from the application's catalog, which overrides the library's catalog.")
    String libraryOverride();

    /** Heading of the section with numbers and dates formatted by elemento-intl without an explicit locale. */
    @Message("Numbers and dates without a locale")
    String intl();
}
