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

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.processing.Filer;
import javax.tools.FileObject;
import javax.tools.StandardLocation;

import org.jboss.elemento.i18n.processor.MessageModel.ParamModel;
import org.jboss.elemento.i18n.processor.common.Fragment;
import org.jboss.elemento.i18n.processor.common.FragmentJson;
import org.jboss.elemento.i18n.processor.common.FragmentMessage;

/** Writes the fragment {@code META-INF/elemento-i18n/<namespace>.<Bundle>.json} to the class output. */
final class FragmentWriter {

    private final Filer filer;

    FragmentWriter(Filer filer) {
        this.filer = filer;
    }

    void write(BundleModel bundle) throws IOException {
        List<FragmentMessage> messages = new ArrayList<>();
        for (MessageModel message : bundle.messages()) {
            List<String> arguments = message.parameters().stream().map(ParamModel::name).toList();
            messages.add(new FragmentMessage(Fragment.key(bundle.namespace(), bundle.simpleName(), message.method()),
                    message.english(), message.description(), arguments));
        }
        Fragment fragment = new Fragment(bundle.namespace(), bundle.simpleName(), messages);
        FileObject file = filer.createResource(StandardLocation.CLASS_OUTPUT, "", fragment.path());
        // explicit UTF-8: fragments are read as UTF-8, whatever the compiler's -encoding is
        try (Writer writer = new OutputStreamWriter(file.openOutputStream(), StandardCharsets.UTF_8)) {
            writer.write(FragmentJson.write(fragment));
        }
    }
}
