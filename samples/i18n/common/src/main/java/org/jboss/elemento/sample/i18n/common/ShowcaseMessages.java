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

import org.gwtproject.safehtml.shared.SafeHtml;
import org.jboss.elemento.i18n.Message;
import org.jboss.elemento.i18n.MessageBundle;
import org.jspecify.annotations.Nullable;

/** One message for every feature: argument types, plural, select, selectordinal, number, date, time and rich text. */
@MessageBundle(namespace = "sample")
public interface ShowcaseMessages {

    static ShowcaseMessages showcaseMessages() {
        return ShowcaseMessagesImpl.INSTANCE;
    }

    /** A message without arguments. */
    @Message("Welcome to the Elemento i18n sample!")
    String welcome();

    /** Greets the user by name. */
    @Message("Hello {name}!")
    String greeting(String name);

    /** Shows the signed-in user. The user may be null, which shows nothing. */
    @Message("Signed in as: {user}")
    String signedInAs(@Nullable String user);

    /** The state of a server. */
    @Message("{state, select, RUNNING {The server is running} STOPPED {The server is stopped} other {The server must be reloaded}}")
    String serverState(ServerState state);

    /** The number of servers. */
    @Message("{count, plural, =0 {No servers} one {# server} other {# servers}}")
    String servers(int count);

    /** The position in a ranking, as an ordinal number. */
    @Message("You finished {position, selectordinal, one {#st} two {#nd} few {#rd} other {#th}}!")
    String finished(int position);

    /** The memory usage as a percentage. */
    @Message("{usage, number, percent} of the memory used")
    String memory(double usage);

    /** The number of downloads. */
    @Message("{count, number} downloads")
    String downloads(long count);

    /** The date and time of the last login. */
    @Message("Last login on {when, date, long} at {when, time, short}")
    String lastLogin(long when);

    /** A message with an escaped apostrophe. */
    @Message("Don''t close the window, there are unsaved changes.")
    String unsaved();

    /** A rich-text message. The name is HTML-escaped. */
    @Message("Hi <b>{name}</b>, run <code>mvn verify</code> or read the <a href=\"https://elemento-java.github.io/i18n\" target=\"_blank\">documentation</a>.")
    SafeHtml docs(String name);

    /** A summary of a host, with more than ten arguments. */
    @Message("{host}: {servers} servers, {deployments} deployments, {datasources} datasources, {queues} queues, {users} users, {roles} roles, {groups} groups, {warnings} warnings, {errors} errors, up for {uptime, number} seconds")
    String summary(String host, int servers, int deployments, int datasources, int queues, int users, int roles,
            int groups, int warnings, int errors, long uptime);
}
