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

/**
 * Typed message bundles with ICU MessageFormat.
 * <p>
 * Applications declare {@link org.jboss.elemento.i18n.MessageBundle message bundles}: interfaces whose methods carry the
 * English text as ICU message pattern. The annotation processor {@code elemento-i18n-processor} generates their
 * implementation with the English texts compiled in. Translations are loaded at runtime as JSON catalogs with
 * {@link org.jboss.elemento.i18n.I18n#load(String, String[], java.util.function.Function) I18n.load(...)} and installed in
 * the {@link org.jboss.elemento.i18n.Catalog}.
 * <p>
 * In the browser, messages are formatted with intl-messageformat, which must be available as global
 * {@code IntlMessageFormat}; the npm package {@code @elemento-java/i18n} sets it up together with DOMPurify. This applies
 * to the compiled-in English texts as well: they are formatted the same way, so the global is required even if no
 * translations are installed. On the JVM, messages are formatted with ICU4J, which unit tests then need on their
 * classpath.
 */
package org.jboss.elemento.i18n;
