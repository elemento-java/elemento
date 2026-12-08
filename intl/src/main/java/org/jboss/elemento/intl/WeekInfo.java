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
package org.jboss.elemento.intl;

import elemental2.core.JsArray;
import jsinterop.annotations.JsType;

import static jsinterop.annotations.JsPackage.GLOBAL;

/**
 * Week information of a locale as returned by {@link Locale#getWeekInfo()}. Days are numbered from 1 (Monday) to 7
 * (Sunday).
 *
 * @see <a
 * href="https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Global_Objects/Intl/Locale/getWeekInfo">https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Global_Objects/Intl/Locale/getWeekInfo</a>
 */
@JsType(isNative = true, namespace = GLOBAL, name = "Object")
public class WeekInfo {

    /** The first day of the week: 1 (Monday) to 7 (Sunday). */
    public int firstDay;

    /** The days of the weekend: each from 1 (Monday) to 7 (Sunday). */
    public JsArray<Integer> weekend;
}
