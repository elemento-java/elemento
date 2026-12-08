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
package org.jboss.elemento.i18n.maven;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.ibm.icu.text.MessagePattern;
import com.ibm.icu.text.MessagePattern.Part;

import static com.ibm.icu.text.MessagePattern.Part.Type.ARG_LIMIT;
import static com.ibm.icu.text.MessagePattern.Part.Type.INSERT_CHAR;
import static com.ibm.icu.text.MessagePattern.Part.Type.MSG_LIMIT;
import static com.ibm.icu.text.MessagePattern.Part.Type.MSG_START;
import static com.ibm.icu.text.MessagePattern.Part.Type.REPLACE_NUMBER;
import static com.ibm.icu.text.MessagePattern.Part.Type.SKIP_SYNTAX;

/**
 * Generates the pseudo-locale {@value #LOCALE} from English messages: {@code Server restart} becomes
 * {@code [Šéŕṽéŕ ŕéšţåŕţ ~~~~~]}. Text that still shows up as plain English in the UI is hard-coded, cut-off brackets reveal
 * truncation, and the padding of about 30% simulates the longer texts of other languages.
 * <p>
 * Only the literal text is changed: arguments, {@code #}, the syntax of {@code plural} and {@code select}, quoting
 * apostrophes, HTML tags and entities stay untouched. Each sub-message of a {@code plural} or {@code select} is padded on
 * its own, and the whole message is enclosed in brackets.
 */
final class PseudoLocalizer {

    static final String LOCALE = "en-XA";

    private static final String PLAIN = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String ACCENTED = "åƀçðéƒĝĥîĵķļɱñöþǫŕšţûṽŵẋýžÅƁÇÐÉƑĜĤÎĴĶĻṀÑÖÞǪŔŠŢÛṼŴẊÝŽ";
    private static final Pattern ENTITY = Pattern.compile("&#?[a-zA-Z0-9]+;");
    /** The tags of rich-text messages. Only {@code a} has attributes, which may contain arguments. */
    private static final Pattern TAG_START = Pattern.compile("</?(?:a|b|br|code|em|strong)\\s*/?>|<a\\s");
    private static final int PADDING_PERCENT = 30;
    private static final char PADDING = '~';

    /** Parts after which literal text of the enclosing message follows. */
    private static final Set<Part.Type> TEXT_FOLLOWS = EnumSet.of(MSG_START, SKIP_SYNTAX, INSERT_CHAR, REPLACE_NUMBER,
            ARG_LIMIT);

    /**
     * @param english the English catalog {@code key → text}
     * @return the pseudo-localized catalog, sorted by key
     * @throws I18nBuildException if a message is not a valid ICU message pattern
     */
    static SortedMap<String, String> pseudoLocalize(Map<String, String> english) {
        SortedMap<String, String> pseudo = new TreeMap<>();
        english.forEach((key, text) -> {
            try {
                pseudo.put(key, pseudoLocalize(text));
            } catch (IllegalArgumentException e) {
                throw new I18nBuildException("Unable to pseudo-localize '" + key + "': " + e.getMessage(), e);
            }
        });
        return pseudo;
    }

    /**
     * @param message an ICU message pattern
     * @return the pseudo-localized message pattern
     * @throws IllegalArgumentException if the message is not a valid ICU message pattern
     */
    static String pseudoLocalize(String message) {
        MessagePattern pattern = new MessagePattern(message);
        StringBuilder builder = new StringBuilder("[");
        Text text = new Text(builder);
        Deque<Integer> visible = new ArrayDeque<>(); // the number of visible characters of each open (sub-)message
        int position = 0;
        boolean isText = false;
        for (int i = 0; i < pattern.countParts(); i++) {
            Part part = pattern.getPart(i);
            int start = Math.max(position, part.getIndex()); // the value of an explicit selector (=0) overlaps the selector
            String between = message.substring(position, start);
            if (isText) {
                visible.push(visible.pop() + text.append(between));
            } else {
                builder.append(between);
            }
            if (part.getType() == MSG_LIMIT) {
                pad(builder, visible.pop());
            }
            builder.append(message, start, Math.max(start, part.getLimit()));
            if (part.getType() == MSG_START) {
                visible.push(0);
            }
            position = Math.max(start, part.getLimit());
            isText = TEXT_FOLLOWS.contains(part.getType());
        }
        return builder.append(']').toString();
    }

    private static void pad(StringBuilder builder, int visible) {
        int padding = (visible * PADDING_PERCENT + 99) / 100; // rounded up
        if (padding > 0) {
            builder.append(' ').append(String.valueOf(PADDING).repeat(padding));
        }
    }

    private PseudoLocalizer() {
    }

    /** Accents literal text, but not HTML tags and entities. A tag may span pieces of text, e.g. around an argument. */
    private static final class Text {

        private final StringBuilder builder;
        private boolean isTag;

        Text(StringBuilder builder) {
            this.builder = builder;
        }

        /** @return the number of visible characters, i.e. without tags and entities */
        int append(String text) {
            int visible = 0;
            int i = 0;
            while (i < text.length()) {
                char c = text.charAt(i);
                if (isTag) {
                    isTag = c != '>';
                } else if (c == '<' && startsTag(text, i)) {
                    isTag = true;
                } else if (c == '&' && entityLength(text, i) > 0) {
                    int length = entityLength(text, i);
                    builder.append(text, i, i + length);
                    i += length;
                    continue;
                } else {
                    int index = PLAIN.indexOf(c);
                    c = index < 0 ? c : ACCENTED.charAt(index);
                    visible++;
                }
                builder.append(c);
                i++;
            }
            return visible;
        }

        private static boolean startsTag(String text, int index) {
            return TAG_START.matcher(text).region(index, text.length()).lookingAt();
        }

        private static int entityLength(String text, int index) {
            Matcher matcher = ENTITY.matcher(text).region(index, text.length());
            return matcher.lookingAt() ? matcher.end() - index : 0;
        }
    }
}
