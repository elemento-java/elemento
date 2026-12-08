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

import java.util.Map;

import com.ibm.icu.text.MessageFormat;
import com.ibm.icu.util.ULocale;

/**
 * JVM {@link Formatter} backed by ICU4J, for unit tests only. ICU4J is an optional dependency: {@link #isAvailable()} tells
 * whether it is on the classpath.
 */
@GwtIncompatible
final class IcuFormatter implements Formatter {

    static final String MISSING_ICU4J = "ICU4J is required to format messages on the JVM. "
            + "Add the dependency com.ibm.icu:icu4j with scope 'test' to unit-test code that formats messages.";

    static boolean isAvailable() {
        try {
            Class.forName("com.ibm.icu.text.MessageFormat", false, IcuFormatter.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    @Override
    public String format(String pattern, String locale, Map<String, Object> args) {
        try {
            return new MessageFormat(pattern, ULocale.forLanguageTag(locale)).format(args);
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new IllegalArgumentException(e.getMessage(), e);
        }
    }
}
