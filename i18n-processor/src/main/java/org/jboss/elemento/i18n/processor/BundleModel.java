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

/**
 * A validated message bundle.
 *
 * @param packageName the package of the bundle interface
 * @param simpleName  the simple name of the bundle interface
 * @param namespace   the namespace of the bundle
 * @param messages    the messages, in declaration order
 */
record BundleModel(String packageName, String simpleName, String namespace, List<MessageModel> messages) {
}
