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
package org.jboss.elemento.safehtml;

import java.util.List;
import java.util.Optional;

import static java.util.Objects.requireNonNull;

/**
 * Immutable configuration for {@link Sanitizer}: the allow-list of tags, attributes and URIs that survive sanitization.
 * <p>
 * Every option is optional. Options that are not set keep the defaults of
 * <a href="https://github.com/cure53/DOMPurify#can-i-configure-dompurify">DOMPurify</a>. Note that some DOMPurify defaults
 * are permissive: {@code data-*} and {@code aria-*} attributes, and {@code mailto:}, {@code tel:} and other URI schemes pass
 * even when {@link Builder#allowedAttributes(String...) allowed attributes} are set. Turn them off explicitly if you need a
 * narrow allow-list:
 *
 * <pre>{@code
 * SanitizerConfig config = sanitizerConfig()
 *         .allowedTags("b", "strong", "em", "code", "br", "a")
 *         .allowedAttributes("href", "target")
 *         .allowDataAttributes(false)
 *         .allowAriaAttributes(false)
 *         .allowedUriRegexp("^(?:https?:|[^a-z]|[a-z+.\\-]+(?:[^a-z+.\\-:]|$))", "i")
 *         .build();
 * }</pre>
 * <p>
 * Instances are created with a {@link Builder}. Changes to a builder never affect configurations built before.
 */
public final class SanitizerConfig {

    /** Creates a new builder with no options set. */
    public static Builder sanitizerConfig() {
        return new Builder();
    }

    private final List<String> allowedTags;
    private final List<String> allowedAttributes;
    private final List<String> forbiddenTags;
    private final List<String> forbiddenAttributes;
    private final Boolean allowDataAttributes;
    private final Boolean allowAriaAttributes;
    private final UriRegexp allowedUriRegexp;
    private final Boolean allowUnknownProtocols;
    private final Boolean keepContent;

    private SanitizerConfig(Builder builder) {
        this.allowedTags = builder.allowedTags;
        this.allowedAttributes = builder.allowedAttributes;
        this.forbiddenTags = builder.forbiddenTags;
        this.forbiddenAttributes = builder.forbiddenAttributes;
        this.allowDataAttributes = builder.allowDataAttributes;
        this.allowAriaAttributes = builder.allowAriaAttributes;
        this.allowedUriRegexp = builder.allowedUriRegexp;
        this.allowUnknownProtocols = builder.allowUnknownProtocols;
        this.keepContent = builder.keepContent;
    }

    /** The allowed tags (DOMPurify {@code ALLOWED_TAGS}). */
    public Optional<List<String>> allowedTags() {
        return Optional.ofNullable(allowedTags);
    }

    /** The allowed attributes (DOMPurify {@code ALLOWED_ATTR}). */
    public Optional<List<String>> allowedAttributes() {
        return Optional.ofNullable(allowedAttributes);
    }

    /** The forbidden tags, which win over allowed tags (DOMPurify {@code FORBID_TAGS}). */
    public Optional<List<String>> forbiddenTags() {
        return Optional.ofNullable(forbiddenTags);
    }

    /** The forbidden attributes, which win over allowed attributes (DOMPurify {@code FORBID_ATTR}). */
    public Optional<List<String>> forbiddenAttributes() {
        return Optional.ofNullable(forbiddenAttributes);
    }

    /** Whether {@code data-*} attributes are allowed (DOMPurify {@code ALLOW_DATA_ATTR}). */
    public Optional<Boolean> allowDataAttributes() {
        return Optional.ofNullable(allowDataAttributes);
    }

    /** Whether {@code aria-*} attributes are allowed (DOMPurify {@code ALLOW_ARIA_ATTR}). */
    public Optional<Boolean> allowAriaAttributes() {
        return Optional.ofNullable(allowAriaAttributes);
    }

    /** The regular expression URI-like attribute values must match (DOMPurify {@code ALLOWED_URI_REGEXP}). */
    public Optional<UriRegexp> allowedUriRegexp() {
        return Optional.ofNullable(allowedUriRegexp);
    }

    /** Whether unknown URI protocols are allowed (DOMPurify {@code ALLOW_UNKNOWN_PROTOCOLS}). */
    public Optional<Boolean> allowUnknownProtocols() {
        return Optional.ofNullable(allowUnknownProtocols);
    }

    /** Whether the content of removed elements is kept (DOMPurify {@code KEEP_CONTENT}). */
    public Optional<Boolean> keepContent() {
        return Optional.ofNullable(keepContent);
    }

    /**
     * A JavaScript regular expression, given as source and flags. It is compiled to a {@code RegExp} in the browser, so the
     * source must use JavaScript syntax.
     */
    public static final class UriRegexp {

        private final String source;
        private final String flags;

        UriRegexp(String source, String flags) {
            this.source = requireNonNull(source, "regexp source must not be null");
            this.flags = requireNonNull(flags, "regexp flags must not be null");
        }

        /** The source of the regular expression, in JavaScript syntax. */
        public String source() {
            return source;
        }

        /** The flags of the regular expression, e.g. {@code "i"}. Empty if no flags are set. */
        public String flags() {
            return flags;
        }
    }

    /** Builds {@link SanitizerConfig} instances. Options that are not set keep the DOMPurify defaults. */
    public static final class Builder {

        private List<String> allowedTags;
        private List<String> allowedAttributes;
        private List<String> forbiddenTags;
        private List<String> forbiddenAttributes;
        private Boolean allowDataAttributes;
        private Boolean allowAriaAttributes;
        private UriRegexp allowedUriRegexp;
        private Boolean allowUnknownProtocols;
        private Boolean keepContent;

        private Builder() {
        }

        /** Sets the allowed tags. An empty list allows no tags at all. */
        public Builder allowedTags(String... tags) {
            this.allowedTags = copy(tags, "tags");
            return this;
        }

        /** Sets the allowed attributes. An empty list allows no attributes at all. */
        public Builder allowedAttributes(String... attributes) {
            this.allowedAttributes = copy(attributes, "attributes");
            return this;
        }

        /** Sets the forbidden tags. Forbidden tags win over allowed tags. */
        public Builder forbiddenTags(String... tags) {
            this.forbiddenTags = copy(tags, "tags");
            return this;
        }

        /** Sets the forbidden attributes. Forbidden attributes win over allowed attributes. */
        public Builder forbiddenAttributes(String... attributes) {
            this.forbiddenAttributes = copy(attributes, "attributes");
            return this;
        }

        /** Sets whether {@code data-*} attributes are allowed. DOMPurify allows them by default. */
        public Builder allowDataAttributes(boolean allow) {
            this.allowDataAttributes = allow;
            return this;
        }

        /** Sets whether {@code aria-*} attributes are allowed. DOMPurify allows them by default. */
        public Builder allowAriaAttributes(boolean allow) {
            this.allowAriaAttributes = allow;
            return this;
        }

        /**
         * Sets the regular expression URI-like attribute values (e.g. {@code href}) must match, without flags. DOMPurify tests
         * it against the value with whitespace removed.
         *
         * @param source the source of the regular expression, in JavaScript syntax
         */
        public Builder allowedUriRegexp(String source) {
            return allowedUriRegexp(source, "");
        }

        /**
         * Sets the regular expression URI-like attribute values (e.g. {@code href}) must match. DOMPurify tests it against
         * the value with whitespace removed.
         *
         * @param source the source of the regular expression, in JavaScript syntax
         * @param flags  the flags of the regular expression, e.g. {@code "i"}
         */
        public Builder allowedUriRegexp(String source, String flags) {
            this.allowedUriRegexp = new UriRegexp(source, flags);
            return this;
        }

        /** Sets whether unknown URI protocols are allowed. */
        public Builder allowUnknownProtocols(boolean allow) {
            this.allowUnknownProtocols = allow;
            return this;
        }

        /** Sets whether the content of removed elements is kept. DOMPurify keeps it by default. */
        public Builder keepContent(boolean keep) {
            this.keepContent = keep;
            return this;
        }

        /** Builds an immutable configuration from the options set so far. */
        public SanitizerConfig build() {
            return new SanitizerConfig(this);
        }

        private static List<String> copy(String[] values, String name) {
            return List.of(requireNonNull(values, name + " must not be null"));
        }
    }
}
