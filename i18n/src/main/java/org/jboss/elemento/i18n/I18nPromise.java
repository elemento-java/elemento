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
package org.jboss.elemento.i18n;

import elemental2.promise.IThenable;
import elemental2.promise.Promise;
import jsinterop.annotations.JsPackage;
import jsinterop.annotations.JsType;

/**
 * Untyped binding for {@code Promise.all}. Typing the result as {@code T[]} would make J2CL insert a checked array cast on
 * the native result array, which throws a {@code ClassCastException}. Elements are cast one by one instead.
 */
@JsType(isNative = true, name = "Promise", namespace = JsPackage.GLOBAL)
class I18nPromise {

    static native Promise<Object[]> all(IThenable<?>[] promises);
}
