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

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks an interface as message bundle. The annotation processor {@code elemento-i18n-processor} generates its
 * implementation, with the English texts compiled in.
 * <p>
 * Every message key is {@code <namespace>.<Bundle>.<method>}, e.g. {@code app.ServerMessages.restart}.
 */
@Documented
@Retention(RetentionPolicy.CLASS)
@Target(ElementType.TYPE)
public @interface MessageBundle {

    /**
     * The namespace of all keys in this bundle. Required. Must match {@code [a-z][a-z0-9]*}, e.g. {@code "app"} or
     * {@code "widgets"}. Libraries must choose a namespace that is unique to them.
     */
    String namespace();
}
