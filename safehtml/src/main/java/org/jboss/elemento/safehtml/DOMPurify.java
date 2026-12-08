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
package org.jboss.elemento.safehtml;

import jsinterop.annotations.JsPackage;
import jsinterop.annotations.JsType;
import jsinterop.base.JsPropertyMap;

/** Native binding for the global {@code DOMPurify} object. */
@JsType(isNative = true, namespace = JsPackage.GLOBAL, name = DOMPurify.GLOBAL_NAME)
final class DOMPurify {

    static final String GLOBAL_NAME = "DOMPurify";

    static native String sanitize(String dirty);

    static native String sanitize(String dirty, JsPropertyMap<Object> config);
}
