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
package org.jboss.elemento.i18n.processor.common;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

import com.ibm.icu.text.MessagePattern;
import com.ibm.icu.text.MessagePattern.ArgType;
import com.ibm.icu.text.MessagePattern.Part;

import static java.util.Locale.ROOT;

/**
 * Validates ICU message patterns, both the English texts of message bundles (at build time, by the annotation processor)
 * and translations (by the Maven plugin).
 * <p>
 * Messages are formatted with ICU4J on the JVM and with intl-messageformat in the browser, so only syntax that both support
 * is allowed: {@code plural}, {@code select}, {@code selectordinal} and the simple types {@code number}, {@code date} and
 * {@code time}. {@code choice} and other simple types ({@code spellout}, {@code ordinal}, {@code duration}) are rejected.
 */
public final class MessageValidator {

    private static final Set<String> SUPPORTED_SIMPLE_TYPES = Set.of("number", "date", "time");
    private static final Set<String> DATE_TIME_TYPES = Set.of("date", "time");
    private static final Pattern NAMESPACE = Pattern.compile("[a-z][a-z0-9]*");

    private MessageValidator() {
    }

    /**
     * Validates a message pattern against the names of its expected arguments.
     *
     * @param text              the ICU message pattern
     * @param expectedArguments the argument names the pattern may and must use
     * @return the problems found, empty if the pattern is valid
     */
    public static List<String> validate(String text, Collection<String> expectedArguments) {
        List<String> problems = new ArrayList<>();
        Set<String> expected = new LinkedHashSet<>(expectedArguments);

        if (hasApostropheBeforeBrace(text)) {
            problems.add("The message contains an apostrophe directly before '{', which starts a quoted literal in ICU "
                    + "MessageFormat. Double the apostrophe ('') for a literal apostrophe: " + text);
        }

        MessagePattern pattern;
        try {
            pattern = new MessagePattern(text);
        } catch (RuntimeException e) {
            problems.add("ICU message syntax error: " + e.getMessage());
            return problems;
        }

        for (String type : unsupportedArgumentTypes(pattern)) {
            problems.add("Argument type '" + type + "' is not supported by intl-messageformat. Use plural, select, "
                    + "selectordinal, number, date or time: " + text);
        }
        if (hasNumberedArgument(pattern)) {
            problems.add("The message uses a numbered argument such as {0}, but arguments are passed by name. "
                    + "Use the parameter name instead: " + text);
        }
        Set<String> used = argumentNames(pattern);
        for (String argument : used) {
            if (!expected.contains(argument)) {
                problems.add("Unknown argument '" + argument + "': it is used in the message, but is not a parameter");
            }
        }
        for (String argument : expected) {
            if (!used.contains(argument)) {
                problems.add("Unused parameter '" + argument + "': it is a parameter, but not used in the message");
            }
        }
        return problems;
    }

    /**
     * Returns problems that don't break a message, but should be fixed: {@code date} and {@code time} arguments without
     * a style. Without a style, intl-messageformat (browser) and ICU4J (JVM) use different defaults ({@code 9/13/2020}
     * vs. {@code Sep 13, 2020}); with {@code short}, {@code medium} or {@code long}, both produce the same output.
     *
     * @param text the ICU message pattern
     * @return the warnings, empty if there are none or if the pattern has a syntax error (see {@link #validate})
     */
    public static List<String> warnings(String text) {
        MessagePattern pattern;
        try {
            pattern = new MessagePattern(text);
        } catch (RuntimeException e) {
            return List.of();
        }
        List<String> warnings = new ArrayList<>();
        for (int i = 0; i < pattern.countParts(); i++) {
            Part part = pattern.getPart(i);
            if (part.getType() == Part.Type.ARG_START && part.getArgType() == ArgType.SIMPLE) {
                // a simple argument is ARG_START, ARG_NAME|ARG_NUMBER, ARG_TYPE, [ARG_STYLE], ARG_LIMIT
                String name = pattern.getSubstring(pattern.getPart(i + 1));
                String type = pattern.getSubstring(pattern.getPart(i + 2)).toLowerCase(ROOT);
                boolean hasStyle = pattern.getPart(i + 3).getType() == Part.Type.ARG_STYLE;
                if (DATE_TIME_TYPES.contains(type) && !hasStyle) {
                    warnings.add("Argument '" + name + "' has no " + type + " style, so the browser and the JVM format "
                            + "it differently. Use {" + name + ", " + type + ", short}, {" + name + ", " + type
                            + ", medium} or {" + name + ", " + type + ", long}.");
                }
            }
        }
        return warnings;
    }

    /**
     * Returns the names of the arguments used as {@code select} selectors, including nested ones.
     *
     * @throws IllegalArgumentException if the pattern has a syntax error
     */
    public static Set<String> selectArguments(String text) {
        MessagePattern pattern = new MessagePattern(text);
        Set<String> select = new LinkedHashSet<>();
        for (int i = 0; i < pattern.countParts(); i++) {
            Part part = pattern.getPart(i);
            if (part.getType() == Part.Type.ARG_START && part.getArgType() == ArgType.SELECT) {
                select.add(pattern.getSubstring(pattern.getPart(i + 1)));
            }
        }
        return select;
    }

    /** Whether the given namespace matches {@code [a-z][a-z0-9]*}. */
    public static boolean isValidNamespace(String namespace) {
        return namespace != null && NAMESPACE.matcher(namespace).matches();
    }

    private static Set<String> argumentNames(MessagePattern pattern) {
        Set<String> names = new LinkedHashSet<>();
        for (int i = 0; i < pattern.countParts(); i++) {
            Part part = pattern.getPart(i);
            if (part.getType() == Part.Type.ARG_NAME) {
                names.add(pattern.getSubstring(part));
            }
        }
        return names;
    }

    private static boolean hasNumberedArgument(MessagePattern pattern) {
        for (int i = 0; i < pattern.countParts(); i++) {
            if (pattern.getPart(i).getType() == Part.Type.ARG_NUMBER) {
                return true;
            }
        }
        return false;
    }

    private static List<String> unsupportedArgumentTypes(MessagePattern pattern) {
        List<String> unsupported = new ArrayList<>();
        for (int i = 0; i < pattern.countParts(); i++) {
            Part part = pattern.getPart(i);
            if (part.getType() != Part.Type.ARG_START) {
                continue;
            }
            if (part.getArgType() == ArgType.CHOICE) {
                unsupported.add("choice");
            } else if (part.getArgType() == ArgType.SIMPLE) {
                // a simple argument is ARG_START, ARG_NAME|ARG_NUMBER, ARG_TYPE, ...
                String type = pattern.getSubstring(pattern.getPart(i + 2)).toLowerCase(ROOT);
                if (!SUPPORTED_SIMPLE_TYPES.contains(type)) {
                    unsupported.add(type);
                }
            }
        }
        return unsupported;
    }

    private static boolean hasApostropheBeforeBrace(String text) {
        // '' is a literal apostrophe and never starts a quoted literal: remove those first. '{' is the intended way to
        // write a literal brace. Anything else after '{ (e.g. '{name}') quotes more than a brace: that's the trap.
        String withoutEscapes = text.replace("''", "");
        int index = withoutEscapes.indexOf("'{");
        while (index >= 0) {
            int afterBrace = index + 2;
            if (afterBrace >= withoutEscapes.length() || withoutEscapes.charAt(afterBrace) != '\'') {
                return true;
            }
            index = withoutEscapes.indexOf("'{", afterBrace);
        }
        return false;
    }
}
