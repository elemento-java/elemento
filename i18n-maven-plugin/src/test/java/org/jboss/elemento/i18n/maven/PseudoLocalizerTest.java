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

import java.util.List;
import java.util.Map;

import org.jboss.elemento.i18n.processor.common.MessageValidator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PseudoLocalizerTest {

    @Test
    void accentsBracketsAndPadsText() {
        assertPseudo("[Šéŕṽéŕ ŕéšţåŕţ ~~~~~]", "Server restart", List.of());
    }

    @Test
    void keepsPlaceholders() {
        assertPseudo("[Ĥéļļö {name} ~~]", "Hello {name}", List.of("name"));
    }

    @Test
    void keepsTypedArgumentsAndTheirStyles() {
        assertPseudo("[{n, number, ::percent} ðöñé ~~]", "{n, number, ::percent} done", List.of("n"));
    }

    @Test
    void keepsPluralSyntaxAndPadsEachBranch() {
        assertPseudo("[{count, plural, =0 {Ñö šéŕṽéŕš ~~~} one {# šéŕṽéŕ ~~~} other {# šéŕṽéŕš ~~~}}]",
                "{count, plural, =0 {No servers} one {# server} other {# servers}}", List.of("count"));
    }

    @Test
    void keepsSelectKeywords() {
        assertPseudo("[{gender, select, female {Šĥé ~} other {Ţĥéý ~~}}]",
                "{gender, select, female {She} other {They}}", List.of("gender"));
    }

    @Test
    void keepsHtmlTagsAndEntities() {
        assertPseudo("[Ŕéåð ţĥé <a href=\"{url}\">ðöçš</a> &amp; ɱöŕé <br/>ñöŵ ~~~~~~~]",
                "Read the <a href=\"{url}\">docs</a> &amp; more <br/>now", List.of("url"));
    }

    @Test
    void accentsALessThanSignThatStartsNoTag() {
        assertPseudo("[å < ƀ ~~]", "a < b", List.of());
        assertPseudo("[Ûšé å<ƀ ĥéŕé åñð ç>ð ţĥéŕé ~~~~~~~~]", "Use a<b here and c>d there", List.of());
        assertPseudo("[ẋ<ýž ~~]", "x<yz", List.of());
    }

    @Test
    void keepsDoubledApostrophes() {
        assertPseudo("[Ðöñ''ţ þåñîç ~~~~]", "Don''t panic", List.of());
    }

    @Test
    void bracketsEmptyMessages() {
        assertEquals("[]", PseudoLocalizer.pseudoLocalize(""));
    }

    @Test
    void rejectsInvalidMessages() {
        assertThrows(IllegalArgumentException.class, () -> PseudoLocalizer.pseudoLocalize("{unclosed"));
    }

    @Test
    void pseudoLocalizesACatalog() {
        assertEquals(Map.of("a", "[Ýéš ~]", "b", "[Ñö ~]"),
                PseudoLocalizer.pseudoLocalize(Map.of("a", "Yes", "b", "No")));
    }

    @Test
    void namesTheKeyOfAnInvalidMessage() {
        I18nBuildException exception = assertThrows(I18nBuildException.class,
                () -> PseudoLocalizer.pseudoLocalize(Map.of("app.broken", "{unclosed")));

        assertTrue(exception.getMessage().startsWith("Unable to pseudo-localize 'app.broken': "), exception.getMessage());
    }

    private static void assertPseudo(String expected, String english, List<String> arguments) {
        String pseudo = PseudoLocalizer.pseudoLocalize(english);

        assertEquals(expected, pseudo);
        assertEquals(List.of(), MessageValidator.validate(pseudo, arguments), "not a valid message: " + pseudo);
    }
}
