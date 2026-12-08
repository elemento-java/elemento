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
package org.jboss.elemento.i18n.processor;

import java.util.List;

import com.palantir.javapoet.AnnotationSpec;
import com.palantir.javapoet.TypeName;

/**
 * A validated message method.
 *
 * @param method      the method name
 * @param english     the English ICU pattern
 * @param description the description for translators
 * @param parameters  the parameters, in declaration order
 * @param richText    whether the method returns {@code SafeHtml}
 */
record MessageModel(String method, String english, String description, List<ParamModel> parameters, boolean richText) {

    enum ParamKind {
        INT, LONG, DOUBLE, STRING, ENUM
    }

    /**
     * A validated parameter.
     *
     * @param name        the parameter name
     * @param kind        how the value becomes a catalog argument
     * @param type        the parameter type for the generated signature
     * @param nullable    whether the parameter is annotated as nullable
     * @param annotations the nullness annotations to copy to the generated signature
     */
    record ParamModel(String name, ParamKind kind, TypeName type, boolean nullable, List<AnnotationSpec> annotations) {
    }
}
